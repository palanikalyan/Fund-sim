package org.example.websocket;

import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;

import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@ServerEndpoint("/funds")
public class FundWebSocketServer {
    
    private static final Set<Session> sessions = Collections.synchronizedSet(new HashSet<>());
    
    @OnOpen
    public void onOpen(Session session) {
        sessions.add(session);
        System.out.println("New WebSocket connection: " + session.getId());
        System.out.println("Total connected clients: " + sessions.size());
    }
    
    @OnClose
    public void onClose(Session session) {
        sessions.remove(session);
        System.out.println("WebSocket connection closed: " + session.getId());
        System.out.println("Total connected clients: " + sessions.size());
    }
    
    @OnError
    public void onError(Session session, Throwable throwable) {
        System.err.println("WebSocket error for session " + session.getId() + ": " + throwable.getMessage());
        sessions.remove(session);
    }
    
    @OnMessage
    public void onMessage(String message, Session session) {
        System.out.println("Received message from " + session.getId() + ": " + message);
        // Echo back or handle client requests if needed
        try {
            session.getBasicRemote().sendText("Server received: " + message);
        } catch (IOException e) {
            System.err.println("Error sending message: " + e.getMessage());
        }
    }
    
    public static void broadcast(String message) {
        synchronized (sessions) {
            Set<Session> closedSessions = new HashSet<>();
            
            for (Session session : sessions) {
                if (session.isOpen()) {
                    try {
                        session.getBasicRemote().sendText(message);
                    } catch (IOException e) {
                        System.err.println("Error broadcasting to session " + session.getId() + ": " + e.getMessage());
                        closedSessions.add(session);
                    }
                } else {
                    closedSessions.add(session);
                }
            }
            
            // Remove closed sessions
            sessions.removeAll(closedSessions);
        }
    }
    
    public static int getConnectedClientsCount() {
        return sessions.size();
    }
}
