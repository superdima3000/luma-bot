package org.example.commonjpa.service;

public interface ProductStatsService {
    void incrementClick(Long itemId, Long userId);

    void incrementCartAdds(Long productId, Long userId);
}
