package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class RunStatusTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static RunStatus getRunStatusSample1() {
        return new RunStatus().id(1L).code("code1").name("name1");
    }

    public static RunStatus getRunStatusSample2() {
        return new RunStatus().id(2L).code("code2").name("name2");
    }

    public static RunStatus getRunStatusRandomSampleGenerator() {
        return new RunStatus().id(longCount.incrementAndGet()).code(UUID.randomUUID().toString()).name(UUID.randomUUID().toString());
    }
}
