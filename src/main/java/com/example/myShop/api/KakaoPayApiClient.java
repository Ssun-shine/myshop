package com.example.myShop.api;

import com.example.myShop.dto.KakaoPayApproveResponseDto;
import com.example.myShop.dto.KakaoPayReadyResponseDto;
import com.example.myShop.entity.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class KakaoPayApiClient {

    public KakaoPayReadyResponseDto ready(Order order) {
        // ✅ Mock response
        KakaoPayReadyResponseDto response = new KakaoPayReadyResponseDto();
        response.setTid("MOCK-TID-" + order.getId());
        response.setNext_redirect_pc_url("http://localhost:80/kakaoPaySuccess?orderId=" + order.getId() + "&pg_token=MOCK_TOKEN");
        response.setCreated_at(LocalDateTime.now().toString());

        // ✅ Order 객체에 tid 저장
        order.setKakaoTid(response.getTid());

        return response;
    }

    public KakaoPayApproveResponseDto approve(Order order, String pgToken) {
        // ✅ Mock approve response
        KakaoPayApproveResponseDto response = new KakaoPayApproveResponseDto();
        response.setAid("MOCK-AID-" + order.getId());
        response.setTid(order.getKakaoTid());
        response.setPayment_method_type("MONEY");
        response.setApproved_at(LocalDateTime.now().toString());

        // ✅ 금액 정보 설정
        KakaoPayApproveResponseDto.Amount amount = new KakaoPayApproveResponseDto.Amount();
        amount.setTotal(order.getTotalPrice());
        amount.setTax_free(0); // 세금 면제 금액 (예: 0원)
        amount.setVat(0);       // 부가세 (예: 0원)

        response.setAmount(amount);

        return response;
    }

    @PostConstruct
    public void init() {
        System.out.println("KakaoPayApiClient Mock initialized");
    }
}
