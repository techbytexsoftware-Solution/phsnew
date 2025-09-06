package com.phs.repository;

import com.phs.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    @Query(value = """
            SELECT DISTINCT o.* FROM orders o
            JOIN order_items oi ON o.id = oi.order_id
            WHERE oi.seller_id = :sellerId
            """, nativeQuery = true)
    List<Order> findOrdersBySellerId(@Param("sellerId") String sellerId);
}
