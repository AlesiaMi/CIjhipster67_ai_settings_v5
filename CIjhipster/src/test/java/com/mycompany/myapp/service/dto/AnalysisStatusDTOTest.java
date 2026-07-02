package com.mycompany.myapp.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AnalysisStatusDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(AnalysisStatusDTO.class);
        AnalysisStatusDTO analysisStatusDTO1 = new AnalysisStatusDTO();
        analysisStatusDTO1.setId(1L);
        AnalysisStatusDTO analysisStatusDTO2 = new AnalysisStatusDTO();
        assertThat(analysisStatusDTO1).isNotEqualTo(analysisStatusDTO2);
        analysisStatusDTO2.setId(analysisStatusDTO1.getId());
        assertThat(analysisStatusDTO1).isEqualTo(analysisStatusDTO2);
        analysisStatusDTO2.setId(2L);
        assertThat(analysisStatusDTO1).isNotEqualTo(analysisStatusDTO2);
        analysisStatusDTO1.setId(null);
        assertThat(analysisStatusDTO1).isNotEqualTo(analysisStatusDTO2);
    }
}
