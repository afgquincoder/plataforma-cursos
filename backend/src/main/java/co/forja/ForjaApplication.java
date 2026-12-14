package co.forja;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ForjaApplication {

    public static void main(String[] args) {
        SpringApplication.run(ForjaApplication.class, args);
    }
}
