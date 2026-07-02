package com.mycompany.myapp.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class RunStatusDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(RunStatusDTO.class);
        RunStatusDTO runStatusDTO1 = new RunStatusDTO();
        runStatusDTO1.setId(1L);
        RunStatusDTO runStatusDTO2 = new RunStatusDTO();
        assertThat(runStatusDTO1).isNotEqualTo(runStatusDTO2);
        runStatusDTO2.setId(runStatusDTO1.getId());
        assertThat(runStatusDTO1).isEqualTo(runStatusDTO2);
        runStatusDTO2.setId(2L);
        assertThat(runStatusDTO1).isNotEqualTo(runStatusDTO2);
        runStatusDTO1.setId(null);
        assertThat(runStatusDTO1).isNotEqualTo(runStatusDTO2);
    }
}
