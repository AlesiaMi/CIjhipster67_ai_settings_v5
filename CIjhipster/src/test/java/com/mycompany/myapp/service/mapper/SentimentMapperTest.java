package com.mycompany.myapp.service.mapper;

import static com.mycompany.myapp.domain.SentimentAsserts.*;
import static com.mycompany.myapp.domain.SentimentTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SentimentMapperTest {

    private SentimentMapper sentimentMapper;

    @BeforeEach
    void setUp() {
        sentimentMapper = new SentimentMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getSentimentSample1();
        var actual = sentimentMapper.toEntity(sentimentMapper.toDto(expected));
        assertSentimentAllPropertiesEquals(expected, actual);
    }
}
