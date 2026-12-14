package com.javahandson.deterministictools;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/**
 * POST /hr/ask with a plain-text question.
 * The X-Manager-Id header stands in for the signed-in user; in a real app it
 * comes from Spring Security, never from the request body or the model.
 */
@RestController
class HrSupportController {

    private final ChatClient chatClient;
    private final BonusTools bonusTools;
    private final LeaveTools leaveTools;

    HrSupportController(ChatClient.Builder builder, BonusTools bonusTools, LeaveTools leaveTools) {
        this.chatClient = builder.build();
        this.bonusTools = bonusTools;
        this.leaveTools = leaveTools;
    }

    @PostMapping("/hr/ask")
    String ask(@RequestHeader("X-Manager-Id") String managerId, @RequestBody String question) {
        return chatClient.prompt()
                .user(question)
                .tools(bonusTools, leaveTools)
                .toolContext(Map.of("managerId", managerId))
                .call()
                .content();
    }
}
