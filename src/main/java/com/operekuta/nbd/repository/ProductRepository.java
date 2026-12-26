package com.operekuta.nbd.repository;

import com.operekuta.nbd.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findAllByOrderByNameAsc();

    Page<Product> findAllByOrderByNameAsc(Pageable pageable);

    Page<Product> findAllByCategoryIgnoreCaseOrderByNameAsc(String category, Pageable pageable);

    boolean existsByCategoryIgnoreCase(String category);

    @Query("select distinct p.category from Product p where p.category is not null order by p.category")
    List<String> findCategories();
}
