package com.example.myShop.dto;


import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Getter
@Setter
public class CreateOrderRequestDto {
    @NotNull(message = "상품 ID는 필수 입니다.")
    private Long itemId;

    @Min(value = 1, message = "최소 수량은 1개 입니다.")
    private int count;

}
