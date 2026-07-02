package com.mycompany.myapp.service.mapper;

import static com.mycompany.myapp.domain.AnalysisStatusAsserts.*;
import static com.mycompany.myapp.domain.AnalysisStatusTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AnalysisStatusMapperTest {

    private AnalysisStatusMapper analysisStatusMapper;

    @BeforeEach
    void setUp() {
        analysisStatusMapper = new AnalysisStatusMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getAnalysisStatusSample1();
        var actual = analysisStatusMapper.toEntity(analysisStatusMapper.toDto(expected));
        assertAnalysisStatusAllPropertiesEquals(expected, actual);
    }
}
