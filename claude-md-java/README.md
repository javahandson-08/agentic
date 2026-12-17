# CLAUDE.md for a Java Project: With and Without

Code for the article [CLAUDE.md Java Project Guide](https://javahandson.com/java-claude-md/) on javahandson.com.

A small Spring Boot employee service with a short `CLAUDE.md`. The same request was run three times without the file, three times with a longer version, and three times with the short version in this folder.

## The request

> Add an endpoint to search employees by name. Partial match, ignore case.

## Results

| What was checked | No file | Long file | Short file |
|---|---|---|---|
| Salary left out of the results | 0 of 3 | 3 of 3 | 3 of 3 |
| Only active employees | 0 of 3 | 3 of 3 | 3 of 3 |
| Changelog updated | 3 of 3 | 3 of 3 | 3 of 3 |
| Tests written for the new code | 3 of 3 | 3 of 3 | 3 of 3 |

The code changes of all nine runs are in [docs/results](docs/results). The longer file is [docs/CLAUDE-long-version.md](docs/CLAUDE-long-version.md). Its two extra rules (run all tests, update the changelog) made no difference here, so they were removed.

Three runs per version is a small sample. Your results can differ with another project or model.

## Try it

Copy this folder out of the repository first, so that no other instruction file is picked up.

```bash
cd claude-md-java
claude
> Add an endpoint to search employees by name. Partial match, ignore case.
```

Then undo the changes, delete `CLAUDE.md` and `.claude/rules/`, and send the same request again.

## Files

- [`CLAUDE.md`](CLAUDE.md): four rules that the code does not show
- [`.claude/rules/tests.md`](.claude/rules/tests.md): loads only when Claude works with test files

## Tested with

- Claude Code 2.1.351 on Windows 11, auto memory off
- JDK 25.0.4 (the project targets Java 21+), Spring Boot 4.1.3, Maven 3.9.16

```bash
mvn test   # 17 tests
```
