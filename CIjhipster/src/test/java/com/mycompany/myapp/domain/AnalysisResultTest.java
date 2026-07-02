package com.mycompany.myapp.domain;

import static com.mycompany.myapp.domain.AnalysisResultTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.myapp.domain.enumeration.AnalysisStatus;
import com.mycompany.myapp.domain.enumeration.Sentiment;
import com.mycompany.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AnalysisResultTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(AnalysisResult.class);
        AnalysisResult analysisResult1 = getAnalysisResultSample1();
        AnalysisResult analysisResult2 = new AnalysisResult();
        assertThat(analysisResult1).isNotEqualTo(analysisResult2);

        analysisResult2.setId(analysisResult1.getId());
        assertThat(analysisResult1).isEqualTo(analysisResult2);

        analysisResult2 = getAnalysisResultSample2();
        assertThat(analysisResult1).isNotEqualTo(analysisResult2);
    }

    @Test
    void sentimentTest() {
        AnalysisResult analysisResult = getAnalysisResultRandomSampleGenerator();
        Sentiment sentimentBack = Sentiment.POSITIVE;

        analysisResult.setSentiment(sentimentBack);
        assertThat(analysisResult.getSentiment()).isEqualTo(sentimentBack);

        analysisResult.sentiment(null);
        assertThat(analysisResult.getSentiment()).isNull();
    }

    @Test
    void statusTest() {
        AnalysisResult analysisResult = getAnalysisResultRandomSampleGenerator();
        AnalysisStatus analysisStatusBack = AnalysisStatus.SUCCESS;

        analysisResult.setStatus(analysisStatusBack);
        assertThat(analysisResult.getStatus()).isEqualTo(analysisStatusBack);

        analysisResult.status(null);
        assertThat(analysisResult.getStatus()).isNull();
    }

}