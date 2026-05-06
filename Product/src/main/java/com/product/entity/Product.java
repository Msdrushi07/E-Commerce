package com.product.entity;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "products")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Product implements Serializable {

	private static final long serialVersionUID = 1L;
	
    @Id
    private String id;

    @Indexed
    private String name;
    private String description;
    private double price;
    @Indexed
    private String category;
    private String brand;
    private int stock;

    private List<String> tags;
    private Map<String, String> attributes;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
