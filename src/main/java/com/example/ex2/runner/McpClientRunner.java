package com.example.ex2.runner;

import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class McpClientRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(McpClientRunner.class);

    private final McpSyncClient postgresMcpClient;
    private final McpSyncClient filesystemMcpClient;

    public McpClientRunner(@Qualifier("postgresMcpClient") McpSyncClient postgresMcpClient,
                           @Qualifier("filesystemMcpClient") McpSyncClient filesystemMcpClient) {
        this.postgresMcpClient = postgresMcpClient;
        this.filesystemMcpClient = filesystemMcpClient;
    }

    @Override
    public void run(String... args) {
        log.info("Checking MCP Clients connection status...");

        try {
            McpSchema.ListToolsResult fsTools = filesystemMcpClient.listTools();
            log.info("FileSystem MCP Server connected successfully! Available tools: {}",
                    fsTools.tools().stream().map(McpSchema.Tool::name).toList());
        } catch (Exception e) {
            log.error("FileSystem MCP Server error: {}", e.getMessage());
        }

        try {
            McpSchema.ListToolsResult pgTools = postgresMcpClient.listTools();
            log.info("Postgres MCP Server connected successfully! Available tools: {}",
                    pgTools.tools().stream().map(McpSchema.Tool::name).toList());
        } catch (Exception e) {
            log.error("Postgres MCP Server error: {}", e.getMessage());
        }
    }
}
