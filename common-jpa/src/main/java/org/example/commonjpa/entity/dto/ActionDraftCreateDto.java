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
public class ActionDraftCreateDto {
    @JsonIgnore
    private Long id;
    private String name;
    private String text;
    private String image;
    @JsonIgnore
    private Long actionId;
    @JsonIgnore
    private Long sessionId;
}
