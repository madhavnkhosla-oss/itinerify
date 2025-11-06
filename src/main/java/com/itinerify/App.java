package com.itinerify;

import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.Request;
import org.eclipse.jetty.server.Response;
import org.eclipse.jetty.server.Handler;
import org.eclipse.jetty.util.Callback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.itinerify.client.LlmClient;

public final class App {
    private static final Logger LOGGER = LoggerFactory.getLogger(App.class);
    private static final int DEFAULT_PORT = 8080;

    private App() {
    }

    public static void main(String[] args) throws Exception {
        String portEnv = System.getenv("PORT");
        int port = portEnv != null ? Integer.parseInt(portEnv) : DEFAULT_PORT;;
        
        // Allow port to be specified as command line argument
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                LOGGER.warn("Invalid port number: {}. Using default port {}", args[0], DEFAULT_PORT);
            }
        }

        // Create and configure the server
        Server server = new Server(port);
        
        // Set up a simple handler
        server.setHandler(new SimpleHandler());

        // Start the server
        LOGGER.info("Starting Jetty server on port {}", port);
        server.start();
        LOGGER.info("Server started successfully. Visit http://localhost:{}", port);
        
        // Wait for the server to be stopped
        server.join();
    }

    /**
     * Simple HTTP handler that responds to all requests.
     */
    private static class SimpleHandler extends Handler.Abstract {
        @Override
        public boolean handle(Request request, Response response, Callback callback) {
            String path = request.getHttpURI().getPath();
            String method = request.getMethod();
            
            // Add CORS headers to all responses
            addCorsHeaders(response);
            
            LOGGER.info("Received {} request to {}", method, path);
            
            // Handle preflight OPTIONS requests
            if ("OPTIONS".equals(method)) {
                response.setStatus(204); // No Content
                callback.succeeded();
                return true;
            }
    
            // Set response content type
            response.getHeaders().put("Content-Type", "text/plain; charset=utf-8");
    
            // Handle different paths
            String responseBody = switch (path) {
                case "/health" -> "OK";
                case "/itinerary" -> LlmClient.getItinerary();
                default -> "Invalid path: " + path;
            };
    
            // Write response
            response.setStatus(200);
            response.write(true, java.nio.ByteBuffer.wrap(responseBody.getBytes()), callback);
            
            return true;
        }

        private void addCorsHeaders(Response response) {
            // Allow requests from any origin (use specific domain in production)
            String allowedOrigin = System.getenv("CORS_ALLOWED_ORIGIN");
            if (allowedOrigin == null || allowedOrigin.isEmpty()) {
                allowedOrigin = "*"; // Allow all origins (less secure, but convenient for dev)
            }
            
            response.getHeaders().put("Access-Control-Allow-Origin", allowedOrigin);
            response.getHeaders().put("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            response.getHeaders().put("Access-Control-Allow-Headers", "Content-Type, Authorization");
            response.getHeaders().put("Access-Control-Max-Age", "3600"); // Cache preflight for 1 hour
        }
    }


}
