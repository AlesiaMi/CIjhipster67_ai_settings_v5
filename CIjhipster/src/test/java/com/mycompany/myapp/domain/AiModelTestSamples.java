package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class AiModelTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static AiModel getAiModelSample1() {
        return new AiModel().id(1L).provider("provider1").modelName("modelName1");
    }

    public static AiModel getAiModelSample2() {
        return new AiModel().id(2L).provider("provider2").modelName("modelName2");
    }

    public static AiModel getAiModelRandomSampleGenerator() {
        return new AiModel().id(longCount.incrementAndGet()).provider(UUID.randomUUID().toString()).modelName(UUID.randomUUID().toString());
    }
}
