package debug.replay;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"debug.replay", "debug.runtime"})
@EnableScheduling
public class ReplayControlPlaneApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReplayControlPlaneApplication.class, args);
    }
}


