package com.hdfclife.driftcorrectionservice.controller;

import com.hdfclife.driftcorrectionservice.model.CorrectionEvent;
import com.hdfclife.driftcorrectionservice.service.CorrectionPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/correct")
public class ManualCorrectionController {

    private final CorrectionPublisher publisher;

    @PostMapping("/{accountId}")
    public void correct(
            @PathVariable String accountId,
            @RequestParam BigDecimal amount,
            @RequestParam String type
    ) {
        CorrectionEvent event = CorrectionEvent.builder()
                .eventId("MANUAL-" + accountId + "-" + UUID.randomUUID())
                .accountId(accountId)
                .type(type)
                .amount(amount)
                .timestamp(System.currentTimeMillis())
                .build();

        publisher.publish(event);
    }
}
