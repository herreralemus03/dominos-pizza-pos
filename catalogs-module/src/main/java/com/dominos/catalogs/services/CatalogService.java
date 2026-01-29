package com.dominos.catalogs.services;

import com.dominos.catalogs.entities.PaymentMethod;
import com.dominos.catalogs.entities.Weekday;
import com.dominos.catalogs.entities.WeightUnit;
import com.dominos.catalogs.models.PaymentMethodDto;
import com.dominos.catalogs.models.WeekdayDto;
import com.dominos.catalogs.models.WeightUnitDto;
import com.dominos.catalogs.repositories.PaymentMethodRepository;
import com.dominos.catalogs.repositories.WeekdayRepository;
import com.dominos.catalogs.repositories.WeightUnitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CatalogService {

    private final PaymentMethodRepository paymentMethodRepository;
    private final WeekdayRepository weekdayRepository;
    private final WeightUnitRepository weightUnitRepository;

    public CatalogService(
            PaymentMethodRepository paymentMethodRepository,
            WeekdayRepository weekdayRepository,
            WeightUnitRepository weightUnitRepository
    ) {
        this.paymentMethodRepository = paymentMethodRepository;
        this.weekdayRepository = weekdayRepository;
        this.weightUnitRepository = weightUnitRepository;
    }

    // ==================== Payment Methods ====================

    @Transactional(readOnly = true)
    public List<PaymentMethodDto> getAllPaymentMethods() {
        return paymentMethodRepository.findAll()
                .stream()
                .map(PaymentMethodDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentMethodDto> getActivePaymentMethods() {
        return paymentMethodRepository.findByActiveTrue()
                .stream()
                .map(PaymentMethodDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public PaymentMethodDto getPaymentMethodById(Long id) {
        return paymentMethodRepository.findById(id)
                .map(PaymentMethodDto::fromEntity)
                .orElseThrow(() -> new RuntimeException("Payment method not found: " + id));
    }

    // ==================== Weekdays ====================

    @Transactional(readOnly = true)
    public List<WeekdayDto> getAllWeekdays() {
        return weekdayRepository.findAll()
                .stream()
                .map(WeekdayDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<WeekdayDto> getActiveWeekdays() {
        return weekdayRepository.findByActiveTrue()
                .stream()
                .map(WeekdayDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public WeekdayDto getWeekdayById(Long id) {
        return weekdayRepository.findById(id)
                .map(WeekdayDto::fromEntity)
                .orElseThrow(() -> new RuntimeException("Weekday not found: " + id));
    }

    // ==================== Weight Units ====================

    @Transactional(readOnly = true)
    public List<WeightUnitDto> getAllWeightUnits() {
        return weightUnitRepository.findAll()
                .stream()
                .map(WeightUnitDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<WeightUnitDto> getActiveWeightUnits() {
        return weightUnitRepository.findByActiveTrue()
                .stream()
                .map(WeightUnitDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public WeightUnitDto getWeightUnitById(Long id) {
        return weightUnitRepository.findById(id)
                .map(WeightUnitDto::fromEntity)
                .orElseThrow(() -> new RuntimeException("Weight unit not found: " + id));
    }

    @Transactional
    public WeightUnitDto createWeightUnit(WeightUnitDto dto, String createdBy) {
        WeightUnit entity = dto.toEntity();
        entity.setId(null);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(createdBy);
        WeightUnit saved = weightUnitRepository.save(entity);
        return WeightUnitDto.fromEntity(saved);
    }

    @Transactional
    public WeightUnitDto updateWeightUnit(Long id, WeightUnitDto dto, String updatedBy) {
        WeightUnit entity = weightUnitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Weight unit not found: " + id));
        entity.setName(dto.getName());
        entity.setSymbol(dto.getSymbol());
        entity.setActive(dto.getActive());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(updatedBy);
        WeightUnit saved = weightUnitRepository.save(entity);
        return WeightUnitDto.fromEntity(saved);
    }

    @Transactional
    public void deleteWeightUnit(Long id) {
        weightUnitRepository.deleteById(id);
    }
}
