package com.javamapper.model;

import com.javamapper.model.dto.OrderCreateDto;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class OrderCreateDtoTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        if (factory != null) {
            factory.close();
        }
    }

    @Test
    void validDto_ShouldHaveNoViolations() {
        OrderCreateDto dto = new OrderCreateDto();
        dto.setCustomerId(1L);
        dto.setProductIds(List.of(1L, 2L));
        dto.setShippingAddress("Москва");

        Set<ConstraintViolation<OrderCreateDto>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty());
    }

    @Test
    void missingCustomerId_ShouldHaveViolation() {
        OrderCreateDto dto = new OrderCreateDto();
        dto.setProductIds(List.of(1L));
        dto.setShippingAddress("Москва");

        Set<ConstraintViolation<OrderCreateDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
    }

    @Test
    void emptyProducts_ShouldHaveViolation() {
        OrderCreateDto dto = new OrderCreateDto();
        dto.setCustomerId(1L);
        dto.setProductIds(List.of());
        dto.setShippingAddress("Москва");

        Set<ConstraintViolation<OrderCreateDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
    }

    @Test
    void missingShippingAddress_ShouldHaveViolation() {
        OrderCreateDto dto = new OrderCreateDto();
        dto.setCustomerId(1L);
        dto.setProductIds(List.of(1L));

        Set<ConstraintViolation<OrderCreateDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty());
    }
}