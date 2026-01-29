package com.dominos.orders.controllers;

import com.dominos.orders.models.CashSessionDto;
import com.dominos.orders.models.CloseCashSessionRequest;
import com.dominos.orders.models.OpenCashSessionRequest;
import com.dominos.orders.services.CashSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cash-sessions")
@RequiredArgsConstructor
public class CashSessionController {

    private final CashSessionService cashSessionService;

    @PostMapping("/open")
    public ResponseEntity<CashSessionDto> openSession(@RequestBody OpenCashSessionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cashSessionService.openSession(request));
    }

    @PostMapping("/{id}/close")
    public ResponseEntity<CashSessionDto> closeSession(
            @PathVariable Long id,
            @RequestBody CloseCashSessionRequest request) {
        return ResponseEntity.ok(cashSessionService.closeSession(id, request));
    }

    @GetMapping("/open")
    public ResponseEntity<List<CashSessionDto>> getAllOpenSessions() {
        return ResponseEntity.ok(cashSessionService.getAllOpenSessions());
    }

    @GetMapping("/open/latest")
    public ResponseEntity<CashSessionDto> getLatestOpenSession() {
        return ResponseEntity.ok(cashSessionService.getLatestOpenSession());
    }

    @GetMapping("/user/{userId}/open")
    public ResponseEntity<CashSessionDto> getOpenSessionByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(cashSessionService.getOpenSessionByUser(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CashSessionDto> getSessionById(@PathVariable Long id) {
        return ResponseEntity.ok(cashSessionService.getSessionById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<CashSessionDto>> getSessionsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(cashSessionService.getSessionsByUser(userId));
    }
}
