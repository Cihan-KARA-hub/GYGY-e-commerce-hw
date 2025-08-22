package org.example.EMiniTicaret.service;

import org.example.EMiniTicaret.entities.Customer;
import org.example.EMiniTicaret.entities.Order;
import org.example.EMiniTicaret.entities.OrderItem;
import org.example.EMiniTicaret.entities.Product;
import org.example.EMiniTicaret.repository.OrderRepository;

import java.util.ArrayList;
import java.util.List;

public class OrderService implements IOrderService {
    private final OrderRepository orderRepository;
    private ProductService productService;
    private CustomerService customerService;


    public OrderService(OrderRepository orderRepository, ProductService productService, CustomerService customerService) {

        this.orderRepository = orderRepository;
        this.customerService = customerService;
        this.productService = productService;
    }
    // burayı biraz  parçalayalım
    @Override
    public Order createOrder(int orderId, int customerId, int productId) {
        // Müşteri var mı?
        Customer customer = customerService.findById(customerId);
        List<OrderItem> orderItem = orderRepository.ListOrderItem();
        if (customer == null) {
            throw new RuntimeException("Müşteri bulunamadı");
        }
        // Sipariş boş mu?
        if (orderItem == null || orderItem.isEmpty()) {
            throw new RuntimeException("Sipariş boş olamaz");
        }
        // Stok kontrol et
        //buraya yeni bir method yaz kontrol et
        for (OrderItem item : orderItem) {
            Product product = productService.findById(item.getProductId());
            if (product == null) {
                throw new RuntimeException("Ürün bulunamadı: " + item.getProductId());
            }
            if (product.getStock() < item.getQuantity()) {
                throw new RuntimeException("Stok yetersiz: " + product.getName());
            }
        }
        // Sipariş oluştur
        Order order = new Order();
        order.setId(orderId);
        order.setCustomerId(customerId);
        double total = 0;
        for (OrderItem item : orderItem) {
            Product product = productService.findById(item.getProductId());
            // Stok azalt
            product.setStock(product.getStock() - item.getQuantity());
            productService.addProduct(product);

            // Fiyat hesapla
            double price = product.getPrice() * item.getQuantity();
            item.setPrice(price);
            total += price;
        }

        order.setOrderItemList(orderItem);
        order.setTotalPrice(total);
        orderRepository.add(order);

        return order;
    }

    @Override
    public Order findOrderById(int id) {
        return orderRepository.findById(id);
    }

    @Override
    public List<Order> getCustomerOrders(int customerId) {
        List<Order> customerOrders = new ArrayList<>();
        List<Order> allOrders = orderRepository.findAllProductId(customerId);
        for (Order order : allOrders) {
            if (order.getCustomerId() == customerId) {
                customerOrders.add(order);
            }
        }
        return customerOrders;
    }

    @Override
    public void displayOrderDetails(int orderId) {
        Order order = orderRepository.findById(orderId);
        if (order == null) {
            System.out.println("Sipariş bulunamadı");
            return;
        }
        Customer customer = customerService.findById(order.getCustomerId());

        System.out.println("=== Sipariş Detayları ===");
        System.out.println("ID: " + order.getId());
        System.out.println("Müşteri: " + (customer != null ? customer.getName() : "Bilinmeyen"));
        System.out.println("Toplam: " + order.getTotalPrice() + " TL");
        System.out.println("Ürünler:");

        for (OrderItem item : order.getOrderItemList()) {
            Product product = productService.findById(item.getProductId());
            String productName = product != null ? product.getName() : "Bilinmeyen";
            System.out.println("- " + productName + " x" + item.getQuantity() + " = " + item.getPrice() + " TL");
        }
    }

    @Override
    public void displayOrderStatistics() {
        List<Order> allOrders = orderRepository.findAll();

        if (allOrders.isEmpty()) {
            System.out.println("Henüz sipariş yok");
            return;
        }

        int totalOrders = allOrders.size();
        double totalRevenue = 0;

        for (Order order : allOrders) {
            totalRevenue += order.getTotalPrice();
        }

        System.out.println("=== Sipariş İstatistikleri ===");
        System.out.println("Toplam Sipariş: " + totalOrders);
        System.out.println("Toplam Gelir: " + totalRevenue + " TL");
        System.out.println("Ortalama Sipariş: " + (totalRevenue / totalOrders) + " TL");
    }

    @Override
    public void addOrderItem(int productId, int stockQuantity) {
        Product product = productService.findById(productId);
        if (product == null) {
            throw new RuntimeException("Böyle bir ürün yok ");
        }
        OrderItem orderItem = new OrderItem();
        orderItem.setProductId(productId);

        if (productService.hasStock(productId,stockQuantity)) {
            throw new RuntimeException("Yeterli stok yok ");
        }
        orderItem.setQuantity(stockQuantity);
        orderItem.setPrice(product.getPrice() * stockQuantity);
        orderRepository.addOrderItem(orderItem);
    }
}