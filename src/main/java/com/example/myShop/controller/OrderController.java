package com.example.myShop.controller;

import com.example.myShop.dto.*;
import com.example.myShop.entity.Order;
import com.example.myShop.service.KakaoPayService;
import com.example.myShop.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.security.Principal;
import java.util.List;
import java.util.Optional;
import com.example.myShop.service.SlackNotifier;

@Controller
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final KakaoPayService kakaoPayService;
    private final SlackNotifier slackNotifier;

    // ✅ 주문 생성
    @PostMapping("/order")
    public ResponseEntity<?> order(@RequestBody @Valid CreateOrderRequestDto requestDto,
                                   BindingResult bindingResult,
                                   Principal principal) {
        if (bindingResult.hasErrors()) {
            StringBuilder sb = new StringBuilder();
            for (FieldError error : bindingResult.getFieldErrors()) {
                sb.append(error.getDefaultMessage());
            }
            return new ResponseEntity<>(sb.toString(), HttpStatus.BAD_REQUEST);
        }

        String email = principal.getName();
        try {
            Long orderId = orderService.order(requestDto, email);
            return new ResponseEntity<>(orderId, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // ✅ 주문 내역 조회
    @GetMapping({"/orders", "/orders/{page}"})
    public String orderHistory(@PathVariable("page") Optional<Integer> page,
                               Principal principal, Model model) {
        Pageable pageable = PageRequest.of(page.orElse(0), 4);
        Page<OrderHistoryDto> orderHistoryDtoList = orderService.getOrderList(principal.getName(), pageable);

        model.addAttribute("orders", orderHistoryDtoList);
        model.addAttribute("page", pageable.getPageNumber());
        model.addAttribute("maxPage", 5);

        return "order/orderHistory";
    }

    // ✅ 주문 취소
    @PostMapping("/order/{orderId}/cancel")
    public @ResponseBody ResponseEntity<?> cancelOrder(@PathVariable Long orderId,
                                                       Principal principal) {
        String userEmail = principal.getName();

        if (!orderService.validateOrder(orderId, userEmail)) {
            return new ResponseEntity<>("주문 취소 권한이 없습니다", HttpStatus.FORBIDDEN);
        }

        // ✅ 주문 취소 + 주문 객체 반환
        Order canceledOrder = orderService.cancelAndReturnOrder(orderId);

        // ✅ Slack 알림 전송 (카카오페이 서비스의 포맷 재사용)
        kakaoPayService.sendOrderCanceledMessage(canceledOrder);

        return new ResponseEntity<>(orderId, HttpStatus.OK);
    }



    // ✅ 카카오페이 결제 준비
    @PostMapping("/kakaoPayReady")
    @ResponseBody
    public ResponseEntity<?> kakaoPayReady(@RequestParam("orderId") Long orderId, Principal principal) {
        String userEmail = principal.getName();
        try {
            KakaoPayReadyResponseDto responseDto = kakaoPayService.readyPayment(orderId, userEmail);
            return ResponseEntity.ok(responseDto);
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("권한이 없습니다.");
        }
    }


    // ✅ 카카오페이 결제 성공 콜백
    @GetMapping("/kakaoPaySuccess")
    public String kakaoPaySuccess(@RequestParam("pg_token") String pgToken,
                                  @RequestParam("orderId") Long orderId,
                                  Principal principal,
                                  Model model) {
        String userEmail = principal.getName();

        try {
            KakaoPayApproveResponseDto response = kakaoPayService.approvePayment(orderId, userEmail, pgToken);
            model.addAttribute("approveResponse", response);
            return "kakaopay/paymentSuccess";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "kakaopay/paymentFail.html";
        }
    }
}
