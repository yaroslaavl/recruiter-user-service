package org.yaroslaavl.userservice.service.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.yaroslaavl.userservice.broker.UserEventPublisher;
import org.yaroslaavl.userservice.broker.dto.EventDto;
import org.yaroslaavl.userservice.broker.dto.NotificationDto;
import org.yaroslaavl.userservice.database.repository.OutboxRepository;

@Service
@RequiredArgsConstructor
public class OutboxProcessor {

    private final UserEventPublisher publisher;
    private final OutboxRepository repository;
    private final ObjectMapper objectMapper;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void process(DomainEventPublisher.OutboxEvent event) {
        try {
            var notification = objectMapper.readValue(
                    event.payload(),
                    NotificationDto.class
            );

            publisher.publishUserEvent(
                    new EventDto(event.eventID(), notification)
            );

            repository.deleteById(event.eventID());
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
