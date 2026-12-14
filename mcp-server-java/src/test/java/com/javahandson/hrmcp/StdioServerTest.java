package com.javahandson.hrmcp;

import java.nio.file.Path;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.ServerParameters;
import io.modelcontextprotocol.client.transport.StdioClientTransport;
import io.modelcontextprotocol.json.McpJsonDefaults;
import org.junit.jupiter.api.Test;

/**
 * Starts the server as a child process with the "stdio" profile and talks to it
 * over stdin/stdout, exactly like Claude Desktop does with a local server.
 */
class StdioServerTest {

    @Test
    void hostCanUseToolsResourcesAndPromptsOverStdio() {
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        ServerParameters params = ServerParameters.builder(java)
                .args("-cp", System.getProperty("java.class.path"),
                        HrMcpServerApplication.class.getName(),
                        "--spring.profiles.active=stdio")
                .build();
        var transport = new StdioClientTransport(params, McpJsonDefaults.getMapper());
        try (McpSyncClient client = McpClient.sync(transport).build()) {
            HrServerChecks.runAll(client);
        }
    }
}
