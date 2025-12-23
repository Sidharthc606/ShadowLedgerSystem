package com.hdfclife.driftcorrectionservice.controller;

import com.hdfclife.driftcorrectionservice.model.CbsBalanceRequest;
import com.hdfclife.driftcorrectionservice.model.DriftResult;
import com.hdfclife.driftcorrectionservice.service.DriftDetectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/drift-check")
public class DriftCheckController {

    private final DriftDetectionService service;

    @PostMapping
    public List<DriftResult> check(@RequestBody List<CbsBalanceRequest> requests) {
        return requests.stream()
                .map(service::detectAndCorrect)
                .toList();
    }
}
