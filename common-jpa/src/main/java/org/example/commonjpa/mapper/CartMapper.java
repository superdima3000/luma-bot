package org.example.commonjpa.mapper;

import org.example.commonjpa.entity.AppUser;
import org.example.commonjpa.entity.Cart;
import org.example.commonjpa.entity.dto.CartCreateDto;
import org.example.commonjpa.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class CartMapper {

    @Autowired
    private AppUserRepository appUserRepository;

    public Cart toEntity(CartCreateDto dto) {
        if (dto == null) return null;

        AppUser appUser = appUserRepository.findByUserId(dto.getUserId());

        return Cart.builder()
                .id(dto.getId())
                .appUser(appUser)
                .productName(dto.getProductName())
                .size(dto.getSize())
                .build();
    }

    public CartCreateDto toDto(Cart entity) {
        if (entity == null) return null;

        return CartCreateDto.builder()
                .id(entity.getId())
                .userId(entity.getAppUser() != null ? entity.getAppUser().getId() : null)
                .productName(entity.getProductName())
                .size(entity.getSize())
                .build();
    }
}
