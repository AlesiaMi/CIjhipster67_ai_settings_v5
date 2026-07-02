package com.mycompany.myapp.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AlertStatusDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(AlertStatusDTO.class);
        AlertStatusDTO alertStatusDTO1 = new AlertStatusDTO();
        alertStatusDTO1.setId(1L);
        AlertStatusDTO alertStatusDTO2 = new AlertStatusDTO();
        assertThat(alertStatusDTO1).isNotEqualTo(alertStatusDTO2);
        alertStatusDTO2.setId(alertStatusDTO1.getId());
        assertThat(alertStatusDTO1).isEqualTo(alertStatusDTO2);
        alertStatusDTO2.setId(2L);
        assertThat(alertStatusDTO1).isNotEqualTo(alertStatusDTO2);
        alertStatusDTO1.setId(null);
        assertThat(alertStatusDTO1).isNotEqualTo(alertStatusDTO2);
    }
}
