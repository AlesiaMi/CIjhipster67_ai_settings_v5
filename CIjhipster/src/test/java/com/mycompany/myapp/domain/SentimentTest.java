package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.SentimentTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SentimentTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Sentiment.class);
        Sentiment sentiment1 = getSentimentSample1();
        Sentiment sentiment2 = new Sentiment();
        assertThat(sentiment1).isNotEqualTo(sentiment2);

        sentiment2.setId(sentiment1.getId());
        assertThat(sentiment1).isEqualTo(sentiment2);

        sentiment2 = getSentimentSample2();
        assertThat(sentiment1).isNotEqualTo(sentiment2);
    }
}
