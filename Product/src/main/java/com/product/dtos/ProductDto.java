package com.product.dtos;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.product.entity.Product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductDto {
	
	private String id;

    private String name;
    private String description;
    private double price;
    private String category;
    private String brand;
    private int stock;

    private List<String> tags;
    private Map<String, String> attributes;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
