---
name: java-unit-tests
description: Writes JUnit 5 unit tests for Java service classes in this project, using Mockito and AssertJ. Use when the user asks to write, add or generate unit tests, test cases or test coverage for a Java class or method.
allowed-tools: Bash(mvn *) PowerShell(mvn *)
---

# Java unit tests

Write unit tests that follow this team's conventions. A test must pass before you finish.

## Setup

- JUnit 5 (Jupiter), Mockito and AssertJ. All three come with `spring-boot-starter-test`; do not add dependencies.
- Unit tests only: no `@SpringBootTest`, no Spring context.
- Test class: `<ClassName>Test` in the same package, under `src/test/java`.
- Annotate the class with `@ExtendWith(MockitoExtension.class)`.
- Dependencies are `@Mock` fields. The class under test is an `@InjectMocks` field.

## Naming

- Test methods: `methodName_whenCondition_shouldResult`, for example `giveRaise_whenPercentAboveMax_shouldThrow`.
- Every test method has a `@DisplayName` with a plain-English sentence.
- One behaviour per test method.

## What to cover for each public method

1. The normal case.
2. Every `throw` in the method: one test per exception, checking type and message.
3. Boundaries of every range check: the lowest and highest valid value and one value outside on each side.
4. For write methods: `verify` the save call on success, and `verify(..., never())` that nothing is saved when the method throws.

## Assertions

- AssertJ only: `assertThat(...)`, `assertThatThrownBy(...)`.
- Compare `BigDecimal` with `isEqualByComparingTo`, never `isEqualTo`.

## Do NOT

- Do NOT use JUnit 4 (`@RunWith`, `org.junit.Test`, `@Before`).
- Do NOT use `assertEquals` or `assertTrue`.
- Do NOT call `Mockito.mock()` inside test methods; use `@Mock` fields.
- Do NOT test private methods or change production code to make a test pass. If the code looks wrong, say so instead.

## Before you finish

Run `mvn -q test -Dtest=<ClassName>Test` and fix the test until it passes.

For the expected style, see [example.md](example.md).
