package com.autopartsstore.model;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public class Order {
    private int orderId;
    private int customerId;
    private Date orderDate;
    private BigDecimal totalAmount;
    private String status; // "pending", "processing", "completed", "cancelled"
    private String notes;
    private List<OrderDetail> orderDetails;

    // Геттеры и сеттеры
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public Date getOrderDate() { return orderDate; }
    public void setOrderDate(Date orderDate) { this.orderDate = orderDate; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public List<OrderDetail> getOrderDetails() { return orderDetails; }
    public void setOrderDetails(List<OrderDetail> orderDetails) { this.orderDetails = orderDetails; }

    // Дополнительные методы
    public String getStatusRu() {
        if (status == null) return "Неизвестно";
        switch (status) {
            case "pending": return "Ожидает";
            case "processing": return "В обработке";
            case "completed": return "Завершен";
            case "cancelled": return "Отменен";
            default: return status;
        }
    }

    public String getFormattedDate() {
        if (orderDate == null) return "Не указана";
        return new java.text.SimpleDateFormat("dd.MM.yyyy HH:mm").format(orderDate);
    }

    // Для совместимости с таблицей
    public String getCustomerName() {
        // Этот метод должен возвращать имя клиента, но его нужно получать из БД
        // Временно возвращаем null
        return null;
    }

    public String getCustomerPhone() {
        // Этот метод должен возвращать телефон клиента
        return null;
    }
}