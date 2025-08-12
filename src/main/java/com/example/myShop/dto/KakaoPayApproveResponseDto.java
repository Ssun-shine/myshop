package com.example.myShop.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class KakaoPayApproveResponseDto {
    private String aid;
    private String tid;
    private String cid;
    private String partner_order_id;
    private String partner_user_id;
    private String payment_method_type;
    private Amount amount;
    private String item_name;
    private int quantity;
    private String created_at;
    private String approved_at;

    @Getter @Setter
    public static class Amount {
        private int total;
        private int tax_free;
        private int vat;
    }
}
