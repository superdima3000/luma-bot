package org.example.commonjpa.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.commonjpa.entity.AppUser;
import org.example.commonjpa.entity.Cart;
import org.example.commonjpa.entity.dto.CartCreateDto;
import org.example.commonjpa.mapper.CartMapper;
import org.example.commonjpa.repository.AppUserRepository;
import org.example.commonjpa.repository.CartRepository;
import org.example.commonjpa.service.CartService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartMapper cartMapper;
    private final AppUserRepository appUserRepository;

    @Override
    @Transactional
    public CartCreateDto create(CartCreateDto dto) {
        Cart cart = cartMapper.toEntity(dto);
        Cart saved = cartRepository.save(cart);
        return cartMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CartCreateDto getById(Long id) {
        Cart cart = cartRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cart not found by id: " + id));
        return cartMapper.toDto(cart);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CartCreateDto> getByUserId(Long userId) {
        return cartRepository.findByAppUser(appUserRepository.findByUserId(userId))
                .stream()
                .map(cartMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public CartCreateDto update(Long id, CartCreateDto dto) {
        Cart existing = cartRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cart not found by id: " + id));

        existing.setProductName(dto.getProductName());
        existing.setSize(dto.getSize());

        if (dto.getUserId() != null) {
            existing.setAppUser(AppUser.builder().id(dto.getUserId()).build());
        }

        Cart saved = cartRepository.save(existing);
        return cartMapper.toDto(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!cartRepository.existsById(id)) {
            throw new RuntimeException("Cart not found by id: " + id);
        }
        cartRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteByUserId(Long userId) {
        cartRepository.deleteAllByAppUser(appUserRepository.findByUserId(userId));
    }
}
