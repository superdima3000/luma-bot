package org.example.commonjpa.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.commonjpa.entity.ProductStats;
import org.example.commonjpa.entity.enums.Role;
import org.example.commonjpa.repository.AppUserRepository;
import org.example.commonjpa.repository.ProductStatsRepository;
import org.example.commonjpa.service.ProductStatsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductStatsServiceImpl implements ProductStatsService {

    private final ProductStatsRepository productStatsRepository;
    private final AppUserRepository appUserRepository;

    @Override
    @Transactional
    public void incrementClick(Long itemId, Long userId) {
        if (userIsAdmin(userId)){
            return;
        }
        var productStats = productStatsRepository.findByProductId(itemId)
                .orElseGet(() -> addClearProductStat(itemId));
        productStats.setClicks(productStats.getClicks() + 1);
        productStatsRepository.save(productStats);
    }

    @Override
    @Transactional
    public void incrementCartAdds(Long itemId, Long userId) {
        if (userIsAdmin(userId)){
            return;
        }
        var productStats = productStatsRepository.findByProductId(itemId)
                .orElseGet(() -> addClearProductStat(itemId));
        productStats.setCartAdds(productStats.getCartAdds() + 1);
        productStatsRepository.save(productStats);
    }

    private boolean userIsAdmin(Long userId) {
        var user = appUserRepository.findByUserId(userId);
        if (user == null) {
            System.out.println(userId);
            return false;
        }
        return user.getRole().equals(Role.ADMIN);
    }

    private ProductStats addClearProductStat(Long itemId) {
        ProductStats productStats = ProductStats.builder()
                .productId(itemId)
                .clicks(0)
                .cartAdds(0)
                .build();
        return productStatsRepository.save(productStats);
    }
}
