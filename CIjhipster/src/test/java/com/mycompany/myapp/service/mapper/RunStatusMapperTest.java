package com.mycompany.myapp.service.mapper;

import static com.mycompany.myapp.domain.RunStatusAsserts.*;
import static com.mycompany.myapp.domain.RunStatusTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RunStatusMapperTest {

    private RunStatusMapper runStatusMapper;

    @BeforeEach
    void setUp() {
        runStatusMapper = new RunStatusMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getRunStatusSample1();
        var actual = runStatusMapper.toEntity(runStatusMapper.toDto(expected));
        assertRunStatusAllPropertiesEquals(expected, actual);
    }
}
