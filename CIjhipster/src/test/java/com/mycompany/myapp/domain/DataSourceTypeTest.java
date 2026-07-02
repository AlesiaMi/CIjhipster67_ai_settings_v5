package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.DataSourceTypeTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class DataSourceTypeTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(DataSourceType.class);
        DataSourceType dataSourceType1 = getDataSourceTypeSample1();
        DataSourceType dataSourceType2 = new DataSourceType();
        assertThat(dataSourceType1).isNotEqualTo(dataSourceType2);

        dataSourceType2.setId(dataSourceType1.getId());
        assertThat(dataSourceType1).isEqualTo(dataSourceType2);

        dataSourceType2 = getDataSourceTypeSample2();
        assertThat(dataSourceType1).isNotEqualTo(dataSourceType2);
    }
}
