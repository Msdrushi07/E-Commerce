package com.product.service;

import java.time.LocalDateTime;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import java.util.List;

import org.springframework.stereotype.Service;

import com.product.entity.Product;
import com.product.repository.ProductRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductRepository repository;

    @CacheEvict(value = "products", allEntries = true)
    public Product create(Product product) {
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        return repository.save(product);
    }

    @Cacheable(value = "products", key = "#id")
    public Product getById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    @Cacheable(value = "products")
    public List<Product> getAll() {
    	log.info("fetching from database");
        return repository.findAll();
    }

    public List<Product> search(String keyword) {
        return repository.findByNameContainingIgnoreCase(keyword);
    }

    public List<Product> filterByCategory(String category) {
        return repository.findByCategory(category);
    }

    public void delete(String id) {
        repository.deleteById(id);
    }
    
    @Cacheable(value = "products", key = "#page + '-' + #size")  // Different pages → different cache entries
    public Page<Product> getAllPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return repository.findAll(pageable);
    }
    
 //   db.products.createIndex({ name: 1 });
 //   db.products.createIndex({ category: 1 });
    
}
