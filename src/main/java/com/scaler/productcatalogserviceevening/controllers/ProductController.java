package com.scaler.productcatalogserviceevening.controllers;

import com.scaler.productcatalogserviceevening.dtos.CategoryDto;
import com.scaler.productcatalogserviceevening.dtos.ProductDto;
import com.scaler.productcatalogserviceevening.dtos.ProductPitchDto;
import com.scaler.productcatalogserviceevening.mappers.ProductMapper;
import com.scaler.productcatalogserviceevening.mappers.ProductMapper;
import com.scaler.productcatalogserviceevening.models.Category;
import com.scaler.productcatalogserviceevening.models.Product;
import com.scaler.productcatalogserviceevening.services.IProductService;
import com.scaler.productcatalogserviceevening.services.PitchService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperties;
import org.springframework.context.annotation.Conditional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/products")
public class ProductController {

    IProductService productService;
    PitchService pitchService;
    IProductService supplierService;
    ProductMapper productMapper;

    public ProductController(IProductService productService, PitchService pitchService,@Qualifier("dummyJsonAPIService") IProductService supplierService,  ProductMapper productMapper) {
        this.productService = productService;
        this.pitchService = pitchService;
        this.supplierService = supplierService;
        this.productMapper = productMapper;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable("id") Long id, HttpEntity<Object> httpEntity){

        if(id < 1){
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        Product product = productService.getProductById(id);
        if(product == null){
//            return new  ResponseEntity<>(HttpStatus.NOT_FOUND);
            return ResponseEntity.notFound().build();
        }
//        return new ResponseEntity<>(from(product), HttpStatus.OK);
        return ResponseEntity.ok(productMapper.toDto(product));
    }

    @GetMapping("/{id}/pitch")
    public ResponseEntity<ProductPitchDto> getProductPitchById(@PathVariable("id") Long id, HttpEntity<Object> httpEntity){
        if(id < 1){
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        Product product = productService.getProductById(id);
        if(product == null){
//            return new  ResponseEntity<>(HttpStatus.NOT_FOUND);
            return ResponseEntity.notFound().build();
        }
        String pitch  = pitchService.generatePitch(product);
        ProductPitchDto productPitchDto = new ProductPitchDto();
        productPitchDto.setProductName(product.getName());
        productPitchDto.setProductId(product.getId());
        productPitchDto.setPitchNotification(pitch);
//        return new ResponseEntity<>(from(product), HttpStatus.OK);
        return ResponseEntity.ok(productPitchDto);
    }


    // Find price between some range minPrice and MaxPrice
    // Pageable - combination of page, size, sort
    @GetMapping("/search")
    public PagedModel<ProductDto> searchAllProducts(@RequestParam(required = false) BigDecimal minPrice,
                                              @RequestParam(required = false) BigDecimal maxPrice,
                                              Pageable pageable){
        Page<Product> products = productService.searchProduct(minPrice, maxPrice, pageable);
        Page<ProductDto> productDtos = products.map(product -> productMapper.toDto(product));
        return new PagedModel<>(productDtos);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> replaceProduct(@PathVariable("id") Long id, @RequestBody ProductDto productDto){
        productDto.setId(id);
        Product product = productService.updateProduct(productMapper.toEntity(productDto));
        if(product == null){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(productMapper.toDto(product));
    }


    @PatchMapping("/{id}")
    public ResponseEntity<ProductDto> patchProduct(@PathVariable("id") Long id, @RequestBody ProductDto productDto){
        Product existing = productService.getProductById(id);
        if(existing == null){
            return ResponseEntity.notFound().build();
        }
        Product patched = productMapper.applyPatch(existing, productDto);
        Product updated = productService.updateProduct(patched);
        if(updated == null){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(productMapper.toDto(updated));
    }

    @PostMapping
    public ResponseEntity<ProductDto> createProduct(@RequestBody ProductDto productDto){
        Product product = productService.createProduct(productMapper.toEntity(productDto));
        return ResponseEntity.ok(productMapper.toDto(product));
    }

    @PostMapping("/import")
    public String importProducts(){
        // get all products from supplier and add it in product service
        List<Product> products = supplierService.getAllProducts();
        int count = 0;
        for(Product product : products){
            count++;
            productService.createProduct(product);
        }
        return "All " + count  + "products have been imported";
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable("id") Long id) {
        System.out.println("Delete product");
        if (!productService.deleteProduct(id)) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
