package com.mycompany.myapp.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AlertSeverityDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(AlertSeverityDTO.class);
        AlertSeverityDTO alertSeverityDTO1 = new AlertSeverityDTO();
        alertSeverityDTO1.setId(1L);
        AlertSeverityDTO alertSeverityDTO2 = new AlertSeverityDTO();
        assertThat(alertSeverityDTO1).isNotEqualTo(alertSeverityDTO2);
        alertSeverityDTO2.setId(alertSeverityDTO1.getId());
        assertThat(alertSeverityDTO1).isEqualTo(alertSeverityDTO2);
        alertSeverityDTO2.setId(2L);
        assertThat(alertSeverityDTO1).isNotEqualTo(alertSeverityDTO2);
        alertSeverityDTO1.setId(null);
        assertThat(alertSeverityDTO1).isNotEqualTo(alertSeverityDTO2);
    }
}
