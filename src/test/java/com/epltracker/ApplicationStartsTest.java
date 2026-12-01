package com.epltracker;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
class ApplicationStartsTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void should_start_application_context_with_test_profile() {
        assertThat(applicationContext).isNotNull();
        assertThat(applicationContext.getEnvironment().acceptsProfiles("test")).isTrue();
    }
}
