package com.ufcprevisoes.support;

import java.time.Instant;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@TestConfiguration
public class TestSourceConfig {

    @Bean
    @Primary
    public FakeFightDataSource fakeFightDataSource() {
        return new FakeFightDataSource();
    }

    @Bean
    @Primary
    public MutableClock mutableClock() {
        return new MutableClock(Instant.parse("2027-01-10T12:00:00Z"));
    }
}
