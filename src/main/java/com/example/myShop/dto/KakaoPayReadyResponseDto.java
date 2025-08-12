package com.example.myShop.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class KakaoPayReadyResponseDto {
    private String tid;
    private String next_redirect_pc_url;
    private String created_at;
}