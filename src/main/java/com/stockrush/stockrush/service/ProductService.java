package com.stockrush.stockrush.service;

import com.stockrush.stockrush.dto.CreateProductRequestDto;
import com.stockrush.stockrush.dto.ProductDto;
import com.stockrush.stockrush.entity.Product;
import com.stockrush.stockrush.exception.ProductNotFoundException;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import com.stockrush.stockrush.repository.ProductRepository;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {
    ProductRepository productRepository;
    StringRedisTemplate stringRedisTemplate;

    public ProductService(ProductRepository productRepository, StringRedisTemplate stringRedisTemplate) {
        this.productRepository = productRepository;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public List<ProductDto> getAllProducts() {
        List<Product> productList = productRepository.findAll();
        return toDto(productList);
    }

    @Cacheable(value = "product_cache", key = "#id")
    public ProductDto getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        return toDto(product);
    }

    public ProductDto toDto(Product product) {
        ProductDto productDto = new ProductDto();
        productDto.setProductId(product.getProductId());
        productDto.setProductName(product.getProductName());
        productDto.setPrice(product.getPrice());
        productDto.setStock(product.getStock());

        return productDto;
    }
    public List<ProductDto> toDto(List<Product> products) {
        List<ProductDto> productDtos = new ArrayList<>();
        for (Product product : products) {
            productDtos.add(toDto(product));
        }
        return productDtos;
    }

    public Product toEntity(ProductDto productDto) {
        Product product = new Product();
        product.setProductId(productDto.getProductId());
        product.setProductName(productDto.getProductName());
        product.setPrice(productDto.getPrice());
        product.setStock(productDto.getStock());

        return product;
    }

    public List<Product> toEntity(List<ProductDto> productDtos) {
        List<Product> products = new ArrayList<>();
        for (ProductDto productDto : productDtos) {
            products.add(toEntity(productDto));
        }
        return products;
    }

    @CachePut(value = "product_cache", key = "#result.getProductId()")
    public ProductDto addProduct(CreateProductRequestDto createProductRequestDto) {
        Product product = new Product();
        product.setProductName(createProductRequestDto.getProductName());
        product.setPrice(createProductRequestDto.getPrice());
        product.setStock(createProductRequestDto.getStock());

        Product savedProduct = productRepository.save(product);

        stringRedisTemplate.opsForValue().set
                ("stock:" + savedProduct.getProductId(), String.valueOf(savedProduct.getStock()));

        return toDto(savedProduct);
    }

}
