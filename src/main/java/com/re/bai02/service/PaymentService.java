package com.re.bai02.service;

import com.re.bai02.entity.Order;
import com.re.bai02.entity.User;
import com.re.bai02.entity.UserAccount;
import com.re.bai02.repository.OrderRepository;
import com.re.bai02.repository.UserAccountRepository;
import com.re.bai02.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentService {

    private final UserRepository userRepository;
    private final UserAccountRepository accountRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public UserAccount createAccount(Long userId, Double balance) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            log.warn("Không thể tạo tài khoản: Không tìm thấy User mang ID: {}", userId);
            throw new IllegalArgumentException("User not found");
        }
        UserAccount account = new UserAccount();
        account.setUser(user);
        account.setBalance(balance);
        return accountRepository.save(account);
    }

    @Transactional
    public Order createOrder(Long userId, Double totalAmount) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            log.warn("Không thể tạo đơn hàng: Không tìm thấy User mang ID: {}", userId);
            throw new IllegalArgumentException("User not found");
        }
        Order order = new Order();
        order.setUser(user);
        order.setTotalAmount(totalAmount);
        order.setStatus("PENDING");
        return orderRepository.save(order);
    }

    @Transactional
    public String processPayment(Long orderId, Long userId, Double amount) {
        if (amount == 9999.0) {
            log.error("Cảnh báo khẩn cấp: Hệ thống gặp sự cố kỹ thuật nghiêm trọng!");
            throw new RuntimeException("Đứt kết nối DB");
        }

        try {
            User user = userRepository.findById(userId).orElse(null);
            if (user == null) {
                log.warn("Thanh toán thất bại: Không tìm thấy người dùng mang ID: {}", userId);
                return "User not found";
            }

            Order order = orderRepository.findById(orderId).orElse(null);
            if (order == null) {
                log.warn("Thanh toán thất bại: Không tìm thấy đơn hàng mang ID: {}", orderId);
                return "Order not found";
            }

            if (!order.getUser().getId().equals(userId)) {
                log.warn("Thành phần bất thường: User mang ID: {} cố ý thanh toán cho Order ID: {} của người khác!", userId, orderId);
                return "Order ownership violation";
            }

            if ("PAID".equalsIgnoreCase(order.getStatus())) {
                log.warn("Thao tác trùng lặp: Đơn hàng ID: {} đã thanh toán trước đó.", orderId);
                return "Order already paid";
            }

            UserAccount account = accountRepository.findByUserId(userId).orElse(null);
            if (account == null) {
                log.warn("Thanh toán thất bại: Tài khoản thanh toán của User ID: {} chưa được khởi tạo.", userId);
                return "Account not found";
            }

            if (account.getBalance() < amount) {
                log.warn("Giao dịch bị từ chối: Tài khoản User ID: {} không đủ số dư. Hiện có: {}, Cần thanh toán: {}", userId, account.getBalance(), amount);
                return "Insufficient balance";
            }

            account.setBalance(account.getBalance() - amount);
            order.setStatus("PAID");

            accountRepository.save(account);
            orderRepository.save(order);

            log.info("Thanh toán thành công tuyệt đối! Đơn hàng: {} đã chuyển sang PAID. Khấu trừ: {} từ User: {}", orderId, amount, userId);
            return "Payment successful";

        } catch (Exception e) {
            log.error("Lỗi hệ thống không xác định xảy ra trong quá trình xử lý DB tại luồng thanh toán: ", e);
            throw e;
        }
    }
}