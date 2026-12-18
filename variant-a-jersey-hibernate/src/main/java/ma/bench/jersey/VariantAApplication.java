package ma.bench.jersey;

import ma.bench.jersey.ws.BenchmarkResource;
import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class VariantAApplication {
    public static void main(String[] args) {
        SpringApplication.run(VariantAApplication.class, args);
    }

    @Bean
    public ResourceConfig jerseyConfig() {
        return new ResourceConfig().register(BenchmarkResource.class);
    }
}
