package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class AlertStatusTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static AlertStatus getAlertStatusSample1() {
        return new AlertStatus().id(1L).code("code1").name("name1");
    }

    public static AlertStatus getAlertStatusSample2() {
        return new AlertStatus().id(2L).code("code2").name("name2");
    }

    public static AlertStatus getAlertStatusRandomSampleGenerator() {
        return new AlertStatus().id(longCount.incrementAndGet()).code(UUID.randomUUID().toString()).name(UUID.randomUUID().toString());
    }
}
