package com.rudy.ryanto.repository;

import com.rudy.ryanto.domain.FoodDao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FoodRepository extends JpaRepository<FoodDao, Long> {
}
