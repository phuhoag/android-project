# Backend Setup for Order Email Notifications

## Để gửi email tự động, bạn cần thêm code sau vào Spring Boot backend của bạn:

### 1. Thêm Dependencies vào `pom.xml` (nếu dùng Maven)

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-mail</artifactId>
</dependency>
```

Hoặc vào `build.gradle` (nếu dùng Gradle):

```gradle
implementation 'org.springframework.boot:spring-boot-starter-mail'
```

### 2. Cấu hình Email trong `application.properties`

```properties
# Email Configuration
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=11a8hoangkimquyphu@gmail.com
spring.mail.password=YOUR_APP_PASSWORD
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.starttls.required=true
```

**LƯU Ý:** Bạn cần tạo "App Password" từ Google Account:

1. Vào https://myaccount.google.com/security
2. Bật "2-Step Verification"
3. Vào "App passwords"
4. Tạo password mới cho ứng dụng
5. Copy password đó vào `spring.mail.password`

### 3. Tạo Model Class: `OrderEmailRequest.java`

```java
package com.example.yourbackend.model;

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

    // Constructors
    public OrderEmailRequest() {}

    // Getters and Setters
    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public double getShipping() { return shipping; }
    public void setShipping(double shipping) { this.shipping = shipping; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public static class OrderItem {
        private String productName;
        private String size;
        private int quantity;
        private double price;
        private double subtotal;

        public OrderItem() {}

        // Getters and Setters
        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }

        public String getSize() { return size; }
        public void setSize(String size) { this.size = size; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }

        public double getPrice() { return price; }
        public void setPrice(double price) { this.price = price; }

        public double getSubtotal() { return subtotal; }
        public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
    }
}
```

### 4. Tạo Email Service: `EmailService.java`

```java
package com.example.yourbackend.service;

import com.example.yourbackend.model.OrderEmailRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    private static final String ADMIN_EMAIL = "11a8hoangkimquyphu@gmail.com";

    public void sendOrderConfirmation(OrderEmailRequest order) {
        try {
            // Send to admin
            sendEmail(ADMIN_EMAIL, "New Order Received", generateEmailBody(order));

            // Send to customer
            sendEmail(order.getCustomerEmail(), "Order Confirmation", generateEmailBody(order));

        } catch (Exception e) {
            throw new RuntimeException("Failed to send email: " + e.getMessage());
        }
    }

    private void sendEmail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject + " - " + new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date()));
        message.setText(body);
        message.setFrom("11a8hoangkimquyphu@gmail.com");

        mailSender.send(message);
    }

    private String generateEmailBody(OrderEmailRequest order) {
        StringBuilder body = new StringBuilder();

        body.append("NEW ORDER CONFIRMATION\n");
        body.append("======================\n\n");

        body.append("Order Date: ").append(new SimpleDateFormat("MMM dd, yyyy HH:mm").format(new Date())).append("\n\n");

        body.append("CUSTOMER INFORMATION\n");
        body.append("--------------------\n");
        body.append("Name: ").append(order.getCustomerName()).append("\n");
        body.append("Email: ").append(order.getCustomerEmail()).append("\n");
        body.append("Phone: ").append(order.getPhone()).append("\n");
        body.append("Address: ").append(order.getShippingAddress()).append("\n\n");

        body.append("ORDER ITEMS\n");
        body.append("-----------\n");
        for (OrderEmailRequest.OrderItem item : order.getItems()) {
            body.append(item.getProductName()).append(" (Size: ").append(item.getSize()).append(")\n");
            body.append("  Quantity: ").append(item.getQuantity())
                .append(" x $").append(String.format("%.2f", item.getPrice()))
                .append(" = $").append(String.format("%.2f", item.getSubtotal())).append("\n\n");
        }

        body.append("ORDER SUMMARY\n");
        body.append("-------------\n");
        body.append("Subtotal: $").append(String.format("%.2f", order.getSubtotal())).append("\n");
        body.append("Shipping: $").append(String.format("%.2f", order.getShipping())).append("\n");
        body.append("Total: $").append(String.format("%.2f", order.getTotal())).append("\n\n");

        body.append("Payment Method: ").append(order.getPaymentMethod()).append("\n\n");

        body.append("Thank you for your order!\n");

        return body.toString();
    }
}
```

### 5. Tạo Controller: `OrderController.java`

```java
package com.example.yourbackend.controller;

import com.example.yourbackend.model.OrderEmailRequest;
import com.example.yourbackend.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private EmailService emailService;

    @PostMapping("/send-email")
    public ResponseEntity<Void> sendOrderEmail(@RequestBody OrderEmailRequest request) {
        try {
            emailService.sendOrderConfirmation(request);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
```

## Test API bằng Postman hoặc curl:

```bash
curl -X POST http://localhost:8080/api/orders/send-email \
  -H "Content-Type: application/json" \
  -d '{
    "customerEmail": "customer@example.com",
    "customerName": "John Doe",
    "phone": "0123456789",
    "shippingAddress": "123 Main St, City, 12345",
    "paymentMethod": "Cash on Delivery",
    "items": [
      {
        "productName": "Classic T-Shirt",
        "size": "M",
        "quantity": 2,
        "price": 225.0,
        "subtotal": 450.0
      }
    ],
    "subtotal": 450.0,
    "shipping": 10.0,
    "total": 460.0
  }'
```

## Cách chạy:

1. Copy các file trên vào Spring Boot project của bạn
2. Cấu hình email trong `application.properties`
3. Restart Spring Boot server
4. Test bằng ứng dụng Android

Email sẽ tự động gửi đến cả:

- **11a8hoangkimquyphu@gmail.com** (admin)
- **Email của khách hàng** (customer)

Không cần mở email client nữa!
