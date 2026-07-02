package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class SentimentTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static Sentiment getSentimentSample1() {
        return new Sentiment().id(1L).code("code1").name("name1");
    }

    public static Sentiment getSentimentSample2() {
        return new Sentiment().id(2L).code("code2").name("name2");
    }

    public static Sentiment getSentimentRandomSampleGenerator() {
        return new Sentiment().id(longCount.incrementAndGet()).code(UUID.randomUUID().toString()).name(UUID.randomUUID().toString());
    }
}
