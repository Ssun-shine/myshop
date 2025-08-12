package com.example.myShop.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "kakao")
@Getter
@Setter
public class KakaoPayProperties {
    private String cid;
    private String adminKey;
    private String host;
    private String readyUrl;
    private String approveUrl;
}