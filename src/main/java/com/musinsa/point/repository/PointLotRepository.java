package com.musinsa.point.repository;

import com.musinsa.point.entity.PointLot;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PointLotRepository extends JpaRepository<PointLot, Long> {

    Optional<PointLot> findByPointKey(String pointKey);

    @Query("select l.account.id from PointLot l where l.pointKey = :pointKey")
    Optional<Long> findAccountIdByPointKey(@Param("pointKey") String pointKey);

    @Query("""
            select coalesce(sum(l.remainingAmount), 0)
            from PointLot l
            where l.account.id = :accountId
              and l.status = com.musinsa.point.entity.LotStatus.ACTIVE
              and l.remainingAmount > 0
              and l.expiresAt > :now
            """)
    long sumUsableAmount(@Param("accountId") Long accountId, @Param("now") Instant now);

    @Query("""
            select l
            from PointLot l
            where l.account.id = :accountId
              and l.status = com.musinsa.point.entity.LotStatus.ACTIVE
              and l.remainingAmount > 0
              and l.expiresAt > :now
            order by l.id asc
            """)
    List<PointLot> findUsableLots(@Param("accountId") Long accountId, @Param("now") Instant now);
}
