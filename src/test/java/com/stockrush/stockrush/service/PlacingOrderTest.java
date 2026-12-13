package com.stockrush.stockrush.service;

import com.stockrush.stockrush.dto.PlaceOrderDto;
import com.stockrush.stockrush.entity.Product;
import com.stockrush.stockrush.repository.OrderRepository;
import com.stockrush.stockrush.repository.ProductRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@SpringBootTest
public class PlacingOrderTest {

    @Autowired
    OrderService orderService;
    @Autowired
    OrderRepository orderRepository;
    @Autowired
    ProductRepository productRepository;
    @Autowired
    StringRedisTemplate stringRedisTemplate;

    @BeforeEach
    void resetData() throws InterruptedException {
        stringRedisTemplate.opsForValue().set("stock:1", "50");
        Product product = productRepository.getProductByProductId(1L).get();
        product.setStock(50);
        productRepository.save(product);

        orderRepository.deleteAllByProductId(1L);
    }

    /** Need order id (long) and PlaceOrderDto (ProductId(int), Quantity(int) */
    @Test
    void ConcurrentPurchases_oversellWithoutAtomicCheck() throws InterruptedException {
        //Arrange

        PlaceOrderDto placeOrderDto =
                PlaceOrderDto.builder().quantity(1).productId(1L).build();

        ExecutorService pool = Executors.newFixedThreadPool(100);
        CountDownLatch done = new CountDownLatch(100);
        CountDownLatch start = new CountDownLatch(1);

        for (int i = 0; i < 100; i++) {
                pool.execute(

                        () -> {

                            try {
                                start.await();
                                orderService.placeOrder(1L,  placeOrderDto);
                            } catch (InterruptedException e) {
                                throw new RuntimeException(e);
                            }
                            finally {
                                done.countDown();
                            }
                }

                );
        }
        start.countDown();
        done.await(10, TimeUnit.SECONDS);
        pool.shutdown();

        Assertions.assertEquals(
                50,
                orderRepository.countByProductId(1L));

    }
}
