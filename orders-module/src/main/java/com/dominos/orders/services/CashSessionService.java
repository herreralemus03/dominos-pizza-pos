package com.dominos.orders.services;

import com.dominos.orders.entities.CashSession;
import com.dominos.orders.models.CashSessionDto;
import com.dominos.orders.models.CloseCashSessionRequest;
import com.dominos.orders.models.OpenCashSessionRequest;
import com.dominos.orders.repositories.CashSessionRepository;
import com.dominos.orders.repositories.OrderPaymentRepository;
import com.dominos.orders.repositories.OrderRefundRepository;
import com.dominos.orders.repositories.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CashSessionService {

    private final CashSessionRepository cashSessionRepository;
    private final OrderRepository orderRepository;
    private final OrderPaymentRepository orderPaymentRepository;
    private final OrderRefundRepository orderRefundRepository;

    @Transactional
    public CashSessionDto openSession(OpenCashSessionRequest request) {
        // Verificar si ya hay sesión abierta para este usuario
        var existingSession = cashSessionRepository.findOpenSessionByUser(request.getUserId());
        if (existingSession.isPresent()) {
            // Si ya existe sesión abierta, retornarla en lugar de crear una nueva
            return mapToDto(existingSession.get());
        }

        CashSession session = CashSession.builder()
                .userId(request.getUserId())
                .userName(request.getUserName())
                .openedAt(LocalDateTime.now())
                .initialAmount(request.getInitialAmount())
                .status("OPEN")
                .notes(request.getNotes())
                .totalSales(BigDecimal.ZERO)
                .totalRefunds(BigDecimal.ZERO)
                .cashPayments(BigDecimal.ZERO)
                .cardPayments(BigDecimal.ZERO)
                .build();

        session = cashSessionRepository.save(session);
        return mapToDto(session);
    }

    @Transactional
    public CashSessionDto closeSession(Long sessionId, CloseCashSessionRequest request) {
        CashSession session = cashSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Cash session not found"));

        if (!"OPEN".equals(session.getStatus())) {
            throw new RuntimeException("Cash session is already closed");
        }

        // Calcular totales usando las queries optimizadas
        BigDecimal totalSales = orderPaymentRepository.getTotalPaymentsByCashSessionId(sessionId);
        BigDecimal totalRefunds = orderRefundRepository.getTotalRefundsByCashSessionId(sessionId);
        BigDecimal cashPayments = orderPaymentRepository.getCashPaymentsByCashSessionId(sessionId);
        BigDecimal cardPayments = orderPaymentRepository.getCardPaymentsByCashSessionId(sessionId);

        // Calcular monto esperado
        BigDecimal expectedAmount = session.getInitialAmount()
                .add(cashPayments)
                .subtract(totalRefunds);

        session.setClosedAt(LocalDateTime.now());
        session.setClosedBy(request.getClosedBy());
        session.setTotalSales(totalSales);
        session.setTotalRefunds(totalRefunds);
        session.setCashPayments(cashPayments);
        session.setCardPayments(cardPayments);
        session.setExpectedAmount(expectedAmount);
        session.setActualAmount(request.getActualAmount());
        session.setDifference(request.getActualAmount().subtract(expectedAmount));
        session.setStatus("CLOSED");
        session.setNotes(session.getNotes() + "\n" + (request.getNotes() != null ? request.getNotes() : ""));

        session = cashSessionRepository.save(session);
        return mapToDto(session);
    }

    @Transactional(readOnly = true)
    public CashSessionDto getOpenSessionByUser(Long userId) {
        CashSession session = cashSessionRepository.findOpenSessionByUser(userId)
                .orElseThrow(() -> new RuntimeException("No open cash session found for user"));
        return mapToDto(session);
    }

    @Transactional(readOnly = true)
    public CashSessionDto getLatestOpenSession() {
        CashSession session = cashSessionRepository.findLatestOpenSession()
                .orElseThrow(() -> new RuntimeException("No open cash session found"));
        return mapToDto(session);
    }

    @Transactional(readOnly = true)
    public List<CashSessionDto> getAllOpenSessions() {
        return cashSessionRepository.findOpenSessions().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CashSessionDto getSessionById(Long sessionId) {
        CashSession session = cashSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Cash session not found"));
        return mapToDto(session);
    }

    @Transactional(readOnly = true)
    public List<CashSessionDto> getSessionsByUser(Long userId) {
        return cashSessionRepository.findByUserId(userId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private CashSessionDto mapToDto(CashSession session) {
        // Para sesiones abiertas, calcular los totales en tiempo real
        BigDecimal totalSales;
        BigDecimal totalTaxes;
        BigDecimal totalRefunds;
        BigDecimal cashPayments;
        BigDecimal cardPayments;

        if ("OPEN".equals(session.getStatus())) {
            // Calcular totales desde las queries
            totalSales = orderPaymentRepository.getTotalPaymentsByCashSessionId(session.getId());
            totalTaxes = orderRepository.getTotalTaxesByCashSessionId(session.getId());
            totalRefunds = orderRefundRepository.getTotalRefundsByCashSessionId(session.getId());
            cashPayments = orderPaymentRepository.getCashPaymentsByCashSessionId(session.getId());
            cardPayments = orderPaymentRepository.getCardPaymentsByCashSessionId(session.getId());
        } else {
            // Para sesiones cerradas, usar los valores almacenados
            totalSales = session.getTotalSales();
            totalTaxes = session.getTotalTaxes();
            totalRefunds = session.getTotalRefunds();
            cashPayments = session.getCashPayments();
            cardPayments = session.getCardPayments();
        }

        return CashSessionDto.builder()
                .id(session.getId())
                .userId(session.getUserId())
                .userName(session.getUserName())
                .openedAt(session.getOpenedAt())
                .closedAt(session.getClosedAt())
                .initialAmount(session.getInitialAmount())
                .expectedAmount(session.getExpectedAmount())
                .actualAmount(session.getActualAmount())
                .difference(session.getDifference())
                .totalSales(totalSales != null ? totalSales : BigDecimal.ZERO)
                .totalTaxes(totalTaxes != null ? totalTaxes : BigDecimal.ZERO)
                .totalRefunds(totalRefunds != null ? totalRefunds : BigDecimal.ZERO)
                .cashPayments(cashPayments != null ? cashPayments : BigDecimal.ZERO)
                .cardPayments(cardPayments != null ? cardPayments : BigDecimal.ZERO)
                .status(session.getStatus())
                .notes(session.getNotes())
                .closedBy(session.getClosedBy())
                .build();
    }
}
