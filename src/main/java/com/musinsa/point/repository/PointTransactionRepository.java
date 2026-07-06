package com.musinsa.point.repository;

import com.musinsa.point.entity.PointTransaction;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PointTransactionRepository extends JpaRepository<PointTransaction, Long> {

    Optional<PointTransaction> findByPointKey(String pointKey);

    @Query("""
            select t.account.id
            from PointTransaction t
            where t.pointKey = :pointKey
              and t.type = com.musinsa.point.entity.TransactionType.USE
            """)
    Optional<Long> findAccountIdByUsePointKey(@Param("pointKey") String pointKey);
}
