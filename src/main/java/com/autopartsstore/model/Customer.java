package com.autopartsstore.model;

import java.sql.Timestamp;
import java.math.BigDecimal;

public class Customer {
    private int customerId;
    private String fullName;
    private String phone;
    private String email;
    private String address;
    private BigDecimal discount;
    private Timestamp createdAt;

    // Для статистики (не сохраняется в БД)
    private int totalOrders;
    private BigDecimal totalSpent;

    // Конструкторы
    public Customer() {
        this.discount = BigDecimal.ZERO;
    }

    public Customer(String fullName, String phone, String email, String address) {
        this();
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }

    public Customer(String fullName, String phone, String email, String address, BigDecimal discount) {
        this(fullName, phone, email, address);
        this.discount = discount != null ? discount : BigDecimal.ZERO;
    }

    // Геттеры и сеттеры
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public BigDecimal getDiscount() { return discount; }
    public void setDiscount(BigDecimal discount) {
        this.discount = discount != null ? discount : BigDecimal.ZERO;
    }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public int getTotalOrders() { return totalOrders; }
    public void setTotalOrders(int totalOrders) { this.totalOrders = totalOrders; }

    public BigDecimal getTotalSpent() { return totalSpent; }
    public void setTotalSpent(BigDecimal totalSpent) { this.totalSpent = totalSpent; }

    @Override
    public String toString() {
        return fullName + " (" + phone + ")" +
                (discount.compareTo(BigDecimal.ZERO) > 0 ? " - Скидка: " + discount + "%" : "");
    }

    /**
     * Получить форматированную строку скидки
     */
    public String getDiscountFormatted() {
        return discount.compareTo(BigDecimal.ZERO) > 0 ? discount + "%" : "Нет";
    }

    /**
     * Проверить, является ли клиент VIP (больше 5 заказов или скидка > 10%)
     */
    public boolean isVip() {
        return totalOrders > 5 || discount.compareTo(new BigDecimal("10")) >= 0;
    }
}