package com.operekuta.nbd;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:nbd-test;DB_CLOSE_DELAY=-1",
        "nbd.demo-data.enabled=false"
})
class NbdApplicationTests {

    @Test
    void contextLoads() {
    }

}
