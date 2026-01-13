package com.emobile.springtodo;

import com.emobile.springtodo.controller.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class SpringToDoApplicationTests extends AbstractIntegrationTest {

    @Test
    void contextLoads() {
    }

}
