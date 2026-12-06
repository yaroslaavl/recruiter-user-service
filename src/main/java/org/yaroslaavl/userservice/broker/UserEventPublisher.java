package org.yaroslaavl.userservice.broker;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.yaroslaavl.userservice.broker.dto.EventDto;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.user.exchange}")
    public String exchange;

    @Value("${rabbitmq.user.queues.start.routing-key}")
    public String routingKey;

    public void publishUserEvent(EventDto event) {
        log.info("Publishing user event for notification {}", event.eventID());
        CorrelationData correlation = new CorrelationData();
        rabbitTemplate.convertAndSend(exchange, routingKey, event, correlation);

        try {
            var confirm = correlation.getFuture()
                    .get(10, TimeUnit.SECONDS);

            if (correlation.getReturned() != null) {
                throw new IllegalStateException(
                        "Message returned: "
                                + correlation.getReturned().getReplyText()
                );
            }

            if (!confirm.isAck()) {
                throw new IllegalStateException(
                        "Publication rejected: " + confirm.getReason()
                );
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Publication interrupted", e);
        } catch (ExecutionException | TimeoutException e) {
            throw new IllegalStateException(
                    "Publication confirmation failed", e
            );
        }
    }
}
