# Session notes: what Claude Code did with these skills

Both runs used Claude Code 2.1.346 in headless mode (`claude -p`) on Windows 11, in this folder, on 14 Dec 2026.

## Run 1: a model-invoked skill

```bash
claude -p "Write unit tests for EmployeeService" \
  --allowedTools "Read,Write,Edit,Glob,Grep,Skill,Bash(mvn *)" --permission-mode acceptEdits
```

The request does not name the skill. The tool calls, in order:

1. `Skill` → `java-unit-tests` (Claude matched the request to the skill's description)
2. `Glob` → `**/*.java`
3. `Read` → `.claude/skills/java-unit-tests/example.md` (the supporting file, read only now)
4. `Read` → `EmployeeService`, `Employee`, `EmployeeRepository`, `EmployeeNotFoundException`
5. `Write` → `src/test/java/.../EmployeeServiceTest.java`
6. Runs `mvn -q test -Dtest=EmployeeServiceTest`, as the skill's "Before you finish" section says

Result: [`EmployeeServiceTest`](../src/test/java/com/javahandson/employees/EmployeeServiceTest.java), 14 tests, all passing. Checked against the skill: every method has `@DisplayName` and the `methodName_whenCondition_shouldResult` name, money is compared with `isEqualByComparingTo`, failures check `verify(..., never()).save(...)`, and there is no `assertEquals`, `assertTrue`, JUnit 4 or `@SpringBootTest`.

What went wrong:

- On Windows, Claude first tried Maven through PowerShell. Only `Bash(mvn *)` was allowed, so those calls were refused and it fell back to Bash. Fix: the skills now allow `Bash(mvn *) PowerShell(mvn *)`.
- Claude's final summary said "15 tests". The file has 14. Always check the numbers.

## Run 2: a manual skill with arguments

```bash
claude -p "/new-endpoint POST /employees/{id}/raise?percent=10 returns the employee with the new salary; 400 for an invalid percent" \
  --allowedTools "Read,Write,Edit,Glob,Grep,Skill" --permission-mode acceptEdits
```

`new-endpoint` has `disable-model-invocation: true`, so it only runs when typed. The text after the name became `$ARGUMENTS`.

Claude read the service and controller, saw that `EmployeeService.giveRaise` already existed (step 1 of the skill), added the `POST /{id}/raise` handler, an `ErrorResponse` record, 400 and 409 handlers, and [`EmployeeControllerTest`](../src/test/java/com/javahandson/employees/EmployeeControllerTest.java) with `@WebMvcTest`, `@MockitoBean` and `MockMvc`. All 17 tests pass.

What we learned:

- Maven was not in `--allowedTools` this time. `mvn -q test` still ran without a prompt, because the skill's own `allowed-tools` pre-approved it.
- Three compound PowerShell commands (with `;`, redirects or a glob) were refused: a simple `mvn *` pattern does not cover them.
- The controller test does not follow the unit-test naming rules. Skills do not share rules unless one says so, and in `claude -p` only the first skill loads. The `new-endpoint` skill now points to the `java-unit-tests` conventions. `EmployeeControllerTest` is kept exactly as Claude wrote it before that line was added.
