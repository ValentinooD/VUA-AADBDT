package me.valentinood.authentication.oauth;

import com.sun.net.httpserver.HttpServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;

public class OAuthCallbackServer extends Thread {
    private static final Logger LOGGER = LoggerFactory.getLogger(OAuthCallbackServer.class);

    private final int port;
    private String returnCode = null;

    public OAuthCallbackServer(int port) {
        super("OAuthCallbackServerThread");
        this.port = port;
    }

    @Override
    public void run() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

            server.createContext("/callback", exchange -> {
                String query = exchange.getRequestURI().getQuery();
                returnCode = query.split("code=")[1].split("&")[0];
                LOGGER.info("Received return code {}", returnCode);

                InputStream is = getClass().getResourceAsStream("/assets/html/success.html");
                String msg = "Login successful! You can close this tab.";
                if (is != null) {
                    msg = new String(is.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
                } else {
                    LOGGER.error("InputStream is null for endpoint /callback. Displaying default message.");
                }

                exchange.sendResponseHeaders(200, msg.length());
                exchange.getResponseBody().write(msg.getBytes());
                exchange.close();
            });

            server.createContext("/success.png", exchange -> {
                InputStream is = getClass().getResourceAsStream("/assets/img/success.png");
                if (is == null) {
                    LOGGER.error("Input stream is null for endpoint /success.ong");
                    exchange.sendResponseHeaders(404, -1);
                    exchange.getResponseBody().close();
                    return;
                }
                exchange.getResponseHeaders().set("Content-Type", "image/png");
                exchange.getResponseHeaders().set("Cache-Control", "no-store");

                exchange.sendResponseHeaders(200, 0);

                try (OutputStream os = exchange.getResponseBody()) {
                    is.transferTo(os);
                }
                exchange.close();
            });

            server.start();
            LOGGER.info("Callback server started on port {}", port);

            while (returnCode == null) {
                Thread.sleep(500);
            }

            Thread.sleep(5000);
            server.stop(0);
            LOGGER.info("Callback server has been stopped");
        } catch (IOException | InterruptedException ex) {
            LOGGER.error("Exception occurred while running callback server", ex);
        }
    }

    public String getReturnCode() {
        return returnCode;
    }
}
