---
paths:
  - "src/test/**/*.java"
---

# Test rules

- Every endpoint that returns a list needs a controller test that checks `salary` is not in the JSON.
- Every endpoint that returns a list needs a test with an inactive employee in the data.
