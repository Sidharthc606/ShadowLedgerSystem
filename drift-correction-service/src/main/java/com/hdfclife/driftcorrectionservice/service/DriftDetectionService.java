package com.hdfclife.driftcorrectionservice.service;

import com.hdfclife.driftcorrectionservice.model.CbsBalanceRequest;
import com.hdfclife.driftcorrectionservice.model.CorrectionEvent;
import com.hdfclife.driftcorrectionservice.model.DriftResult;
import com.hdfclife.driftcorrectionservice.repository.ShadowLedgerReadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DriftDetectionService {

    private final ShadowLedgerReadRepository repository;
    private final CorrectionPublisher publisher;

    public DriftResult detectAndCorrect(CbsBalanceRequest request) {

        BigDecimal shadow =
                Optional.ofNullable(repository.getShadowBalance(request.getAccountId()))
                        .orElse(BigDecimal.ZERO);

        BigDecimal reported = request.getReportedBalance();

        if (shadow.compareTo(reported) == 0) {
            return new DriftResult(
                    request.getAccountId(),
                    reported,
                    shadow,
                    "NO_DRIFT"
            );
        }

        BigDecimal diff = reported.subtract(shadow);

        // Simple deterministic rules
        if (diff.compareTo(BigDecimal.ZERO) > 0) {
            publishCorrection(request.getAccountId(), diff, "credit");
            return new DriftResult(
                    request.getAccountId(),
                    reported,
                    shadow,
                    "MISSING_CREDIT"
            );
        }

        if (diff.compareTo(BigDecimal.ZERO) < 0) {
            publishCorrection(request.getAccountId(), diff.abs(), "debit");
            return new DriftResult(
                    request.getAccountId(),
                    reported,
                    shadow,
                    "INCORRECT_DEBIT"
            );
        }

        return new DriftResult(
                request.getAccountId(),
                reported,
                shadow,
                "UNKNOWN"
        );
    }

    private void publishCorrection(String accountId, BigDecimal amount, String type) {
        CorrectionEvent event = CorrectionEvent.builder()
                .eventId("CORR-" + accountId + "-" + UUID.randomUUID())
                .accountId(accountId)
                .type(type)
                .amount(amount)
                .timestamp(System.currentTimeMillis())
                .build();

        publisher.publish(event);
    }
}
