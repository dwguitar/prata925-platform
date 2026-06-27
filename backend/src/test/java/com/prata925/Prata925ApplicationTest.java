package com.prata925;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestInfrastructureConfig.class)
class Prata925ApplicationTest {

    @MockBean
    RabbitTemplate rabbitTemplate;

    @MockBean
    RabbitAdmin rabbitAdmin;

    @Test
    void contextLoads() {}
}
