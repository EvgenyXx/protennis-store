package com.protennis.store.modules.product.repository;

import com.protennis.store.modules.product.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product,Long> {

    //проверка уникальности имени товара
    boolean existsByName(String productName);
}
