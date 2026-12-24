# Security policy

## Reporting

Please report a security problem privately through GitHub's "Report a vulnerability"
(Security tab) rather than in a public issue.

## Secrets

- LambdaTest credentials are read only from the `LT_USERNAME` and `LT_ACCESS_KEY` environment
  variables and, in CI, from repository secrets. They must never appear in code, `config.properties`
  or test data.
- An earlier version of this repository had an access key in the source. It was removed from the
  code in December 2026 but is still in old commits, so that key must be regenerated in the
  LambdaTest account settings and treated as public.
- `.gitignore` excludes `.env` and `*.local.properties` for local secrets.

## Supported versions

Only the `main` branch is maintained.
