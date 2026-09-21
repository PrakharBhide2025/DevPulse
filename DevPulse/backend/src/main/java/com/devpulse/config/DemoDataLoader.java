package com.devpulse.config;

import com.devpulse.dto.BuildRequest;
import com.devpulse.model.BuildStatus;
import com.devpulse.repository.BuildRepository;
import com.devpulse.service.BuildService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Configuration
public class DemoDataLoader {

    @Bean
    CommandLineRunner loadDemoData(BuildRepository repository, BuildService service) {
        return args -> {
            if (repository.count() > 0) return;

            String[] pipelines = {
                    "payment-service", "user-service", "order-service",
                    "frontend-web", "notification-service", "analytics-service"
            };
            String[] engineers = {
                    "Prakhar Bhide", "Aarav Sharma", "Riya Patel",
                    "Neha Singh", "Rahul Verma", "Ananya Gupta"
            };

            Random random = new Random(42);
            LocalDateTime now = LocalDateTime.now();

            List<BuildRequest> requests = new ArrayList<>();

            for (int i = 0; i < 60; i++) {
                BuildStatus status;
                int roll = random.nextInt(100);
                if (roll < 72) status = BuildStatus.SUCCESS;
                else if (roll < 92) status = BuildStatus.FAILED;
                else status = BuildStatus.RUNNING;

                long duration = 35 + random.nextInt(220);
                LocalDateTime started = now.minusHours(60 - i);

                requests.add(new BuildRequest(
                        pipelines[i % pipelines.length],
                        engineers[i % engineers.length],
                        i % 4 == 0 ? "develop" : "main",
                        "commit-" + (1000 + i),
                        status,
                        duration,
                        started,
                        status == BuildStatus.RUNNING ? null : started.plusSeconds(duration)
                ));
            }

            requests.forEach(service::createBuild);
            System.out.println("DevPulse demo data loaded: " + requests.size() + " builds");
        };
    }
}
