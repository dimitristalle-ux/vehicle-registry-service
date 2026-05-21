package com.example.vehicleregistry;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(
        properties = {
                "spring.ai.openai.api-key=disabled"
        }
)
class VehicleRegistryServiceApplicationTests {

    @Test
    void contextLoads() {
    }

}
