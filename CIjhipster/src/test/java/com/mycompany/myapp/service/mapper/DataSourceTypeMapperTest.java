package com.mycompany.myapp.service.mapper;

import static com.mycompany.myapp.domain.DataSourceTypeAsserts.*;
import static com.mycompany.myapp.domain.DataSourceTypeTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DataSourceTypeMapperTest {

    private DataSourceTypeMapper dataSourceTypeMapper;

    @BeforeEach
    void setUp() {
        dataSourceTypeMapper = new DataSourceTypeMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getDataSourceTypeSample1();
        var actual = dataSourceTypeMapper.toEntity(dataSourceTypeMapper.toDto(expected));
        assertDataSourceTypeAllPropertiesEquals(expected, actual);
    }
}
