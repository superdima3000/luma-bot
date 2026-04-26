package org.example.imageeditor.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ImageDto {
    private String fileName;
    private String itemName;
    private Double itemPrice;
    private Long itemId;
}
