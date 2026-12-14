package com.javahandson.deterministictools;

import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * A pretend LLM so you can run the demo without an API key
 * ({@code --spring.profiles.active=fake}).
 *
 * It plays only the non-deterministic part: it picks a tool and fills the
 * arguments with a simple rule, the way a real model would with a guess.
 * Running the tool is NOT done here: Spring AI's ToolCallingManager runs your
 * real @Tool method, with the real ToolContext, exactly as it does for OpenAI.
 */
@Component
@Profile("fake")
public class FakeChatModel implements ChatModel {

    private static final Pattern EMPLOYEE_ID = Pattern.compile("EMP-\\d+");
    private static final Pattern LEAVE_TYPE =
            Pattern.compile("\\b(casual|sick|earned|maternity) leave", Pattern.CASE_INSENSITIVE);

    private final ToolCallingManager toolCallingManager;

    public FakeChatModel(ToolCallingManager toolCallingManager) {
        this.toolCallingManager = toolCallingManager;
    }

    // ToolCallingChatOptions tell ChatClient that this model accepts tools.
    @Override
    public ChatOptions getOptions() {
        return ToolCallingChatOptions.builder().build();
    }

    @Override
    public ChatOptions getDefaultOptions() {
        return getOptions();
    }

    @Override
    public ChatResponse call(Prompt prompt) {
        List<Message> history = prompt.getInstructions();
        Message last = history.get(history.size() - 1);

        // 5. The tool result is back: write the final reply from it.
        if (last instanceof ToolResponseMessage toolResults) {
            String data = toolResults.getResponses().get(0).responseData();
            return reply(AssistantMessage.builder().content("Tool result: " + data).build());
        }

        // 2-3. Decide which tool to call and with which arguments.
        AssistantMessage.ToolCall toolCall = chooseTool(prompt.getUserMessage().getText());
        if (toolCall == null) {
            return reply(AssistantMessage.builder()
                    .content("I can answer questions about bonuses (give an employee ID) and leave types.")
                    .build());
        }
        ChatResponse toolRequest = reply(AssistantMessage.builder()
                .content("")
                .toolCalls(List.of(toolCall))
                .build());

        // 4. Your application runs the @Tool method, then the loop goes round again.
        ToolExecutionResult result = toolCallingManager.executeToolCalls(prompt, toolRequest);
        return call(new Prompt(result.conversationHistory(), prompt.getOptions()));
    }

    private static AssistantMessage.ToolCall chooseTool(String question) {
        String id = "call_" + UUID.randomUUID();
        Matcher employee = EMPLOYEE_ID.matcher(question);
        if (employee.find()) {
            return new AssistantMessage.ToolCall(id, "function", "getBonusQuote",
                    "{\"employeeId\": \"" + employee.group() + "\"}");
        }
        Matcher leave = LEAVE_TYPE.matcher(question);
        if (leave.find()) {
            return new AssistantMessage.ToolCall(id, "function", "leaveRule",
                    "{\"type\": \"" + leave.group(1).toUpperCase(Locale.ROOT) + "\"}");
        }
        return null;
    }

    private static ChatResponse reply(AssistantMessage message) {
        return new ChatResponse(List.of(new Generation(message)));
    }
}
