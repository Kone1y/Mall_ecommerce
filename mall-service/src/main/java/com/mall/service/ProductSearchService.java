package com.mall.service;

import com.mall.model.document.ProductDocument;

import java.util.List;

public interface ProductSearchService {

    void syncAll();

    void addToIndex(Long spuId);

    void removeFromIndex(Long spuId);

    List<ProductDocument> search(String keyword, int pageNum, int pageSize,
                                  Long brandId, Long categoryId, String sort);

    List<String> getSuggestions(String keyword);

    List<String> getHotWords(int count);
}
