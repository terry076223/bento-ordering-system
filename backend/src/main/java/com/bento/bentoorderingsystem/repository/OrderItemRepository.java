package com.bento.bentoorderingsystem.repository;

import com.bento.bentoorderingsystem.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    
    @Query("SELECT oi FROM OrderItem oi WHERE oi.orderGroup.id = :groupId ORDER BY oi.createdAt ASC")
    List<OrderItem> findByOrderGroupId(Long groupId);
    
    @Query("SELECT oi FROM OrderItem oi WHERE oi.orderGroup.id = :groupId AND oi.userName = :userName AND oi.itemType = 'MEAL'")
    List<OrderItem> findMealsByGroupIdAndUserName(Long groupId, String userName);
    
    @Query("SELECT DISTINCT oi.userName FROM OrderItem oi WHERE oi.orderGroup.id = :groupId ORDER BY oi.userName")
    List<String> findDistinctUserNamesByGroupId(Long groupId);
}
