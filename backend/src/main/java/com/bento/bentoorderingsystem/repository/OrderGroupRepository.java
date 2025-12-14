package com.bento.bentoorderingsystem.repository;

import com.bento.bentoorderingsystem.entity.OrderGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface OrderGroupRepository extends JpaRepository<OrderGroup, Long> {
    
    @Query("SELECT og FROM OrderGroup og WHERE og.orderDate = :date ORDER BY og.createdAt DESC")
    List<OrderGroup> findByOrderDate(String date);
    
    @Query("SELECT og FROM OrderGroup og WHERE og.status = :status ORDER BY og.createdAt DESC")
    List<OrderGroup> findByStatus(String status);
    
    @Query("SELECT og FROM OrderGroup og WHERE og.orderDate = :date AND og.status = :status ORDER BY og.createdAt DESC")
    List<OrderGroup> findByOrderDateAndStatus(String date, String status);
    
    @Query("SELECT og FROM OrderGroup og ORDER BY og.createdAt DESC")
    List<OrderGroup> findAllOrderedByCreatedAtDesc();
}
