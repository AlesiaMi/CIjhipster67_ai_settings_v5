package com.mycompany.myapp.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SentimentDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(SentimentDTO.class);
        SentimentDTO sentimentDTO1 = new SentimentDTO();
        sentimentDTO1.setId(1L);
        SentimentDTO sentimentDTO2 = new SentimentDTO();
        assertThat(sentimentDTO1).isNotEqualTo(sentimentDTO2);
        sentimentDTO2.setId(sentimentDTO1.getId());
        assertThat(sentimentDTO1).isEqualTo(sentimentDTO2);
        sentimentDTO2.setId(2L);
        assertThat(sentimentDTO1).isNotEqualTo(sentimentDTO2);
        sentimentDTO1.setId(null);
        assertThat(sentimentDTO1).isNotEqualTo(sentimentDTO2);
    }
}
