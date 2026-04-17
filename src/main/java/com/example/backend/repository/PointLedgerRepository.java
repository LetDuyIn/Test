package com.example.backend.repository;

import com.example.backend.entity.PointLedger;
import com.example.backend.entity.PointSourceType;
import com.example.backend.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PointLedgerRepository extends JpaRepository<PointLedger, String> {
    //tìm tất cả lịch sử điểm của 1 user
    List<PointLedger> findByUserIdOrderByCreatedAtDesc(Long userId);
    //tính tổng điểm theo từng loại cho 1 user
    @Query("SELECT SUM(p.points) FROM PointLedger p WHERE p.user.id = :userId AND p.sourceType = :type")
    Double sumPointsByUserIdAndType(@Param("userId") Long userId, @Param("type") PointSourceType type);
}