package com.scaler.productcatalogserviceevening.mappers;

import com.scaler.productcatalogserviceevening.dtos.CategoryDto;
import com.scaler.productcatalogserviceevening.dtos.ProductDto;
import com.scaler.productcatalogserviceevening.models.Category;
import com.scaler.productcatalogserviceevening.models.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;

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
        UUID productId = UUID.randomUUID();
        product.setId(productId);
        product.setName("Macbook Pro");
        product.setDescription("Macbook Pro 13inch 24 GB Nano display");
        product.setImageUrl("https://www.google.com");
        product.setPrice(new BigDecimal("1000.0"));

        Category category = new Category();
        UUID categoryId = UUID.randomUUID();
        category.setId(categoryId);
        category.setName("Laptop");
        product.setCategory(category);

        ProductDto productDto = productMapper.toDto(product);

        assertThat(productDto.getId()).isEqualTo(productId);
        assertThat(productDto.getName()).isEqualTo("Macbook Pro");
        assertThat(productDto.getPrice()).isEqualTo(new BigDecimal("1000.0"));
        assertThat(productDto.getCategory().getId()).isEqualTo(categoryId);
        assertThat(productDto.getCategory().getName()).isEqualTo("Laptop");
    }

    @Test
    @DisplayName("Calling toDto with product(all fields except category) returns productDto with all fields copied successfully and category set as null")
    void callToDto_product_copiesFieldsAndCategorySetAsNull(){
        Product product = new Product();
        UUID productId = UUID.randomUUID();
        product.setId(productId);
        product.setName("Macbook Pro");
        product.setDescription("Macbook Pro 13inch 24 GB Nano display");
        product.setImageUrl("https://www.google.com");
        product.setPrice(new BigDecimal("1000.0"));

        ProductDto productDto = productMapper.toDto(product);

        assertThat(productDto.getId()).isEqualTo(productId);
        assertThat(productDto.getName()).isEqualTo("Macbook Pro");
        assertThat(productDto.getPrice()).isEqualTo(new BigDecimal("1000.0"));
        assertThat(productDto.getCategory()).isNull();

    }

    @Test
    @DisplayName("applyPatch with only name updates name and leaves every other field unchanged")
    void applyPatch_onlyName_updatesNameAndKeepsOtherFields(){
        Product existing = new Product();
        existing.setId(UUID.randomUUID());
        existing.setName("Macbook Pro");
        existing.setDescription("Old description");
        existing.setImageUrl("https://old.url");
        existing.setPrice(new BigDecimal("1000.0"));

        ProductDto patch = new ProductDto();
        patch.setName("Macbook Air");

        Product result = productMapper.applyPatch(existing, patch);

        assertThat(result).isSameAs(existing);
        assertThat(result.getName()).isEqualTo("Macbook Air");
        assertThat(result.getDescription()).isEqualTo("Old description");
        assertThat(result.getImageUrl()).isEqualTo("https://old.url");
        assertThat(result.getPrice()).isEqualTo(new BigDecimal("1000.0"));
    }

    @Test
    @DisplayName("applyPatch with only price updates price and leaves name and description unchanged")
    void applyPatch_onlyPrice_updatesPriceAndKeepsOtherFields(){
        Product existing = new Product();
        existing.setName("Macbook Pro");
        existing.setDescription("Old description");
        existing.setPrice(new BigDecimal("1000.0"));

        ProductDto patch = new ProductDto();
        patch.setPrice(new BigDecimal("1200.0"));

        Product result = productMapper.applyPatch(existing, patch);

        assertThat(result.getPrice()).isEqualTo(new BigDecimal("1200.0"));
        assertThat(result.getName()).isEqualTo("Macbook Pro");
        assertThat(result.getDescription()).isEqualTo("Old description");
    }

    @Test
    @DisplayName("applyPatch never overwrites id and createdAt even when the patch carries an id")
    void applyPatch_neverChangesIdAndCreatedAt(){
        Date createdAt = new Date(1000L);
        Product existing = new Product();
        UUID existingId = UUID.randomUUID();
        existing.setId(existingId);
        existing.setName("Macbook Pro");
        existing.setCreatedAt(createdAt);

        ProductDto patch = new ProductDto();
        patch.setId(UUID.randomUUID());
        patch.setName("Macbook Air");

        Product result = productMapper.applyPatch(existing, patch);

        assertThat(result.getId()).isEqualTo(existingId);
        assertThat(result.getCreatedAt()).isEqualTo(createdAt);
        assertThat(result.getName()).isEqualTo("Macbook Air");
    }

    @Test
    @DisplayName("applyPatch with a category copies the category from the patch")
    void applyPatch_withCategory_updatesCategory(){
        Product existing = new Product();
        existing.setName("Macbook Pro");
        Category oldCategory = new Category();
        oldCategory.setName("Phone");
        existing.setCategory(oldCategory);

        CategoryDto categoryDto = new CategoryDto();
        categoryDto.setName("Laptop");
        categoryDto.setDescription("Portable computers");

        ProductDto patch = new ProductDto();
        patch.setCategory(categoryDto);

        Product result = productMapper.applyPatch(existing, patch);

        assertThat(result.getCategory()).isNotNull();
        assertThat(result.getCategory().getName()).isEqualTo("Laptop");
        assertThat(result.getCategory().getDescription()).isEqualTo("Portable computers");
    }

}
