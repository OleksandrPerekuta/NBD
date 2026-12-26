package com.operekuta.nbd.repository;

import com.operekuta.nbd.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findAllByUserIdOrderByOrderDateDesc(Long userId);
}
