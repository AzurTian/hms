package org.azurtian.hms.hotel.service;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnMissingBean(RoomEventPublisher.class)
public class NoopRoomEventPublisher implements RoomEventPublisher {
    @Override
    public void publish(RoomStatusEvent event) {
    }
}
