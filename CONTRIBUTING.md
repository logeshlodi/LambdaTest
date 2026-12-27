# Contributing

This is a personal learning repository, but suggestions and fixes are welcome.

1. Open an issue first for anything larger than a typo.
2. Branch from `main`, keep one topic per pull request.
3. Run `./mvnw verify -Dsuite=suites/offline.xml` and `./mvnw verify -Dheadless=true` before you push.
4. A new page needs a page object in `src/main/java/io/github/logeshlodi/lambdatest/pages` and a copy in
   `src/test/resources/practice-site` with the live page's ids, so it runs offline.
5. Never commit credentials. LambdaTest keys come from `LT_USERNAME` and `LT_ACCESS_KEY` only.
6. Explain the *why* of a change in the pull request, as the lessons do in their comments.

Code style: tabs in Java (see `.editorconfig`), AssertJ for assertions, explicit waits only.
