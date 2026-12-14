# Claude Code Skills for a Java Project

Code for the article [Claude Code Skills for Java Developers: How SKILL.md Works](https://javahandson.com/claude-skills/) on javahandson.com.

A small Spring Boot employee service with two project skills in `.claude/skills/`. Open this folder in Claude Code and the skills are available to everyone who clones the repo.

![How Claude Code uses a skill](docs/claude-code-skills-flow.jpg)

## The skills

| Skill | Who starts it | What it does |
|---|---|---|
| [`java-unit-tests`](.claude/skills/java-unit-tests/SKILL.md) | Claude, when your request matches the description | Writes JUnit 5 + Mockito + AssertJ tests in the team style, then runs them. Has a supporting file, [`example.md`](.claude/skills/java-unit-tests/example.md). |
| [`new-endpoint`](.claude/skills/new-endpoint/SKILL.md) | You, by typing `/new-endpoint ...` (`disable-model-invocation: true`) | Adds a REST endpoint, the service method and a `@WebMvcTest`, using `$ARGUMENTS`. |

## Try it

```bash
cd claude-skills-java
claude
> Write unit tests for EmployeeService
> /new-endpoint GET /employees/department/{name} returns active employees sorted by name
```

`EmployeeServiceTest` and `EmployeeControllerTest` in this repo were written by Claude Code with these skills. [docs/session-notes.md](docs/session-notes.md) lists every step of both sessions and what went wrong.

## Tested with

- Claude Code 2.1.346 on Windows 11
- JDK 25.0.4 (the project targets Java 21+), Spring Boot 4.1.3, Maven 3.9

```bash
mvn test   # 17 tests
```
