package com.musinsa.point.policy;

import com.musinsa.point.entity.LotType;
import com.musinsa.point.entity.PointLot;
import java.util.Comparator;
import java.util.List;

public class UsagePriorityPolicy {

    public List<PointLot> sortByPriority(List<PointLot> lots) {
        return lots.stream()
                .sorted(Comparator.comparing((PointLot lot) -> lot.getType() != LotType.MANUAL)
                        .thenComparing(PointLot::getExpiresAt)
                        .thenComparing(PointLot::getAccruedAt)
                        .thenComparing(PointLot::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }
}
