package com.mycompany.myapp.service.mapper;

import static com.mycompany.myapp.domain.AlertStatusAsserts.*;
import static com.mycompany.myapp.domain.AlertStatusTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AlertStatusMapperTest {

    private AlertStatusMapper alertStatusMapper;

    @BeforeEach
    void setUp() {
        alertStatusMapper = new AlertStatusMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getAlertStatusSample1();
        var actual = alertStatusMapper.toEntity(alertStatusMapper.toDto(expected));
        assertAlertStatusAllPropertiesEquals(expected, actual);
    }
}
