package com.smartresto.personal.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smartresto.personal.database.entity.OrderEntity;
import com.smartresto.personal.database.entity.OrderItemEntity;

import java.util.List;

@Dao
public interface OrderDao {
    @Query("SELECT * FROM pos_orders ORDER BY createdAtMs DESC")
    List<OrderEntity> getAllOrders();

    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    List<OrderItemEntity> getItemsForOrder(String orderId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrder(OrderEntity order);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrderItems(List<OrderItemEntity> items);

    @Query("UPDATE pos_orders SET status = :status, updatedAtMs = :updatedAtMs, completedAtMs = :completedAtMs WHERE orderId = :orderId")
    void updateOrderStatus(String orderId, String status, long updatedAtMs, long completedAtMs);
}