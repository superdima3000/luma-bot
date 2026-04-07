package org.example.commonjpa.service;

import org.example.commonjpa.entity.dto.CartCreateDto;

import java.util.List;

public interface CartService {

    CartCreateDto create(CartCreateDto dto);

    CartCreateDto getById(Long id);

    List<CartCreateDto> getByUserId(Long userId);

    CartCreateDto update(Long id, CartCreateDto dto);

    void delete(Long id);

    void deleteByUserId(Long userId);
}
