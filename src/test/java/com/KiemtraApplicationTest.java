package com;

import static org.mockito.Mockito.mockStatic;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

class KiemtraApplicationTest {

    @Test
    void main_delegatesToSpringApplicationRun() {
        String[] args = {"--server.port=0"};

        try (MockedStatic<SpringApplication> springApplication = mockStatic(SpringApplication.class)) {
            KiemtraApplication.main(args);

            springApplication.verify(() -> SpringApplication.run(KiemtraApplication.class, args));
        }
    }
}
