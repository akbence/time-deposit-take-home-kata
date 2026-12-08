package org.ikigaidigital.timedeposit.config;

import org.ikigaidigital.timedeposit.domain.model.TimeDepositCalculator;
import org.ikigaidigital.timedeposit.domain.policy.BasicInterestPolicy;
import org.ikigaidigital.timedeposit.domain.policy.InterestCalculationStrategy;
import org.ikigaidigital.timedeposit.domain.policy.NoOpInterestPolicy;
import org.ikigaidigital.timedeposit.domain.policy.PremiumInterestPolicy;
import org.ikigaidigital.timedeposit.domain.policy.StudentInterestPolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.util.List;

@Configuration
public class BeanConfiguration {
    @Bean
    Clock applicationClock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    BasicInterestPolicy basicInterestPolicy() {
        return new BasicInterestPolicy();
    }

    @Bean
    StudentInterestPolicy studentInterestPolicy() {
        return new StudentInterestPolicy();
    }

    @Bean
    PremiumInterestPolicy premiumInterestPolicy() {
        return new PremiumInterestPolicy();
    }

    @Bean
    NoOpInterestPolicy noOpInterestPolicy() {
        return new NoOpInterestPolicy();
    }

    @Bean
    TimeDepositCalculator timeDepositCalculator(List<InterestCalculationStrategy> policies,
                                                NoOpInterestPolicy fallback) {
        return new TimeDepositCalculator(policies.stream()
                .filter(policy -> policy != fallback).toList(), fallback);
    }
}
