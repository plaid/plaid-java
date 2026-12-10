# Contributing

Instructions for contributing to [plaid-java][1]. A java client library for the [Plaid API][2]. This library is fully generated from the [Plaid OpenAPI spec][3].

This library cannot directly accept PRs from the public as it is generated from internal Plaid sources on the internal Plaid GitHub instance and any changes made directly to this repo will be overwritten. If you submit a PR and it is accepted, a member of Plaid engineering will copy and paste your change into the upstream, internal version of this repo rather than merging your PR. 

Plaid employees should make any changes on the internal Plaid GitHub and not on the public repo. 

## Setup

If you find an issue, please investigate whether it is a type problem with [OpenAPI][3] or a problem with the generated SDK. Then open an issue and Plaid will investigate further.

## Running Tests

The SDK supports Java 8 and later; building it needs JDK 11 or later.

- Compile both clients and run the offline tests with `./gradlew compileJava compileTestJava test`.
- Run the previous SDK's Sandbox tests (`com.plaid.client.legacy`) by copying your `client_id` and Sandbox `secret` from the [Plaid Dashboard](https://dashboard.plaid.com/) into `PLAID_CLIENT_ID` and `PLAID_SECRET`. They use JUnit 4, so add `testRuntimeOnly 'org.junit.vintage:junit-vintage-engine:5.8.2'` to `build.gradle` locally, then run `./gradlew test --tests 'com.plaid.client.legacy.*'`.

[1]: https://github.com/plaid/plaid-java
[2]: https://plaid.com
[3]: https://github.com/plaid/plaid-openapi

## Reviewing a generated SDK candidate

Run **Review a generated Java SDK candidate** from `master` with the source workflow run ID to verify its signed package and source patch. The default dispatch only verifies. Check the proposed version and breaking changes, exported types, and changelog before approving a breaking candidate.

Maintainers can opt into candidate PR creation with `SDK_OPEN_CANDIDATES=true`. Configure the `sdk-candidate-pr` environment for `master` with the creator App's `SDK_CANDIDATE_APP_CLIENT_ID`, `SDK_CANDIDATE_APP_SLUG`, and environment-only secret `SDK_CANDIDATE_APP_PRIVATE_KEY`. Non-breaking candidates open ready for auto-merge when `SDK_AUTOMERGE_ENABLED=true` (using the separate `plaid-go-sdk-merge` App in `sdk-candidate-merge` with a PR-only bypass ruleset); breaking or major candidates always stay as drafts.

After merge, the tag workflow verifies the source patch, CI, approval (or verified non-breaking auto-merge), and exact merged commit before pushing a signed tag that starts the existing Maven Central publishing workflow. Keep all private keys as environment-only secrets (never repository secrets); the caller passes them explicitly by name only because GitHub Actions requires named passthrough across reusable workflows. See the [signing controls](https://github.com/plaid/plaid-openapi/blob/d134bad0cc72c634d0b9b4dfee3855b99bb44f79/pipeline/candidates/tag/README.md) for details.
