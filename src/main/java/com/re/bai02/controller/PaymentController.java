package com.re.bai02.controller;

import com.re.bai02.entity.Order;
import com.re.bai02.entity.UserAccount;
import com.re.bai02.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/accounts")
    public ResponseEntity<?> createAccount(@RequestParam Long userId, @RequestParam Double balance) {
        try {
            UserAccount account = paymentService.createAccount(userId, balance);
            return ResponseEntity.status(HttpStatus.CREATED).body(account);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/orders")
    public ResponseEntity<?> createOrder(@RequestParam Long userId, @RequestParam Double totalAmount) {
        try {
            Order order = paymentService.createOrder(userId, totalAmount);
            return ResponseEntity.status(HttpStatus.CREATED).body(order);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/payment/pay")
    public ResponseEntity<String> pay(@RequestParam Long orderId, @RequestParam Long userId, @RequestParam Double amount) {
        try {
            String result = paymentService.processPayment(orderId, userId, amount);
            if ("Payment successful".equals(result)) {
                return ResponseEntity.ok(result);
            }
            return ResponseEntity.badRequest().body(result);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Lỗi hệ thống: " + e.getMessage());
        }
    }
}
