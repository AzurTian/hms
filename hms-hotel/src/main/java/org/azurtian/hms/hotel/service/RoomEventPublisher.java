package org.azurtian.hms.hotel.service;

public interface RoomEventPublisher {
    void publish(RoomStatusEvent event);
}
