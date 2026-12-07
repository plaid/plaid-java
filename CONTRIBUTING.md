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
