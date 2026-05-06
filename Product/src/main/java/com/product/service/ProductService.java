package com.product.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.product.entity.Product;

public interface ProductService {
	
	Product create(Product product);
	Product getById(String id);
	 List<Product> getAll();
	 List<Product> search(String keyword);
	 List<Product> filterByCategory(String category);
	 void delete(String id);
	 Page<Product> getAllPaginated(int page, int size);

}
