package com.operekuta.nbd.order.service;

import com.operekuta.nbd.checkout.dto.OrderLineView;
import com.operekuta.nbd.checkout.dto.OrderView;
import com.operekuta.nbd.entity.Order;
import com.operekuta.nbd.entity.OrderItem;
import com.operekuta.nbd.entity.User;
import com.operekuta.nbd.repository.OrderRepository;
import com.operekuta.nbd.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<OrderView> findHistory(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user no longer exists"));

        return orderRepository.findAllByUserIdOrderByOrderDateDesc(user.getId()).stream()
                .map(this::toView)
                .toList();
    }

    private OrderView toView(Order order) {
        List<OrderLineView> lines = new ArrayList<>();
        for (OrderItem item : order.getItems()) {
            BigDecimal lineTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            lines.add(new OrderLineView(
                    item.getProduct().getId(),
                    item.getProduct().getName(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    lineTotal
            ));
        }
        return new OrderView(order.getId(), order.getOrderDate(), order.getTotalAmount(), List.copyOf(lines));
    }
}
