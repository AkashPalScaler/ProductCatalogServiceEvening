package com.scaler.productcatalogserviceevening.repository;

import com.scaler.productcatalogserviceevening.models.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {
    Optional<Category> findByName(String name);

    // JPQL
    @Query("Select avg(p.price) from Product p where p.category.name= :categoryName")
    Double findAveragePriceByCategoryName(String categoryName);

    @Query("Select c from Category c left join fetch c.products")
    List<Category> findAllWithProducts();

}

//Hibernate: select p1_0.id,c1_0.id,c1_0.created_at,c1_0.description,c1_0.name,c1_0.state,c1_0.updated_at,p1_0.created_at,p1_0.description,p1_0.image_url,p1_0.name,p1_0.price,p1_0.state,p1_0.stock,p1_0.updated_at from product
//p1_0 left join category c1_0 on c1_0.id=p1_0.category_id where p1_0.state=? limit ?

