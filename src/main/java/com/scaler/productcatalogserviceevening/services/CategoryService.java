package com.scaler.productcatalogserviceevening.services;

import com.scaler.productcatalogserviceevening.models.Category;
import com.scaler.productcatalogserviceevening.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }
    public Double findAvgPriceOfCategory(String name){
        //TODO: Add logic
        return categoryRepository.findAveragePriceByCategoryName(name);
    }

    public List<String> getCategoryReport(){
        List<Category> categories = categoryRepository.findAllWithProducts();
        System.out.println("Categories fetched");
        List<String> result = new ArrayList<>();
        for(Category category : categories){
            result.add(category.getName() + " - " + category.getProducts().size());
        }
        return result;
    }
}
// AVG query - in DB