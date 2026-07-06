package com.musinsa.point.repository;

import com.musinsa.point.entity.PointUsageDetail;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PointUsageDetailRepository extends JpaRepository<PointUsageDetail, Long> {

    @Query("select d from PointUsageDetail d join fetch d.lot where d.useTxKey = :useTxKey order by d.seq asc")
    List<PointUsageDetail> findByUseTxKeyOrderBySeqAsc(@Param("useTxKey") String useTxKey);
}
