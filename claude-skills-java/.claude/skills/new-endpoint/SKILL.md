---
name: new-endpoint
description: Adds a REST endpoint to the employee service, with the service method and a web test.
disable-model-invocation: true
argument-hint: "[HTTP method] [path] [what it returns]"
allowed-tools: Bash(mvn *) PowerShell(mvn *)
---

# Add a REST endpoint

Add this endpoint: $ARGUMENTS

## Steps

1. If the logic does not exist yet, add a method to `EmployeeService`. Controllers never call the repository directly.
2. Add the handler method to `EmployeeController`, under `/employees`.
3. Return records, not `Map` or `String`. Return 404 for a missing employee by letting `EmployeeNotFoundException` reach the existing `@ExceptionHandler`.
4. Add a test to `EmployeeControllerTest` (create it if missing) with `@WebMvcTest(EmployeeController.class)`, `@MockitoBean EmployeeService` and `MockMvc`. Cover the success response and one error response. Name and annotate the test methods as the `java-unit-tests` skill describes (`methodName_whenCondition_shouldResult` and a `@DisplayName` on every test).
5. Run `mvn -q test` and fix anything that fails.

## Do NOT

- Do NOT add new dependencies.
- Do NOT change existing endpoints or their tests.
