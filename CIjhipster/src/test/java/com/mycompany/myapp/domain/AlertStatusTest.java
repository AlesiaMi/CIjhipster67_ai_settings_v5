package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.AlertStatusTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AlertStatusTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(AlertStatus.class);
        AlertStatus alertStatus1 = getAlertStatusSample1();
        AlertStatus alertStatus2 = new AlertStatus();
        assertThat(alertStatus1).isNotEqualTo(alertStatus2);

        alertStatus2.setId(alertStatus1.getId());
        assertThat(alertStatus1).isEqualTo(alertStatus2);

        alertStatus2 = getAlertStatusSample2();
        assertThat(alertStatus1).isNotEqualTo(alertStatus2);
    }
}
