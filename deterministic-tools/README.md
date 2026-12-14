# Deterministic Tools in Agentic AI (Spring AI)

Runnable code for the article [Deterministic Tools in Agentic AI: A Practical Guide for Java Developers](https://javahandson.com/deterministic-tools/) on javahandson.com.

![Where determinism lives in an agent loop](docs/deterministic-tools-agent-loop.jpg)

A small HR support agent for managers. A manager asks "How much bonus will EMP-1029 get?". The model only picks the tool and passes the employee ID. Plain Java code does the rest: it loads the salary and joining date, checks that the employee is in the manager's team, and applies the bonus policy.

The bonus policy is made up for the article: 10% of the annual salary after 12 months of service, 5% after 6 months, nothing before that.

You do **not** need an API key. A fake model (`fake` profile) picks the tools with a simple rule, and Spring AI runs your real `@Tool` methods, so the demo and the tests run offline. If you set `OPENAI_API_KEY`, the same code talks to a real model.

Tested on JDK 25.0.4, Maven 3.9.16, Spring Boot 4.1.3 and Spring AI 2.0.3. Needs JDK 21+.

## Run the tests

```bash
git clone https://github.com/javahandson-08/agentic.git
cd agentic/deterministic-tools
mvn test                       # 12 tests, no API key needed
```

## Run the app

With the fake model:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=fake
```

With a real OpenAI model:

```bash
export OPENAI_API_KEY=sk-...   # PowerShell: $env:OPENAI_API_KEY="sk-..."
mvn spring-boot:run
```

Ask a question. The `X-Manager-Id` header stands in for the signed-in user (in a real app it comes from Spring Security):

```bash
curl -X POST localhost:8080/hr/ask -H "Content-Type: text/plain" \
     -H "X-Manager-Id: MGR-7" -d "How much bonus will EMP-1029 get this year?"
```

Output with the fake model (it returns the tool result as it is; a real model writes a sentence around it):

```text
MGR-7: How much bonus will EMP-1029 get this year?
Tool result: {"annualSalary":1499000.00,"monthsOfService":18,"bonus":149900.00}

MGR-9: How much bonus will EMP-1029 get this year?
Tool result: No employee EMP-1029 found in your team. Ask the manager to check the employee ID.

MGR-7: How many days of sick leave do we get?
Tool result: {"type":"SICK","daysPerYear":10,"carryForward":false}
```

The second answer is the point of the demo. MGR-9 asks about an employee from another team, the query scoped by manager ID finds nothing, and the tool's error message goes back to the model instead of failing the request (`spring.ai.tools.throw-exception-on-error=false`).

## Where each article section lives

| Article section | Code |
|---|---|
| 4.1 Keep the logic in a plain class | `BonusPolicy`, `BonusQuote`, `TimeConfig` (the `Clock` bean) |
| 4.2 Expose it as a tool with @Tool | `FirstBonusTools` (the first version: the model supplies salary and date) |
| 4.3 Don't let the model supply facts you already have | `BonusTools` (`ToolContext`), `EmployeeRepository`, `HrSupportController` |
| 4.4 Write error messages the model can use | `BonusTools`, `application.properties` |
| 5.2 Constrain inputs with enums | `LeaveType`, `LeaveTools`, `LeaveRules` |
| 5.4 Make write tools idempotent | `BonusPaymentTools`, `BonusPaymentRepository` (`putIfAbsent` plays the UNIQUE constraint) |
| 7.1 Unit test the tool without the model | `BonusPolicyTest` (fixed `Clock`) |
| Tests for the rest | `BonusPaymentToolsTest` (retry and 50 parallel calls, one payment), `ToolSchemaTest` (enum values in the schema; `ToolContext` never in it), `HrSupportControllerTest` (the full loop over HTTP) |

`FakeChatModel` plays only the model's part: it chooses a tool and fills the arguments. Running the tool is done by Spring AI's `ToolCallingManager`, the same code path a real provider uses.
