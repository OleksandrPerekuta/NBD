package com.operekuta.nbd.order.controller;

import com.operekuta.nbd.checkout.dto.OrderView;
import com.operekuta.nbd.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.Authentication;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
@RequestMapping("/orders")
@Tag(name = "Orders")
@SecurityRequirement(name = "sessionCookie")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    @Operation(summary = "Get purchase history")
    public List<OrderView> history(Authentication authentication) {
        return orderService.findHistory(authentication);
    }

    @GetMapping(produces = MediaType.TEXT_HTML_VALUE)
    @Operation(summary = "Open the purchase history page")
    public String page(Authentication authentication, Model model) {
        model.addAttribute("orders", orderService.findHistory(authentication));
        return "order-history";
    }
}
