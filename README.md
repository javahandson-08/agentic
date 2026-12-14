# Agentic AI in Java

Runnable Java projects for the agentic AI articles on [javahandson.com](https://javahandson.com/). Each folder is a separate Maven project with its own README.

| Folder | Article | What it shows |
|---|---|---|
| [`deterministic-tools`](deterministic-tools/) | [Deterministic Tools in Agentic AI: A Practical Guide for Java Developers](https://javahandson.com/deterministic-tools/) | Spring AI `@Tool` methods for an HR support agent: plain-Java policy, `ToolContext` for the signed-in user, enum parameters, an idempotent write tool, and tests that run without an API key |
| [`mcp-server-java`](mcp-server-java/) | [Model Context Protocol MCP in Java: Build a Claude MCP Server with Spring AI](https://javahandson.com/claude-mcp/) | An HR MCP server with `@McpTool`, `@McpResource` and `@McpPrompt`, runnable over stdio and Streamable HTTP, with tests that connect through the official MCP Java client |
| [`claude-skills-java`](claude-skills-java/) | [Claude Code Skills for Java Developers: How SKILL.md Works](https://javahandson.com/claude-skills/) | Two project skills for a Spring Boot service: a model-invoked `java-unit-tests` skill with a supporting file, and a manual `/new-endpoint` skill with arguments, plus notes from real Claude Code sessions |

Needs JDK 21+ and Maven 3.9+.
