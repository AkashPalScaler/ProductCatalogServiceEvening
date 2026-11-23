package com.scaler.productcatalogserviceevening.controllers;

import com.scaler.productcatalogserviceevening.services.CategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }
    @GetMapping("/average/{name}")
    public ResponseEntity<Double> getCategoryAveragePrice(@PathVariable String name){
        Double avgPrice = categoryService.findAvgPriceOfCategory(name);
        if(avgPrice  == null){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(avgPrice);
    }

    @GetMapping("/productcountreport")
    public ResponseEntity<List<String>> getProductCountReport(){
        List<String> result = categoryService.getCategoryReport();
        return ResponseEntity.ok(result);
    }
}

// Marketing team needs a category report - categoryName - No.of products