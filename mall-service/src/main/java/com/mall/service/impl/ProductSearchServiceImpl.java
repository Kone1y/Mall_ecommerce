package com.mall.service.impl;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import com.mall.common.constant.RedisKeyConstant;
import com.mall.model.document.ProductDocument;
import com.mall.model.entity.PmsBrand;
import com.mall.model.entity.PmsCategory;
import com.mall.model.entity.PmsSpu;
import com.mall.model.mapper.PmsBrandMapper;
import com.mall.model.mapper.PmsCategoryMapper;
import com.mall.model.mapper.PmsSpuMapper;
import com.mall.model.repository.ProductDocumentRepository;
import com.mall.service.ProductSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductSearchServiceImpl implements ProductSearchService {

    private final ProductDocumentRepository productRepository;
    private final PmsSpuMapper spuMapper;
    private final PmsBrandMapper brandMapper;
    private final PmsCategoryMapper categoryMapper;
    private final ElasticsearchTemplate elasticsearchTemplate;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public void syncAll() {
        List<PmsSpu> spus = spuMapper.selectList(null);
        List<ProductDocument> docs = spus.stream().map(spu -> {
            ProductDocument doc = new ProductDocument();
            doc.setId(spu.getId());
            doc.setName(spu.getName());
            doc.setDescription(spu.getDescription());
            doc.setBrandId(spu.getBrandId());
            doc.setCategoryId(spu.getCategoryId());
            doc.setPrice(spu.getPrice().doubleValue());
            doc.setPic(spu.getPic());
            doc.setSort(spu.getSort());
            if (spu.getBrandId() != null) {
                PmsBrand brand = brandMapper.selectById(spu.getBrandId());
                if (brand != null) doc.setBrandName(brand.getName());
            }
            if (spu.getCategoryId() != null) {
                PmsCategory category = categoryMapper.selectById(spu.getCategoryId());
                if (category != null) doc.setCategoryName(category.getName());
            }
            return doc;
        }).toList();
        productRepository.saveAll(docs);
        log.info("全量同步商品到 ES 完成，共 {} 条", docs.size());
    }

    @Override
    public void addToIndex(Long spuId) {
        PmsSpu spu = spuMapper.selectById(spuId);
        if (spu == null) return;
        ProductDocument doc = new ProductDocument();
        doc.setId(spu.getId());
        doc.setName(spu.getName());
        doc.setDescription(spu.getDescription());
        doc.setBrandId(spu.getBrandId());
        doc.setCategoryId(spu.getCategoryId());
        doc.setPrice(spu.getPrice().doubleValue());
        doc.setPic(spu.getPic());
        doc.setSort(spu.getSort());
        if (spu.getBrandId() != null) {
            PmsBrand brand = brandMapper.selectById(spu.getBrandId());
            if (brand != null) doc.setBrandName(brand.getName());
        }
        if (spu.getCategoryId() != null) {
            PmsCategory category = categoryMapper.selectById(spu.getCategoryId());
            if (category != null) doc.setCategoryName(category.getName());
        }
        productRepository.save(doc);
        log.info("增量同步商品到 ES: spuId={}", spuId);
    }

    @Override
    public void removeFromIndex(Long spuId) {
        productRepository.deleteById(spuId);
    }

    @Override
    public List<ProductDocument> search(String keyword, int pageNum, int pageSize,
                                         Long brandId, Long categoryId, String sort) {
        // 记录搜索热词
        stringRedisTemplate.opsForZSet().incrementScore(
                RedisKeyConstant.HOT_SEARCH_PREFIX, keyword, 1);

        // 构建查询
        NativeQuery query = buildSearchQuery(keyword, pageNum, pageSize, brandId, categoryId, sort);
        SearchHits<ProductDocument> hits = elasticsearchTemplate.search(query, ProductDocument.class);
        return hits.getSearchHits().stream().map(SearchHit::getContent).toList();
    }

    private NativeQuery buildSearchQuery(String keyword, int pageNum, int pageSize,
                                          Long brandId, Long categoryId, String sort) {
        co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery.Builder boolBuilder =
                new co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery.Builder();

        // 关键词搜索
        boolBuilder.should(s -> s.match(m -> m.field("name").query(keyword).boost(2.0f)));
        boolBuilder.should(s -> s.match(m -> m.field("description").query(keyword).boost(1.0f)));
        boolBuilder.minimumShouldMatch("1");

        // 品牌筛选
        if (brandId != null) {
            boolBuilder.filter(f -> f.term(t -> t.field("brandId").value(brandId)));
        }
        // 分类筛选
        if (categoryId != null) {
            boolBuilder.filter(f -> f.term(t -> t.field("categoryId").value(categoryId)));
        }

        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.bool(boolBuilder.build()))
                .withPageable(PageRequest.of(pageNum - 1, pageSize))
                .withSort(sort != null ? getSort(sort) : Sort.unsorted())
                .build();

        return query;
    }

    @Override
    public List<String> getSuggestions(String keyword) {
        // 简化版：用 ES match 查询 name 字段的前缀匹配
        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.match(m -> m.field("name").query(keyword)))
                .withPageable(PageRequest.of(0, 5))
                .build();
        SearchHits<ProductDocument> hits = elasticsearchTemplate.search(query, ProductDocument.class);
        return hits.getSearchHits().stream()
                .map(hit -> hit.getContent().getName())
                .toList();
    }

    @Override
    public List<String> getHotWords(int count) {
        var tuples = stringRedisTemplate.opsForZSet()
                .reverseRangeWithScores(RedisKeyConstant.HOT_SEARCH_PREFIX, 0, count - 1);
        if (tuples == null) return List.of();
        return tuples.stream()
                .map(ZSetOperations.TypedTuple::getValue)
                .toList();
    }

    private Sort getSort(String sort) {
        return switch (sort) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "price");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "price");
            case "sort_desc" -> Sort.by(Sort.Direction.DESC, "sort");
            default -> Sort.unsorted();
        };
    }
}
