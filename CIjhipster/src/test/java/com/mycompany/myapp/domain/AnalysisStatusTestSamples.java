package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class AnalysisStatusTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static AnalysisStatus getAnalysisStatusSample1() {
        return new AnalysisStatus().id(1L).code("code1").name("name1");
    }

    public static AnalysisStatus getAnalysisStatusSample2() {
        return new AnalysisStatus().id(2L).code("code2").name("name2");
    }

    public static AnalysisStatus getAnalysisStatusRandomSampleGenerator() {
        return new AnalysisStatus().id(longCount.incrementAndGet()).code(UUID.randomUUID().toString()).name(UUID.randomUUID().toString());
    }
}
