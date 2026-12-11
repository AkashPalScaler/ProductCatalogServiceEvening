package com.scaler.productcatalogserviceevening.services;

import com.scaler.productcatalogserviceevening.models.Category;
import com.scaler.productcatalogserviceevening.models.Product;
import com.scaler.productcatalogserviceevening.models.State;
import com.scaler.productcatalogserviceevening.repository.CategoryRepository;
import com.scaler.productcatalogserviceevening.repository.ProductRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import javax.swing.text.html.Option;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Primary
@Service
public class StorageProductService implements IProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public StorageProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }


    @Override
    public Product updateProduct(Product product) {
        Optional<Product> optionalProduct = productRepository.findByIdAndState(product.getId(), State.ACTIVE);
        if(optionalProduct.isEmpty()){
            return null;
        }
        Product existing = optionalProduct.get();
        Date now = new Date();
        product.setId(existing.getId());
        product.setState(State.ACTIVE);
        product.setCreatedAt(existing.getCreatedAt());
        product.setUpdatedAt(now);
        if(product.getCategory() != null){
            product.setCategory(findOrCreateCategory(product.getCategory()));
        }
        return productRepository.save(product);
    }

    @Override
    public Page<Product> searchProduct(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        if(minPrice == null && maxPrice == null){
            return productRepository.findAllByState(State.ACTIVE, pageable);
        }
        BigDecimal minimumPrice = minPrice == null ? BigDecimal.ZERO : minPrice;
        BigDecimal maximumPrice = maxPrice == null ? new BigDecimal("1000000") : maxPrice;

        return productRepository.findAllByPriceBetweenAndState(minimumPrice, maximumPrice, State.ACTIVE, pageable);
    }


    @Override
    public Product getProductById(UUID id) {
        return productRepository.findByIdAndState(id, State.ACTIVE).orElse(null);

    }


    // Not using anymore
    @Override
    public List<Product> getAllProducts() {
//        return productRepository.findAllByState(State.ACTIVE);
        return null;
    }

    @Override
    public Product createProduct(Product product) {
        Date now = new Date();
        product.setId(null);
        product.setCreatedAt(now);
        product.setUpdatedAt(now);
        product.setState(State.ACTIVE);
//        product.setCategory(findOrCreateCategory(product.getCategory()));
        product = productRepository.save(product);
        return product;
    }



    public Category findOrCreateCategory(Category category) {
        System.out.println("findOrCreateCategory");
        Optional<Category> optionalCategory = categoryRepository.findByName(category.getName());
        if (optionalCategory.isPresent()) {
            return optionalCategory.get();
        }

        Category newCategory = new Category();
        newCategory.setId(null);
        newCategory.setName(category.getName());
        newCategory.setDescription(category.getDescription());
        Date now = new Date();
        newCategory.setState(State.ACTIVE);
        newCategory.setCreatedAt(now);
        newCategory.setUpdatedAt(now);

        return categoryRepository.save(newCategory);
    }
    @Override
    public boolean deleteProduct(UUID id) {
        Optional<Product> optionalProduct = productRepository.findByIdAndState(id, State.ACTIVE);
        if (optionalProduct.isEmpty()) {
            return false;
        }

        Product product = optionalProduct.get();
        product.setState(State.INACTIVE);
        product.setUpdatedAt(new Date());
        productRepository.save(product);
        return true;
    }

}
// findOrCreate


// SOFT DELETE - INACTIVE - HW
// Break till 10:28 PM