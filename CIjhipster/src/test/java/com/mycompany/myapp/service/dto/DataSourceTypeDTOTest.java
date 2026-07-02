package com.mycompany.myapp.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class DataSourceTypeDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(DataSourceTypeDTO.class);
        DataSourceTypeDTO dataSourceTypeDTO1 = new DataSourceTypeDTO();
        dataSourceTypeDTO1.setId(1L);
        DataSourceTypeDTO dataSourceTypeDTO2 = new DataSourceTypeDTO();
        assertThat(dataSourceTypeDTO1).isNotEqualTo(dataSourceTypeDTO2);
        dataSourceTypeDTO2.setId(dataSourceTypeDTO1.getId());
        assertThat(dataSourceTypeDTO1).isEqualTo(dataSourceTypeDTO2);
        dataSourceTypeDTO2.setId(2L);
        assertThat(dataSourceTypeDTO1).isNotEqualTo(dataSourceTypeDTO2);
        dataSourceTypeDTO1.setId(null);
        assertThat(dataSourceTypeDTO1).isNotEqualTo(dataSourceTypeDTO2);
    }
}
