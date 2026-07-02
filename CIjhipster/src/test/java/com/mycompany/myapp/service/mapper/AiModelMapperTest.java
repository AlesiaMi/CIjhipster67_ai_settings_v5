package com.mycompany.myapp.service.mapper;

import static com.mycompany.myapp.domain.AiModelAsserts.*;
import static com.mycompany.myapp.domain.AiModelTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AiModelMapperTest {

    private AiModelMapper aiModelMapper;

    @BeforeEach
    void setUp() {
        aiModelMapper = new AiModelMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getAiModelSample1();
        var actual = aiModelMapper.toEntity(aiModelMapper.toDto(expected));
        assertAiModelAllPropertiesEquals(expected, actual);
    }
}
