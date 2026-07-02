package org.azurtian.hms.notify.websocket;

import org.azurtian.hms.framework.security.CurrentUser;
import org.azurtian.hms.framework.security.HmsUserDetails;
import org.azurtian.hms.framework.security.JwtService;
import org.azurtian.hms.hotel.service.RoomEventPublisher;
import org.azurtian.hms.hotel.service.RoomStatusEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RoomWebSocketHandler extends TextWebSocketHandler implements RoomEventPublisher {
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final ObjectMapper objectMapper;
    private final Set<ClientSession> sessions = ConcurrentHashMap.newKeySet();

    public RoomWebSocketHandler(JwtService jwtService, UserDetailsService userDetailsService, ObjectMapper objectMapper) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String token = token(session.getUri());
        Long userId = jwtService.parseUserId(token);
        HmsUserDetails details = (HmsUserDetails) userDetailsService.loadUserByUsername(String.valueOf(userId));
        sessions.add(new ClientSession(session, details.currentUser()));
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(new ServerMessage("connected", Instant.now(), null))));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        if ("ping".equalsIgnoreCase(message.getPayload())) {
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(new ServerMessage("pong", Instant.now(), null))));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.removeIf(client -> client.session().getId().equals(session.getId()));
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        sessions.removeIf(client -> client.session().getId().equals(session.getId()));
    }

    @Override
    public void publish(RoomStatusEvent event) {
        ServerMessage message = new ServerMessage("room-status", Instant.now(), event);
        sessions.removeIf(client -> !client.session().isOpen());
        sessions.stream()
                .filter(client -> client.user().canAccess(event.hotelId(), event.buildingId(), event.floorId()))
                .forEach(client -> send(client.session(), message));
    }

    private void send(WebSocketSession session, ServerMessage message) {
        try {
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(message)));
        } catch (IOException ignored) {
        }
    }

    private String token(URI uri) {
        if (uri == null) {
            throw new IllegalArgumentException("Missing token");
        }
        return UriComponentsBuilder.fromUri(uri).build().getQueryParams().getFirst("token");
    }

    private record ClientSession(WebSocketSession session, CurrentUser user) {
    }

    private record ServerMessage(String type, Instant time, Object data) {
    }
}
