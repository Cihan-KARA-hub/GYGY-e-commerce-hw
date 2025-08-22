package org.example.EMiniTicaret.service;

import org.example.EMiniTicaret.entities.Order;

import java.util.List;

public interface IOrderService {
    Order createOrder(int orderId, int customerId, int productId);

    Order findOrderById(int id);

    List<Order> getCustomerOrders(int customerId);

    void displayOrderDetails(int orderId);

    void displayOrderStatistics();

    void addOrderItem(int productId, int stockQuantity);
}
