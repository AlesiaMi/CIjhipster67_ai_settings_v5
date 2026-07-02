package com.mycompany.myapp.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AiModelDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(AiModelDTO.class);
        AiModelDTO aiModelDTO1 = new AiModelDTO();
        aiModelDTO1.setId(1L);
        AiModelDTO aiModelDTO2 = new AiModelDTO();
        assertThat(aiModelDTO1).isNotEqualTo(aiModelDTO2);
        aiModelDTO2.setId(aiModelDTO1.getId());
        assertThat(aiModelDTO1).isEqualTo(aiModelDTO2);
        aiModelDTO2.setId(2L);
        assertThat(aiModelDTO1).isNotEqualTo(aiModelDTO2);
        aiModelDTO1.setId(null);
        assertThat(aiModelDTO1).isNotEqualTo(aiModelDTO2);
    }
}
