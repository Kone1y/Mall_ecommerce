package com.mall.model.repository;

import com.mall.model.document.ProductDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.List;

public interface ProductDocumentRepository extends ElasticsearchRepository<ProductDocument, Long> {

    List<ProductDocument> findByNameOrDescription(String name, String description);
}
