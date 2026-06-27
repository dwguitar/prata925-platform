package com.prata925.infrastructure.adapter.in.web;

import com.prata925.application.service.SearchService;
import com.prata925.infrastructure.adapter.in.web.api.SearchApi;
import com.prata925.infrastructure.adapter.in.web.dto.ProductSummary;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SearchController implements SearchApi {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @Override
    public ResponseEntity<List<ProductSummary>> searchProducts(String q, Integer limit) {
        return ResponseEntity.ok(searchService.search(q, limit));
    }
}
