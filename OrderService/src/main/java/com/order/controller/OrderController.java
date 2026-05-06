package com.order.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.order.entity.Order;
import com.order.service.OrderService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/order")
public class OrderController {
	
	private OrderService orderService;
	
	@PostMapping("/orders/{userId}")
	public ResponseEntity<Order> createOrder(@PathVariable String userId) {
	    return ResponseEntity.ok(orderService.createOrder(userId));
	}

}
