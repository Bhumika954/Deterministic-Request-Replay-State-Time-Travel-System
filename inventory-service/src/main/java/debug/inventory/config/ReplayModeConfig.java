package debug.inventory.config;

import debug.runtime.scheduler.LogicalScheduler;
import debug.runtime.scheduler.SchedulerMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ReplayModeConfig {

    private static final Logger log = LoggerFactory.getLogger(ReplayModeConfig.class);

    @Bean
    public ApplicationRunner replayModeInitializer(
            @Value("${replay.mode:false}") boolean replayMode,
            LogicalScheduler logicalScheduler) {
        return args -> {
            if (replayMode) {
                logicalScheduler.setMode(SchedulerMode.REPLAY);
                log.info("Inventory-service started in REPLAY mode: LogicalScheduler set to REPLAY");
            }
        };
    }
}

