package com.example.myapp.repository;

import com.example.myapp.model.Action;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActionRepository extends JpaRepository<Action, Long> {
    boolean existsByName(String name);

    List<Action> findByNameContainingIgnoreCase(String name);
}
