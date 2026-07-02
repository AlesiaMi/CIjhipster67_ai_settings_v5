package com.mycompany.myapp.service.mapper;

import static com.mycompany.myapp.domain.AlertSeverityAsserts.*;
import static com.mycompany.myapp.domain.AlertSeverityTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AlertSeverityMapperTest {

    private AlertSeverityMapper alertSeverityMapper;

    @BeforeEach
    void setUp() {
        alertSeverityMapper = new AlertSeverityMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getAlertSeveritySample1();
        var actual = alertSeverityMapper.toEntity(alertSeverityMapper.toDto(expected));
        assertAlertSeverityAllPropertiesEquals(expected, actual);
    }
}
