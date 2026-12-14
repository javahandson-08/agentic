package com.javahandson.hrmcp;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/** Starts the server on a random port and connects to http://localhost:<port>/mcp like a remote MCP host. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class StreamableHttpServerTest {

    @LocalServerPort
    private int port;

    @Test
    void hostCanUseToolsResourcesAndPromptsOverHttp() {
        var transport = HttpClientStreamableHttpTransport.builder("http://localhost:" + port).build();
        try (McpSyncClient client = McpClient.sync(transport).build()) {
            HrServerChecks.runAll(client);
        }
    }
}
