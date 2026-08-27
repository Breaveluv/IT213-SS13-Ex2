package com.example.ex2.config;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.ServerParameters;
import io.modelcontextprotocol.client.transport.StdioClientTransport;
import io.modelcontextprotocol.json.jackson3.JacksonMcpJsonMapper;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;

@Configuration
public class McpClientConfig {

    private final JacksonMcpJsonMapper jsonMapper = new JacksonMcpJsonMapper(JsonMapper.builder().build());

    private String getNpxExecutable() {
        List<String> potentialPaths = Arrays.asList(
                "D:\\node-env\\node-v22.14.0-win-x64\\npx.cmd",
                "npx.cmd",
                "npx"
        );
        for (String p : potentialPaths) {
            if (new File(p).exists()) {
                return p;
            }
        }
        return "npx";
    }

    @Bean(name = "postgresMcpClient", destroyMethod = "close")
    public McpSyncClient postgresMcpClient() {
        String npx = getNpxExecutable();
        ServerParameters params = ServerParameters.builder("cmd.exe")
                .args("/c", npx, "-y", "@modelcontextprotocol/server-postgres", "postgresql://postgres:postgres@localhost:5432/rikkei_logistics_db")
                .build();

        StdioClientTransport transport = new StdioClientTransport(params, jsonMapper);
        McpSyncClient client = McpClient.sync(transport)
                .requestTimeout(Duration.ofSeconds(15))
                .clientInfo(new McpSchema.Implementation("rikkei-postgres-client", "1.0.0"))
                .build();

        client.initialize();
        return client;
    }

    @Bean(name = "filesystemMcpClient", destroyMethod = "close")
    public McpSyncClient filesystemMcpClient() {
        Path allowedDir = Paths.get("C:", "data", "logistics").toAbsolutePath().normalize();
        String normalizedPath = allowedDir.toString().replace('\\', '/');

        String npx = getNpxExecutable();
        ServerParameters params = ServerParameters.builder("cmd.exe")
                .args("/c", npx, "-y", "@modelcontextprotocol/server-filesystem", normalizedPath)
                .build();

        StdioClientTransport transport = new StdioClientTransport(params, jsonMapper);
        McpSyncClient client = McpClient.sync(transport)
                .requestTimeout(Duration.ofSeconds(15))
                .clientInfo(new McpSchema.Implementation("rikkei-filesystem-client", "1.0.0"))
                .build();

        client.initialize();
        return client;
    }
}
