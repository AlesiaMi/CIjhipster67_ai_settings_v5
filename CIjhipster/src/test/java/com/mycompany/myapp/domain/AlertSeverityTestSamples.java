package com.mycompany.myapp.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class AlertSeverityTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static AlertSeverity getAlertSeveritySample1() {
        return new AlertSeverity().id(1L).code("code1").name("name1");
    }

    public static AlertSeverity getAlertSeveritySample2() {
        return new AlertSeverity().id(2L).code("code2").name("name2");
    }

    public static AlertSeverity getAlertSeverityRandomSampleGenerator() {
        return new AlertSeverity().id(longCount.incrementAndGet()).code(UUID.randomUUID().toString()).name(UUID.randomUUID().toString());
    }
}
