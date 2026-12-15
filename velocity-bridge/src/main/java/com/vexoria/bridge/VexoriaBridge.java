package com.vexoria.bridge;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import net.kyori.adventure.text.Component;
import org.slf4j.Logger;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Plugin(id = "vexoria-bridge", name = "VexoriaBridge", version = "1.0.0",
        description = "Vexoria admin announcements for Velocity")
public final class VexoriaBridge {
    private static final Pattern ITEM = Pattern.compile(
        "\\{\\s*\\"id\\":(\\d+),\\s*\\"message\\":\\"((?:\\\\.|[^\\"])*)\\",\\s*\\"sender\\":\\"((?:\\\\.|[^\\"])*)\\"\\s*\\}"
    );
    private final ProxyServer server;
    private final Logger logger;
    private final Path dataDirectory;
    private final HttpClient client = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(5)).build();
    private String apiUrl;
    private String pluginKey;

    @Inject
    public VexoriaBridge(ProxyServer server, Logger logger, @com.velocitypowered.api.plugin.annotation.DataDirectory Path dataDirectory) {
        this.server = server;
        this.logger = logger;
        this.dataDirectory = dataDirectory;
    }

    @Subscribe
    public void onProxyInitialize(ProxyInitializeEvent event) {
        try {
            Files.createDirectories(dataDirectory);
            Path config = dataDirectory.resolve("config.properties");
            if (!Files.exists(config)) {
                Files.writeString(config, "apiUrl=https://YOUR-WORKER.workers.dev\\npluginKey=SET_A_LONG_RANDOM_SECRET_HERE\\n");
                logger.warn("VexoriaBridge config created. Set apiUrl and pluginKey, then restart Velocity.");
                return;
            }
            java.util.Properties properties = new java.util.Properties();
            try (var reader = Files.newBufferedReader(config)) { properties.load(reader); }
            apiUrl = properties.getProperty("apiUrl", "").trim().replaceAll("/+$", "");
            pluginKey = properties.getProperty("pluginKey", "").trim();
            if (apiUrl.isBlank() || apiUrl.contains("YOUR-WORKER") || pluginKey.length() < 32) {
                logger.error("VexoriaBridge: configure apiUrl and a 32+ character pluginKey in config.properties.");
                return;
            }
            server.getScheduler().buildTask(this, this::poll)
                .repeat(Duration.ofSeconds(5)).schedule();
            logger.info("VexoriaBridge connected to Vexoria announcement queue.");
        } catch (IOException ex) {
            logger.error("Could not initialize VexoriaBridge", ex);
        }
    }

    private void poll() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl + "/api/plugin/announcements"))
                .timeout(Duration.ofSeconds(8))
                .header("X-Plugin-Key", pluginKey)
                .GET().build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                logger.warn("Vexoria API returned HTTP {}", response.statusCode());
                return;
            }
            Matcher matcher = ITEM.matcher(response.body());
            while (matcher.find()) {
                String message = unescape(matcher.group(2));
                String sender = unescape(matcher.group(3));
                Component announcement = Component.text("§5[Vexoria] §f" + message);
                server.getAllPlayers().forEach(player -> player.sendMessage(announcement));
                logger.info("Delivered Vexoria announcement from {}", sender);
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } catch (Exception ex) {
            logger.warn("Could not retrieve Vexoria announcements: {}", ex.getMessage());
        }
    }

    private static String unescape(String value) {
        return value.replace("\\\\", "\\").replace("\\n", "\n").replace("\\r", "\r").replace("\\\"", "\"");
    }
}