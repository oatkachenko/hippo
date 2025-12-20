package io.hippo.web;

import jakarta.websocket.CloseReason;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

import java.nio.ByteBuffer;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/stat")
public class SegmentIOSocketEndpoint {

    private static final Set<Session> sessions =
            ConcurrentHashMap.newKeySet();

    @OnOpen
    public void onConnect(Session session) {
        sessions.add(session);
    }

    @OnClose
    public void onClose(Session session, CloseReason closeReason) {
        sessions.remove(session);
    }

    public static void broadcast(ByteBuffer buffer) {
        for (Session session : sessions) {
            try {
                session.getBasicRemote().sendBinary(buffer.slice());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}