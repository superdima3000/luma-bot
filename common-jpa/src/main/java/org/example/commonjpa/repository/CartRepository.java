package org.example.commonjpa.repository;

import org.example.commonjpa.entity.AppUser;
import org.example.commonjpa.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CartRepository extends JpaRepository<Cart, Long> {
    List<Cart> findByAppUser(AppUser appUser);
    void deleteAllByAppUser(AppUser appUser);
}
