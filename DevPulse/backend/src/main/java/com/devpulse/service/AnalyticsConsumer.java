package com.devpulse.service;

import com.devpulse.model.BuildEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class AnalyticsConsumer {

    @KafkaListener(topics = "devpulse-builds", groupId = "devpulse-analytics")
    public void consume(BuildEvent event) {
        long processingFinished = System.currentTimeMillis();
        long eventAge = event.getPublishedAtEpochMs() > 0
                ? processingFinished - event.getPublishedAtEpochMs()
                : -1;

        System.out.println(
                "[DevPulse Analytics] pipeline=" + event.getPipelineName()
                + ", engineer=" + event.getEngineerName()
                + ", status=" + event.getStatus()
                + ", processingDelayMs=" + eventAge
        );
    }
}
