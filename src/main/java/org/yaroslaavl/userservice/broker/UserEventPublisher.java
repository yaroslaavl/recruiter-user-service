package org.yaroslaavl.userservice.broker;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import org.yaroslaavl.userservice.broker.dto.EventDto;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserEventPublisher {

    @Value("${kafka.topics.notification}")
    private String notificationTopic;

    private final KafkaTemplate<String, EventDto> kafkaTemplate;

    public void publishUserEvent(EventDto event) {
        log.info("Publishing user event for notification {}", event.eventID());

        CompletableFuture<SendResult<String, EventDto>> future = kafkaTemplate.send(notificationTopic, event.notification().targetUserId(), event)
                .whenComplete((result, exception) -> {
                    if (exception != null) {
                        log.error("Failed to publish event {}",
                                event.eventID(), exception);
                    } else {
                        log.info("Event {} published successfully",
                                event.eventID());
                    }
                });
        future.orTimeout(10, TimeUnit.SECONDS).join();
    }
}
