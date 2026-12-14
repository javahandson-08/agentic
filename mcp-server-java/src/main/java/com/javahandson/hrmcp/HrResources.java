package com.javahandson.hrmcp;

import org.springframework.ai.mcp.annotation.McpResource;
import org.springframework.stereotype.Component;

/** MCP resource: read-only context that the host application (not the model) decides to attach. */
@Component
public class HrResources {

    @McpResource(uri = "hr://policies/leave",
            name = "leave-policy",
            description = "The company leave policy: yearly days per leave type and carry-forward rules.",
            mimeType = "text/markdown")
    public String leavePolicy() {
        return """
                # Leave policy

                | Leave type | Days per year | Carry forward |
                |---|---|---|
                | CASUAL | 12 | No |
                | SICK | 10 | No |
                | EARNED | 18 | Up to 30 days |

                Sick leave longer than 2 days needs a medical certificate.
                """;
    }
}
