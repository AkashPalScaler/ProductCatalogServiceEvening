package com.scaler.productcatalogserviceevening.mappers;

import com.scaler.productcatalogserviceevening.dtos.ProductDto;
import com.scaler.productcatalogserviceevening.models.Category;
import com.scaler.productcatalogserviceevening.models.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class ProductMapperTest {
    private ProductMapper productMapper;
    @BeforeEach
    public void setup(){
        productMapper = new ProductMapper();
    }
    @Test
    @DisplayName("Calling toDto with product(all fields) returns productDto with all fields and category copied successfully")
    void callToDto_product_copiesFieldsAndCategorySuccessfully(){
        Product product = new Product();
        product.setId(1L);
        product.setName("Macbook Pro");
        product.setDescription("Macbook Pro 13inch 24 GB Nano display");
        product.setImageUrl("https://www.google.com");
        product.setPrice(new BigDecimal("1000.0"));

        Category category = new Category();
        category.setId(1L);
        category.setName("Laptop");
        product.setCategory(category);

        ProductDto productDto = productMapper.toDto(product);

        assertThat(productDto.getId()).isEqualTo(1l);
        assertThat(productDto.getName()).isEqualTo("Macbook Pro");
        assertThat(productDto.getPrice()).isEqualTo(new BigDecimal("1000.0"));
        assertThat(productDto.getCategory().getId()).isEqualTo(1L);
        assertThat(productDto.getCategory().getName()).isEqualTo("Laptop");
    }

    @Test
    @DisplayName("Calling toDto with product(all fields except category) returns productDto with all fields copied successfully and category set as null")
    void callToDto_product_copiesFieldsAndCategorySetAsNull(){
        Product product = new Product();
        product.setId(1L);
        product.setName("Macbook Pro");
        product.setDescription("Macbook Pro 13inch 24 GB Nano display");
        product.setImageUrl("https://www.google.com");
        product.setPrice(new BigDecimal("1000.0"));

        ProductDto productDto = productMapper.toDto(product);

        assertThat(productDto.getId()).isEqualTo(1l);
        assertThat(productDto.getName()).isEqualTo("Macbook Pro");
        assertThat(productDto.getPrice()).isEqualTo(new BigDecimal("1000.0"));
        assertThat(productDto.getCategory()).isNull();

    }

}
