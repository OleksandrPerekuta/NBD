package com.operekuta.nbd.order.controller;

import com.operekuta.nbd.checkout.dto.OrderView;
import com.operekuta.nbd.order.service.OrderService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public List<OrderView> history(Authentication authentication) {
        return orderService.findHistory(authentication);
    }
}
