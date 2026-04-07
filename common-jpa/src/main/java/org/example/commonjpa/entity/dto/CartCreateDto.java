package org.example.commonjpa.entity.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CartCreateDto {
    @JsonIgnore
    private Long id;
    private Long userId;
    private String productName;
    private String size;
}
