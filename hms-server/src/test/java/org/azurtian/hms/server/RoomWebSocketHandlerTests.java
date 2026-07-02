package org.azurtian.hms.server;

import org.azurtian.hms.common.enums.RoomStatus;
import org.azurtian.hms.framework.security.CurrentUser;
import org.azurtian.hms.framework.security.DataScopeGrant;
import org.azurtian.hms.framework.security.HmsUserDetails;
import org.azurtian.hms.framework.security.JwtService;
import org.azurtian.hms.hotel.service.RoomStatusEvent;
import org.azurtian.hms.notify.websocket.RoomWebSocketHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.net.URI;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RoomWebSocketHandlerTests {
    @Test
    void publishesOnlyToSessionsInsideDataScope() throws Exception {
        JwtService jwtService = mock(JwtService.class);
        UserDetailsService userDetailsService = mock(UserDetailsService.class);
        RoomWebSocketHandler handler = new RoomWebSocketHandler(jwtService, userDetailsService, new ObjectMapper().findAndRegisterModules());
        WebSocketSession inScope = session("1", "ws://localhost/ws/room?token=in");
        WebSocketSession outOfScope = session("2", "ws://localhost/ws/room?token=out");

        when(jwtService.parseUserId("in")).thenReturn(1L);
        when(jwtService.parseUserId("out")).thenReturn(2L);
        when(userDetailsService.loadUserByUsername("1")).thenReturn(details(1L, new DataScopeGrant(1L, 1L, 8L)));
        when(userDetailsService.loadUserByUsername("2")).thenReturn(details(2L, new DataScopeGrant(1L, 1L, 9L)));

        handler.afterConnectionEstablished(inScope);
        handler.afterConnectionEstablished(outOfScope);
        handler.publish(new RoomStatusEvent(10L, 1L, 1L, 8L, "0801", RoomStatus.VACANT_DIRTY, RoomStatus.CLEANING));

        verify(inScope, times(2)).sendMessage(any(TextMessage.class));
        verify(outOfScope, times(1)).sendMessage(any(TextMessage.class));
    }

    private WebSocketSession session(String id, String uri) throws Exception {
        WebSocketSession session = mock(WebSocketSession.class);
        when(session.getId()).thenReturn(id);
        when(session.getUri()).thenReturn(new URI(uri));
        when(session.isOpen()).thenReturn(true);
        return session;
    }

    private HmsUserDetails details(Long id, DataScopeGrant scope) {
        CurrentUser user = new CurrentUser(id, "u" + id, "User " + id, false, Set.of("hotel:room:list"), Set.of(scope));
        return new HmsUserDetails(user, "x", true);
    }
}
