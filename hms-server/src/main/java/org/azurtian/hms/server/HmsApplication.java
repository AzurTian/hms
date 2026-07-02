package org.azurtian.hms.server;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "org.azurtian.hms")
@MapperScan(basePackages = {
        "org.azurtian.hms.system.repo",
        "org.azurtian.hms.hotel.repo",
        "org.azurtian.hms.file.repo"
})
public class HmsApplication {
    public static void main(String[] args) {
        SpringApplication.run(HmsApplication.class, args);
    }
}
