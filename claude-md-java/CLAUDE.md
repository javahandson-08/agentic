# Employee Service

## API rules

- Salary is confidential. Only `GET /employees/{id}` and `POST /employees/{id}/raise` may return it. Every other endpoint returns a record without the salary.
- Endpoints that return a list include only active employees, unless the task says otherwise.

## Do not

- Do not add a dependency to `pom.xml` without asking first.
- Do not change the sample data in `InMemoryEmployeeRepository`.
