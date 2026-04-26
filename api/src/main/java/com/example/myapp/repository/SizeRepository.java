package com.example.myapp.repository;

import com.example.myapp.model.Size;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SizeRepository extends JpaRepository<Size, Long> {
    List<Size> findByName(String name);
    @Query(value = "SELECT DISTINCT ON (name) * FROM shop.sizes ORDER BY name",
            nativeQuery = true)
    List<Size> findAllUnique();
    void deleteAllByItemId(Long itemId);
}
