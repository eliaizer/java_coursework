package com.example.society.repository;

import com.example.society.model.Home;
import com.example.society.model.World;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HomeRepository extends JpaRepository<Home, Long> {
    List<Home> findByWorld(World world);
}
