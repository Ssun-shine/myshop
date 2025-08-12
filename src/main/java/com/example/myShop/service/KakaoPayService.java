package com.example.myShop.service;

import com.example.myShop.api.KakaoPayApiClient;
import com.example.myShop.dto.KakaoPayApproveResponseDto;
import com.example.myShop.dto.KakaoPayReadyResponseDto;
import com.example.myShop.entity.Order;
import com.example.myShop.entity.Order.PaymentStatus;
import com.example.myShop.repository.OrderRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import javax.persistence.EntityNotFoundException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class KakaoPayService {

    private final OrderRepository orderRepository;
    private final KakaoPayApiClient kakaoPayApiClient;
    private final SlackNotifier slackNotifier;

    public KakaoPayReadyResponseDto readyPayment(Long orderId, String userEmail) throws AccessDeniedException {
        Order order = orderRepository.findWithItemsById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("주문이 존재하지 않음"));

        if (!order.getMember().getEmail().equals(userEmail)) {
            throw new AccessDeniedException("해당 주문에 대한 접근 권한이 없습니다.");
        }

        order.setPaymentStatus(PaymentStatus.READY);

        KakaoPayReadyResponseDto response = kakaoPayApiClient.ready(order);
        order.setKakaoTid(response.getTid());

        orderRepository.save(order);

        return response;
    }

    public KakaoPayApproveResponseDto approvePayment(Long orderId, String userEmail, String pgToken) throws AccessDeniedException {
        log.info("approvePayment called with orderId={}, userEmail={}, pgToken={}", orderId, userEmail, pgToken);

        Order order = orderRepository.findWithItemsById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("주문이 존재하지 않음"));

        if (!order.getMember().getEmail().equals(userEmail)) {
            throw new AccessDeniedException("해당 주문에 대한 접근 권한이 없습니다.");
        }

        try {
            KakaoPayApproveResponseDto response = kakaoPayApiClient.approve(order, pgToken);

            if (response != null && response.getTid() != null) {
                order.setPaymentStatus(PaymentStatus.APPROVED);
                order.setPaymentDate(LocalDateTime.now());
                order.setKakaoTid(response.getTid());
                orderRepository.save(order);

                sendPaymentApprovedMessage(order);  // 슬랙 전송
            } else {
                order.setPaymentStatus(PaymentStatus.FAILED);
                orderRepository.save(order);
                throw new RuntimeException("결제 승인 실패: 유효하지 않은 응답");
            }

            return response;

        } catch (Exception e) {
            order.setPaymentStatus(PaymentStatus.FAILED);
            orderRepository.save(order);

            slackNotifier.sendMessage(
                    String.format(":x: 결제 승인 실패\n주문ID: %d\n에러: %s", order.getId(), e.getMessage())
            );

            throw new RuntimeException("결제 승인 중 오류가 발생했습니다.");
        }
    }

    // ✅ 슬랙에 상세 결제 완료 메시지 전송
    private void sendPaymentApprovedMessage(Order order) {
        String productList = order.getOrderItems().stream()
                .map(oi -> oi.getItem().getItemName() + " x" + oi.getCount())
                .collect(Collectors.joining(", "));

        String message = String.format(
                ":white_check_mark: [Team1] 결제 승인 완료\n" +
                        "주문번호: %d\n" +
                        "결제금액: %,d원\n" +
                        "결제일시: %s\n" +
                        "결제수단: 카카오페이\n" +
                        "결제번호(TID): %s\n" +
                        "구매자: %s\n" +
                        "주문상품: %s",
                order.getId(),
                order.getTotalPrice(),
                order.getPaymentDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                order.getKakaoTid(),
                order.getMember().getEmail(),
                productList
        );

        slackNotifier.sendMessage(message);
    }

    public void sendOrderCanceledMessage(Order order) {
        String productList = order.getOrderItems().stream()
                .map(oi -> oi.getItem().getItemName() + " x" + oi.getCount())
                .collect(Collectors.joining(", "));

        String message = String.format(
                ":x: [Team1] 주문 취소 완료\n" +
                        "주문번호: %d\n" +
                        "취소금액: %,d원\n" +
                        "취소일시: %s\n" +
                        "결제수단: 카카오페이\n" +
                        "결제번호(TID): %s\n" +
                        "구매자: %s\n" +
                        "주문상품: %s",
                order.getId(),
                order.getTotalPrice(),
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                order.getKakaoTid(),
                order.getMember().getEmail(),
                productList
        );

        slackNotifier.sendMessage(message);
    }

}
