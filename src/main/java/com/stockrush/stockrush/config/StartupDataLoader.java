package com.stockrush.stockrush.config;

import com.stockrush.stockrush.entity.Product;
import com.stockrush.stockrush.repository.ProductRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class StartupDataLoader implements ApplicationRunner {

    ProductRepository productRepository;
    StringRedisTemplate stringRedisTemplate;

    StartupDataLoader(ProductRepository productRepository,
                      StringRedisTemplate stringRedisTemplate) {
        this.productRepository = productRepository;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (productRepository.count() == 0) {

            Product product1 = new Product("Laptop", 1500, 50);
            Product product2 = new Product("Smart Watch", 100, 100);
            Product product3 = new Product("Play station", 1000, 10);

            productRepository.save(product1);
            productRepository.save(product2);
            productRepository.save(product3);


        }
        List<Product> products = productRepository.findAll();
        for (Product product : products) {
            stringRedisTemplate.opsForValue().setIfAbsent("stock:" + product.getProductId(), String.valueOf(product.getStock()));
        }

    }
}
