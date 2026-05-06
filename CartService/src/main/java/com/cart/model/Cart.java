package com.cart.model;

import java.util.List;

import lombok.Data;

@Data
public class Cart {

    private String userId;
    private List<CartItem> items;
    private double totalPrice;
}
