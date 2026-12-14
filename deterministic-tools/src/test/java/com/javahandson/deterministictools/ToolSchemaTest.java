package com.javahandson.deterministictools;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;

/** What the model actually sees: the tool name, description and JSON schema. */
class ToolSchemaTest {

    @Test
    void enumParameterListsOnlyTheFourLeaveTypes() {
        ToolCallback[] callbacks = ToolCallbacks.from(new LeaveTools(new LeaveRules()));
        String schema = callbacks[0].getToolDefinition().inputSchema();

        assertThat(schema).contains("CASUAL", "SICK", "EARNED", "MATERNITY");
    }

    @Test
    void toolContextIsNeverPartOfTheSchemaSentToTheModel() {
        ToolCallback[] callbacks = ToolCallbacks.from(new BonusTools(null, null));
        String schema = callbacks[0].getToolDefinition().inputSchema();

        assertThat(schema).contains("employeeId");
        assertThat(schema).doesNotContain("managerId", "toolContext");
    }
}
