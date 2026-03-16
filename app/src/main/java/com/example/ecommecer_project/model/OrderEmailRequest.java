package com.example.ecommecer_project.model;

import java.util.List;

public class OrderEmailRequest {
    private String customerEmail;
    private String customerName;
    private String phone;
    private String shippingAddress;
    private String paymentMethod;
    private List<OrderItem> items;
    private double subtotal;
    private double shipping;
    private double total;

    public OrderEmailRequest() {
    }

    public OrderEmailRequest(String customerEmail, String customerName, String phone, 
                           String shippingAddress, String paymentMethod, 
                           List<OrderItem> items, double subtotal, double shipping, double total) {
        this.customerEmail = customerEmail;
        this.customerName = customerName;
        this.phone = phone;
        this.shippingAddress = shippingAddress;
        this.paymentMethod = paymentMethod;
        this.items = items;
        this.subtotal = subtotal;
        this.shipping = shipping;
        this.total = total;
    }

    // Getters and setters
    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getShipping() {
        return shipping;
    }

    public void setShipping(double shipping) {
        this.shipping = shipping;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public static class OrderItem {
        private String productName;
        private String size;
        private int quantity;
        private double price;
        private double subtotal;

        public OrderItem() {
        }

        public OrderItem(String productName, String size, int quantity, double price, double subtotal) {
            this.productName = productName;
            this.size = size;
            this.quantity = quantity;
            this.price = price;
            this.subtotal = subtotal;
        }

        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public String getSize() {
            return size;
        }

        public void setSize(String size) {
            this.size = size;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {
            this.price = price;
        }

        public double getSubtotal() {
            return subtotal;
        }

        public void setSubtotal(double subtotal) {
            this.subtotal = subtotal;
        }
    }
}
