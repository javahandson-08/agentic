package com.javahandson.hrmcp;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.stream.Collectors;

import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import io.modelcontextprotocol.spec.McpSchema.GetPromptRequest;
import io.modelcontextprotocol.spec.McpSchema.GetPromptResult;
import io.modelcontextprotocol.spec.McpSchema.ListToolsResult;
import io.modelcontextprotocol.spec.McpSchema.ReadResourceRequest;
import io.modelcontextprotocol.spec.McpSchema.ReadResourceResult;
import io.modelcontextprotocol.spec.McpSchema.TextContent;
import io.modelcontextprotocol.spec.McpSchema.TextResourceContents;
import io.modelcontextprotocol.spec.McpSchema.Tool;

/**
 * What an MCP host such as Claude Desktop or Claude Code does with the server,
 * step by step. The same checks run over Streamable HTTP and over stdio.
 */
final class HrServerChecks {

    private HrServerChecks() {}

    static void runAll(McpSyncClient client) {
        // 1. Handshake: client and server agree on a protocol version and exchange capabilities
        var init = client.initialize();
        assertThat(init.serverInfo().name()).isEqualTo("hr-mcp-server");
        assertThat(init.capabilities().tools()).isNotNull();
        assertThat(init.capabilities().resources()).isNotNull();
        assertThat(init.capabilities().prompts()).isNotNull();

        // 2. Discovery: the host reads the tool list and gives it to the model
        ListToolsResult tools = client.listTools();
        Map<String, Tool> byName = tools.tools().stream().collect(Collectors.toMap(Tool::name, t -> t));
        assertThat(byName).containsOnlyKeys("findEmployee", "leaveBalance");
        Tool leave = byName.get("leaveBalance");
        @SuppressWarnings("unchecked")
        Map<String, Object> properties = (Map<String, Object>) leave.inputSchema().get("properties");
        assertThat(properties).containsKeys("employeeId", "type");
        assertThat(properties.get("type").toString()).contains("CASUAL", "SICK", "EARNED");
        assertThat(leave.annotations().readOnlyHint()).isTrue();
        assertThat(leave.annotations().openWorldHint()).isFalse(); // internal data, not the open internet

        // 3. Tool call: the model asked for findEmployee(EMP-1029)
        CallToolResult found = client.callTool(new CallToolRequest("findEmployee", Map.of("employeeId", "EMP-1029")));
        assertThat(found.isError()).isFalse();
        assertThat(text(found)).contains("Asha Rao", "Engineering", "MGR-7");

        CallToolResult balance = client.callTool(new CallToolRequest("leaveBalance",
                Map.of("employeeId", "EMP-1029", "type", "EARNED")));
        assertThat(text(balance)).contains("\"entitled\":18", "\"used\":6", "\"remaining\":12");

        // 4. A failing tool comes back as a result with isError=true, not as a broken connection
        CallToolResult missing = client.callTool(new CallToolRequest("findEmployee", Map.of("employeeId", "EMP-9999")));
        assertThat(missing.isError()).isTrue();
        assertThat(text(missing)).contains("No employee EMP-9999");

        // 5. Resource: read-only context the host can attach
        ReadResourceResult policy = client.readResource(new ReadResourceRequest("hr://policies/leave"));
        assertThat(((TextResourceContents) policy.contents().get(0)).text()).contains("| EARNED | 18 |");

        // 6. Prompt: a template the user picks, filled in by the server
        GetPromptResult prompt = client.getPrompt(new GetPromptRequest("leave-summary", Map.of("employeeId", "EMP-1029")));
        assertThat(((TextContent) prompt.messages().get(0).content()).text())
                .contains("employee EMP-1029", "leaveBalance tool");
    }

    private static String text(CallToolResult result) {
        return result.content().stream()
                .filter(TextContent.class::isInstance)
                .map(c -> ((TextContent) c).text())
                .collect(Collectors.joining());
    }
}
