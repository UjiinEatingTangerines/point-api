package com.musinsa.point.service;

import com.musinsa.point.dto.BalanceResponse;
import com.musinsa.point.entity.PointAccount;
import com.musinsa.point.entity.PointLot;
import com.musinsa.point.repository.PointAccountRepository;
import com.musinsa.point.repository.PointLotRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PointQueryService {

    private final PointAccountRepository pointAccountRepository;
    private final PointLotRepository pointLotRepository;
    private final Clock clock;

    public PointQueryService(
            PointAccountRepository pointAccountRepository,
            PointLotRepository pointLotRepository,
            Clock clock
    ) {
        this.pointAccountRepository = pointAccountRepository;
        this.pointLotRepository = pointLotRepository;
        this.clock = clock;
    }

    public BalanceResponse getBalance(String userId) {
        return pointAccountRepository.findByUserId(userId)
                .map(account -> getBalance(userId, account))
                .orElseGet(() -> new BalanceResponse(userId, 0, List.of()));
    }

    private BalanceResponse getBalance(String userId, PointAccount account) {
        Instant now = clock.instant();
        List<PointLot> lots = pointLotRepository.findUsableLots(account.getId(), now);
        long totalBalance = lots.stream()
                .mapToLong(PointLot::getRemainingAmount)
                .sum();
        List<BalanceResponse.LotBalanceResponse> lotResponses = lots.stream()
                .map(this::toLotBalanceResponse)
                .toList();

        return new BalanceResponse(userId, totalBalance, lotResponses);
    }

    private BalanceResponse.LotBalanceResponse toLotBalanceResponse(PointLot lot) {
        return new BalanceResponse.LotBalanceResponse(
                lot.getPointKey(),
                lot.getType(),
                lot.getRemainingAmount(),
                lot.getExpiresAt()
        );
    }
}
