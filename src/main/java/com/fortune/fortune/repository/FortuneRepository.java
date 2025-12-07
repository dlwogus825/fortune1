package com.fortune.fortune.repository;

import com.fortune.fortune.entity.Fortune;
import com.fortune.fortune.entity.ZodiacSign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FortuneRepository extends JpaRepository<Fortune, Long> {

    // ⭐ 특정 별자리 + 특정 날짜 → 여러 개라도 모두 가져오도록 List로 변경 (에러 해결 포인트)
    List<Fortune> findByZodiacSignAndFortuneDate(ZodiacSign zodiacSign, LocalDate date);

    // 가장 최근 운세 1개 조회
    @Query("SELECT f FROM Fortune f WHERE f.zodiacSign = :zodiacSign ORDER BY f.fortuneDate DESC")
    Optional<Fortune> findLatestByZodiacSign(@Param("zodiacSign") ZodiacSign zodiacSign);
}
