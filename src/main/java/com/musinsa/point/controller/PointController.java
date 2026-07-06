package com.musinsa.point.controller;

import com.musinsa.point.dto.AccrueCancelResponse;
import com.musinsa.point.dto.AccrueRequest;
import com.musinsa.point.dto.AccrueResponse;
import com.musinsa.point.dto.ApiResponse;
import com.musinsa.point.dto.BalanceResponse;
import com.musinsa.point.dto.UseCancelRequest;
import com.musinsa.point.dto.UseCancelResponse;
import com.musinsa.point.dto.UseRequest;
import com.musinsa.point.dto.UseResponse;
import com.musinsa.point.service.PointAccrueCancelService;
import com.musinsa.point.service.PointAccrueService;
import com.musinsa.point.service.PointQueryService;
import com.musinsa.point.service.PointUseCancelService;
import com.musinsa.point.service.PointUseService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/points")
public class PointController {

    private final PointAccrueService pointAccrueService;
    private final PointAccrueCancelService pointAccrueCancelService;
    private final PointUseService pointUseService;
    private final PointUseCancelService pointUseCancelService;
    private final PointQueryService pointQueryService;

    public PointController(
            PointAccrueService pointAccrueService,
            PointAccrueCancelService pointAccrueCancelService,
            PointUseService pointUseService,
            PointUseCancelService pointUseCancelService,
            PointQueryService pointQueryService
    ) {
        this.pointAccrueService = pointAccrueService;
        this.pointAccrueCancelService = pointAccrueCancelService;
        this.pointUseService = pointUseService;
        this.pointUseCancelService = pointUseCancelService;
        this.pointQueryService = pointQueryService;
    }

    @PostMapping("/accruals")
    public ApiResponse<AccrueResponse> accrue(@Valid @RequestBody AccrueRequest request) {
        return ApiResponse.success(pointAccrueService.accrue(request));
    }

    @PostMapping("/accruals/{pointKey}/cancel")
    public ApiResponse<AccrueCancelResponse> cancelAccrual(@PathVariable String pointKey) {
        return ApiResponse.success(pointAccrueCancelService.cancel(pointKey));
    }

    @PostMapping("/uses")
    public ApiResponse<UseResponse> use(@Valid @RequestBody UseRequest request) {
        return ApiResponse.success(pointUseService.use(request));
    }

    @PostMapping("/uses/{pointKey}/cancel")
    public ApiResponse<UseCancelResponse> cancelUse(
            @PathVariable String pointKey,
            @Valid @RequestBody UseCancelRequest request
    ) {
        return ApiResponse.success(pointUseCancelService.cancel(pointKey, request));
    }

    @GetMapping("/accounts/{userId}/balance")
    public ApiResponse<BalanceResponse> getBalance(@PathVariable String userId) {
        return ApiResponse.success(pointQueryService.getBalance(userId));
    }
}
