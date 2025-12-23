package com.hdfclife.eventservice.controller;

import com.hdfclife.eventservice.model.EventRequest;
import com.hdfclife.eventservice.service.EventProducerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/events")
@RequiredArgsConstructor
public class EventController {

    private final EventProducerService service;

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void publishEvent(@Valid @RequestBody EventRequest request) {
        service.publish(request);
    }
}
