package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.AlertSeverityTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AlertSeverityTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(AlertSeverity.class);
        AlertSeverity alertSeverity1 = getAlertSeveritySample1();
        AlertSeverity alertSeverity2 = new AlertSeverity();
        assertThat(alertSeverity1).isNotEqualTo(alertSeverity2);

        alertSeverity2.setId(alertSeverity1.getId());
        assertThat(alertSeverity1).isEqualTo(alertSeverity2);

        alertSeverity2 = getAlertSeveritySample2();
        assertThat(alertSeverity1).isNotEqualTo(alertSeverity2);
    }
}
