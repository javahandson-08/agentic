# Employee Service

Spring Boot 4.1 REST API on Java 21, built with Maven. Data is kept in memory, there is no database.

## Commands

- All tests: `mvn -q test`
- One test class: `mvn -q test -Dtest=EmployeeServiceTest`
- Run all tests after every code change, before you say the work is done.

## API rules

- Salary is confidential. Only `GET /employees/{id}` and `POST /employees/{id}/raise` may return it. Every other endpoint returns a record without the salary.
- Endpoints that return a list include only active employees, unless the task says otherwise.
- Add one line under "Unreleased" in `CHANGELOG.md` for every new or changed endpoint.

## Do not

- Do not add a dependency to `pom.xml` without asking first.
- Do not change the sample data in `InMemoryEmployeeRepository`.
