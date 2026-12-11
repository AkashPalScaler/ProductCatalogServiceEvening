package com.scaler.productcatalogserviceevening.services;

import com.scaler.productcatalogserviceevening.models.Category;
import com.scaler.productcatalogserviceevening.models.Product;
import com.scaler.productcatalogserviceevening.models.State;
import com.scaler.productcatalogserviceevening.repository.CategoryRepository;
import com.scaler.productcatalogserviceevening.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class StorageProductServiceTest {
    @Mock
    private ProductRepository productRepository; // new ProductRepositoryMock()
    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private StorageProductService storageProductService; // By default :  new StorageProductServioce(new prodRepoMock(), new categoryRepoMock())

    @Test
    void createProduct_clientSendsAnId_createdWithoutClientIdAndWithDates(){
        Product input = new Product();
        input.setId(UUID.randomUUID());
        input.setName("Mascara");

        Category category = new Category();
        category.setName("Beauty");

        input.setCategory(category);

        when(productRepository.save(any(Product.class))).thenAnswer(i -> i.getArgument(0));
//        when(categoryRepository.findByName(any(String.class))).thenReturn(Optional.of(new Category()));

        Product result = storageProductService.createProduct(input);

        assertThat(result.getName()).isEqualTo("Mascara");

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(captor.capture());

        assertThat(captor.getValue().getId()).isNull();
        assertThat(captor.getValue().getName()).isEqualTo("Mascara");

    }

    @Test
    void searchProduct_clientSendsMinPriceAndPagination_filtersByMinPrice(){
        Pageable pageable = PageRequest.of(0, 10);

        storageProductService.searchProduct(new BigDecimal("100"), null, pageable);

        verify(productRepository).findAllByPriceBetweenAndState(eq(new BigDecimal("100")),any(BigDecimal.class) , eq(State.ACTIVE), eq(pageable));
    }

    @Test
    void createProduct_weakTest_onlyChecksThatSaveWasCalled() {
        storageProductService.createProduct(new Product());

        verify(productRepository).save(any());
    }
}
// Matcher rule: if one value in the call uses a matcher (eq, any), all values in that call must use one.
