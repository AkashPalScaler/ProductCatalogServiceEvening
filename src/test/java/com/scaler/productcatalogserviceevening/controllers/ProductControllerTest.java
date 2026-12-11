package com.scaler.productcatalogserviceevening.controllers;

import com.scaler.productcatalogserviceevening.clients.AuthClient;
import com.scaler.productcatalogserviceevening.mappers.ProductMapper;
import com.scaler.productcatalogserviceevening.models.Product;
import com.scaler.productcatalogserviceevening.repository.ProductRepository;
import com.scaler.productcatalogserviceevening.services.IProductService;
import com.scaler.productcatalogserviceevening.services.PitchService;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;


@Import(ProductMapper.class)
@WebMvcTest(ProductController.class)
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    //Mock it to bean
    @MockitoBean(name ="storageProductService")
    IProductService productService;

    @MockitoBean(name = "dummyJsonAPIService")
    IProductService supplierService;

    @MockitoBean
    PitchService pitchService;

    @MockitoBean
    AuthClient authClient;

    @Test
    void getProductById_existingProduct_returns200AndTheJson() throws Exception {
        UUID id = UUID.randomUUID();
        Product product = new Product();
        product.setId(id);
        product.setName("Mascara");
        product.setPrice(new BigDecimal("9.99"));

        when(productService.getProductById(id)).thenReturn(product);

        mockMvc.perform(get("/products/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Mascara"))
                .andExpect(jsonPath("$.price").value(9.99));
    }

    @Test
    void createProduct_withoutToken_returns401andNothingSaved() throws Exception {
        mockMvc.perform(post("/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
        ).andExpect(status().isUnauthorized());

        verify(productService, never()).createProduct(any());
    }

}

//A fake, and a spy
//In one test class, replace @MockitoBean AuthClient with a small class that you write (a fake of the auth client that returns a fixed user).
// Write 5 lines: what did you gain, and what did you lose? Then, in the test for updateProduct, use the real ProductMapper with @Spy instead of a mock.
// Answer for the spy: homework/StorageProductServiceSpyTest.java.