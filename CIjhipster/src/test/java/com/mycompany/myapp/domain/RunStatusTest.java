package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.RunStatusTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class RunStatusTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(RunStatus.class);
        RunStatus runStatus1 = getRunStatusSample1();
        RunStatus runStatus2 = new RunStatus();
        assertThat(runStatus1).isNotEqualTo(runStatus2);

        runStatus2.setId(runStatus1.getId());
        assertThat(runStatus1).isEqualTo(runStatus2);

        runStatus2 = getRunStatusSample2();
        assertThat(runStatus1).isNotEqualTo(runStatus2);
    }
}
