package com.scaler.productcatalogserviceevening.mappers;

import com.scaler.productcatalogserviceevening.dtos.CategoryDto;
import com.scaler.productcatalogserviceevening.dtos.ProductDto;
import com.scaler.productcatalogserviceevening.models.Category;
import com.scaler.productcatalogserviceevening.models.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {
    public ProductDto toDto(Product product){
        ProductDto productDto = new ProductDto();
        productDto.setId(product.getId());
        productDto.setName(product.getName());
        productDto.setDescription(product.getDescription());
        productDto.setPrice(product.getPrice());
        productDto.setImageUrl(product.getImageUrl());

        if(product.getCategory()!=null){
            CategoryDto categoryDto = new CategoryDto();
            categoryDto.setId(product.getCategory().getId());
            categoryDto.setName(product.getCategory().getName());
            categoryDto.setDescription(product.getCategory().getDescription());

            productDto.setCategory(categoryDto);
        }

        return productDto;
    }

    public Product applyPatch(Product existing, ProductDto patch){
        if(patch == null){
            return existing;
        }
        if(patch.getName() != null){
            existing.setName(patch.getName());
        }
        if(patch.getDescription() != null){
            existing.setDescription(patch.getDescription());
        }
        if(patch.getPrice() != null){
            existing.setPrice(patch.getPrice());
        }
        if(patch.getImageUrl() != null){
            existing.setImageUrl(patch.getImageUrl());
        }
        if(patch.getCategory() != null){
            Category category = new Category();
            category.setId(patch.getCategory().getId());
            category.setName(patch.getCategory().getName());
            category.setDescription(patch.getCategory().getDescription());
            existing.setCategory(category);
        }
        return existing;
    }

    public Product toEntity(ProductDto productDto){
        Product product = new Product();
        product.setId(productDto.getId());
        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setPrice(productDto.getPrice());
        product.setImageUrl(productDto.getImageUrl());

        if(productDto.getCategory() != null){
            Category category = new Category();
            category.setId(productDto.getCategory().getId());
            category.setName(productDto.getCategory().getName());
            category.setDescription(productDto.getCategory().getDescription());
            product.setCategory(category);
        }
        return product;
    }
}
