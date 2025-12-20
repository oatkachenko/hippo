package io.hippo.web;

import org.eclipse.jetty.ee11.servlet.DefaultServlet;
import org.eclipse.jetty.ee11.servlet.ServletContextHandler;
import org.eclipse.jetty.ee11.websocket.jakarta.server.config.JakartaWebSocketServletContainerInitializer;
import org.eclipse.jetty.server.Server;

import java.nio.ByteBuffer;

public class JettyServer {
    private static final int PORT = 8080;
    private static final String CONTEXT_PATH = "/";
    private final Server server;

    private JettyServer(Server server) {
        this.server = server;
    }

    public void broadcastSegmentIoStatistic(ByteBuffer buffer) {
        SegmentIOSocketEndpoint.broadcast(buffer);
    }

    public static JettyServer start() throws Exception {
        Server server = new Server(PORT);
        ServletContextHandler handler = new ServletContextHandler(CONTEXT_PATH, ServletContextHandler.SESSIONS);
        server.setHandler(handler);

        handler.setBaseResourceAsString("frontend/build");
        handler.addServlet(DefaultServlet.class, "/");

        JakartaWebSocketServletContainerInitializer.configure(handler,
                (_, container) -> container.addEndpoint(SegmentIOSocketEndpoint.class));
        server.start();
        return new JettyServer(server);
    }
}