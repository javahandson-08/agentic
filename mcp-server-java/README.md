# HR MCP Server in Java (Spring AI)

Code for the article [Model Context Protocol MCP in Java: Build a Claude MCP Server with Spring AI](https://javahandson.com/claude-mcp/) on javahandson.com.

A small Spring Boot app that gives Claude (or any MCP host) access to HR data over the Model Context Protocol. A manager can ask *"How many earned leaves does EMP-1029 have left?"* and Claude answers by calling the server's tools.

![How Claude uses a Java MCP server](docs/claude-mcp-java-server-flow.jpg)

## What the server exposes

| MCP primitive | Name | Who triggers it | Class |
|---|---|---|---|
| Tool | `findEmployee` | the model | `HrTools` |
| Tool | `leaveBalance` (leave type is an enum: `CASUAL`, `SICK`, `EARNED`) | the model | `HrTools` |
| Resource | `hr://policies/leave` (markdown) | the host application | `HrResources` |
| Prompt | `leave-summary` (argument: `employeeId`) | the user | `HrPrompts` |

The data lives in `HrRepository`, an in-memory stand-in for your real repository. Sample employees: `EMP-1029` (Asha Rao), `EMP-1030` (Vikram Shah), `EMP-2001` (Neha Joshi).

## Tested with

- JDK 25.0.4 (the project targets Java 21+)
- Spring Boot 4.1.3
- Spring AI 2.0.3 (`spring-ai-starter-mcp-server-webmvc`), which brings MCP Java SDK 2.1.0
- Claude Code 2.1.346

## Build and test

```bash
mvn test
```

The two tests connect to the server with the official MCP Java client, the same way a host does, and run the full session: `initialize`, `tools/list`, `tools/call`, an error case, `resources/read` and `prompts/get`.

- `StreamableHttpServerTest` starts the app on a random port and connects to `/mcp`.
- `StdioServerTest` starts the app as a child process with the `stdio` profile and talks over stdin/stdout.

No API key is needed: an MCP server never calls a model, the host does.

## Run it

```bash
mvn package -DskipTests
```

### Option 1: Streamable HTTP (remote style)

```bash
java -jar target/hr-mcp-server-1.0.0.jar
# endpoint: http://localhost:8080/mcp
claude mcp add --transport http hr http://localhost:8080/mcp
```

### Option 2: stdio (local style, the host starts the process)

```bash
claude mcp add hr -- java -jar /full/path/to/target/hr-mcp-server-1.0.0.jar --spring.profiles.active=stdio
```

Claude Desktop (`claude_desktop_config.json`):

```json
{
  "mcpServers": {
    "hr": {
      "command": "java",
      "args": ["-jar", "/full/path/to/target/hr-mcp-server-1.0.0.jar", "--spring.profiles.active=stdio"]
    }
  }
}
```

The `stdio` profile turns off the web server, the banner and console logging. Over stdio, stdout belongs to the protocol: one stray log line there breaks the connection.

## Try it with curl (Streamable HTTP)

```bash
# 1. initialize: note the Mcp-Session-Id response header
curl -i http://localhost:8080/mcp \
  -H "Content-Type: application/json" -H "Accept: application/json, text/event-stream" \
  -d '{"jsonrpc":"2.0","id":1,"method":"initialize","params":{"protocolVersion":"2025-06-18","capabilities":{},"clientInfo":{"name":"curl","version":"1.0"}}}'

# 2. call a tool with that session id
curl http://localhost:8080/mcp \
  -H "Content-Type: application/json" -H "Accept: application/json, text/event-stream" \
  -H "Mcp-Session-Id: <id from step 1>" \
  -d '{"jsonrpc":"2.0","id":2,"method":"tools/call","params":{"name":"leaveBalance","arguments":{"employeeId":"EMP-1029","type":"EARNED"}}}'
```

Result: `{"employeeId":"EMP-1029","type":"EARNED","entitled":18,"used":6,"remaining":12}`
