package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.AiModelTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AiModelTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(AiModel.class);
        AiModel aiModel1 = getAiModelSample1();
        AiModel aiModel2 = new AiModel();
        assertThat(aiModel1).isNotEqualTo(aiModel2);

        aiModel2.setId(aiModel1.getId());
        assertThat(aiModel1).isEqualTo(aiModel2);

        aiModel2 = getAiModelSample2();
        assertThat(aiModel1).isNotEqualTo(aiModel2);
    }
}
