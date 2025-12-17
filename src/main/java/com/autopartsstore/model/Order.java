package com.autopartsstore.model;

import java.sql.Timestamp;
import java.math.BigDecimal;
import java.util.List;

public class Order {
    private int orderId;
    private int customerId;
    private Timestamp orderDate;
    private BigDecimal totalAmount;
    private String status; // pending, processing, completed, cancelled
    private String notes;

    // Для отображения в GUI
    private String customerName;
    private String customerPhone;
    private List<OrderDetail> orderDetails;

    // Конструкторы
    public Order() {
        this.totalAmount = BigDecimal.ZERO;
        this.status = "pending";
    }

    public Order(int customerId, BigDecimal totalAmount, String status) {
        this();
        this.customerId = customerId;
        this.totalAmount = totalAmount != null ? totalAmount : BigDecimal.ZERO;
        this.status = status != null ? status : "pending";
    }

    public Order(int customerId, BigDecimal totalAmount, String status, String notes) {
        this(customerId, totalAmount, status);
        this.notes = notes;
    }

    // Геттеры и сеттеры
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public Timestamp getOrderDate() { return orderDate; }
    public void setOrderDate(Timestamp orderDate) { this.orderDate = orderDate; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount != null ? totalAmount : BigDecimal.ZERO;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) {
        this.status = status != null ? status : "pending";
    }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public List<OrderDetail> getOrderDetails() { return orderDetails; }
    public void setOrderDetails(List<OrderDetail> orderDetails) { this.orderDetails = orderDetails; }

    /**
     * Получить статус на русском
     */
    public String getStatusRu() {
        switch (status.toLowerCase()) {
            case "pending": return "Ожидает";
            case "processing": return "В обработке";
            case "completed": return "Завершен";
            case "cancelled": return "Отменен";
            default: return status;
        }
    }

    /**
     * Получить цвет для статуса
     */


    /**
     * Получить форматированную дату
     */
    public String getFormattedDate() {
        if (orderDate != null) {
            return new java.text.SimpleDateFormat("dd.MM.yyyy HH:mm").format(orderDate);
        }
        return "Не указано";
    }

    @Override
    public String toString() {
        return String.format("Заказ #%d от %s - %s руб.",
                orderId, getFormattedDate(), totalAmount);
    }
}