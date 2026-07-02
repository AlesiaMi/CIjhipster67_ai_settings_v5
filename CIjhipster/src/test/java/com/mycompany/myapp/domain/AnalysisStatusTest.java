package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.AnalysisStatusTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AnalysisStatusTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(AnalysisStatus.class);
        AnalysisStatus analysisStatus1 = getAnalysisStatusSample1();
        AnalysisStatus analysisStatus2 = new AnalysisStatus();
        assertThat(analysisStatus1).isNotEqualTo(analysisStatus2);

        analysisStatus2.setId(analysisStatus1.getId());
        assertThat(analysisStatus1).isEqualTo(analysisStatus2);

        analysisStatus2 = getAnalysisStatusSample2();
        assertThat(analysisStatus1).isNotEqualTo(analysisStatus2);
    }
}
