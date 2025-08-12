package com.example.myShop.dto;

import com.example.myShop.constant.ItemSellStatus;
import com.example.myShop.entity.Item;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ItemFormDto {

    private Long id;

    @NotBlank(message = "상품명은 필수입니다.")
    private String itemName;

    @NotNull(message = "가격은 필수 입력값입니다.")
    private Integer price;

    @NotBlank(message = "상품 상세는 필수 입력 값입니다.")
    private String itemDetail;

    @NotNull(message = "재고는 필수 입력 값입니다.")
    private Integer stockNumber;

    // 기본값 SELL 설정
    private ItemSellStatus itemSellStatus = ItemSellStatus.SELL;

    private List<ItemImgDto> itemImgDtoList = new ArrayList<>();
    private List<Long> itemImgIds = new ArrayList<>();

    // ✅ 수동 매핑으로 Item 생성
    public Item createItem() {
        Item item = new Item();
        item.setId(this.id);
        item.setItemName(this.itemName);
        item.setPrice(this.price);
        item.setItemDetail(this.itemDetail);
        item.setStockNumber(this.stockNumber);
        item.setItemSellStatus(this.itemSellStatus);
        return item;
    }

    // ✅ 수동 매핑으로 Dto 생성
    public static ItemFormDto of(Item item) {
        ItemFormDto dto = new ItemFormDto();
        dto.setId(item.getId());
        dto.setItemName(item.getItemName());
        dto.setPrice(item.getPrice());
        dto.setItemDetail(item.getItemDetail());
        dto.setStockNumber(item.getStockNumber());
        dto.setItemSellStatus(item.getItemSellStatus());
        return dto;
    }
}
