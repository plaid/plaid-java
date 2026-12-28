# Java SDK Migration Guide

Learn how to migrate to version 49 of the Plaid Java SDK, or continue using the previous SDK.

## Overview

Version 49 of `com.plaid:plaid-java` introduces a new SDK. Plaid can release updates to the new SDK more frequently, so new API features will be available in the SDK sooner after they launch.

Version 49 also includes the previous SDK in the `com.plaid.client.legacy` package, and each version 49 release updates it with the same API changes as the new SDK. Plaid has not set a date to remove the legacy package, so you can migrate at your own pace.

### Summary of updates

- Endpoints are grouped by product, such as `client.accounts().get(...)` and `client.link().createToken(...)`, instead of being methods on a single Retrofit interface.
- Calls return the response model directly and throw an exception on failure, instead of returning a Retrofit `Call`.
- Requests are built with builders that ask for required fields first.
- Optional and nullable response fields are returned as `Optional`.
- Enums are classes rather than Java `enum` types, and keep values the SDK doesn't know about.
- Errors are thrown as subclasses of `PlaidClientApiException` and include the parsed Plaid error.
- Many paginated endpoints return an iterable, so you do not need to write your own pagination loop.
- The new SDK uses OkHttp and Jackson instead of Retrofit and Gson.

## Migration walkthrough

You can upgrade to version 49 without changing any calls, then migrate to the new SDK one workflow at a time.

## Install version 49

Update the dependency in your build:

```xml
<dependency>
  <groupId>com.plaid</groupId>
  <artifactId>plaid-java</artifactId>
  <version>49.0.0</version>
</dependency>
```

For Gradle:

```groovy
implementation 'com.plaid:plaid-java:49.0.0'
```

> [!NOTE]
> Version 49 supports Java 8 and later.

Both SDKs ship in the same artifact, so a build can't depend on version 49 for one and an earlier version for the other. Version 49 brings in OkHttp 5 and Jackson as well as the previous SDK's Retrofit and Gson dependencies. If your build pins OkHttp or its `logging-interceptor` at version 4, or uses a BOM that manages OkHttp or Jackson versions, such as Spring Boot's, override them with the versions that version 49 requires.

## Switch your imports to the legacy package

Both SDKs share the root package `com.plaid.client`, and the previous SDK moves into `com.plaid.client.legacy`:

| SDK          | Client                                                   | Models                          |
| ------------ | -------------------------------------------------------- | ------------------------------- |
| New SDK      | `com.plaid.client.PlaidClient`                           | `com.plaid.client.types`, and request types under `com.plaid.client.resources` |
| Previous SDK | `com.plaid.client.legacy.ApiClient` and `com.plaid.client.legacy.request.PlaidApi` | `com.plaid.client.legacy.model` |

To keep existing code working, change each `com.plaid.client.` import to `com.plaid.client.legacy.`:

```java
import com.plaid.client.legacy.ApiClient;
import com.plaid.client.legacy.model.AccountsGetRequest;
import com.plaid.client.legacy.model.AccountsGetResponse;
import com.plaid.client.legacy.request.PlaidApi;
```

To make that change across a source tree, run this from its root:

```bash
grep -rl --null --include='*.java' --include='*.kt' 'com\.plaid\.client\.' . | xargs -0 perl -pi -e 's/\bcom\.plaid\.client\.(?=(ApiClient|JSON|ServerConfiguration|ServerVariable|StringUtil|CollectionFormats|auth|model|request)\b)/com.plaid.client.legacy./g'
```

The previous SDK otherwise behaves as it did. Update fully qualified class names in strings too, such as those in configuration files or reflection, and in Gson type adapters you registered for Plaid models.

## Create a client with the new SDK

**Previous SDK**

```java
import com.plaid.client.ApiClient;
import com.plaid.client.request.PlaidApi;

HashMap<String, String> apiKeys = new HashMap<>();
apiKeys.put("clientId", System.getenv("PLAID_CLIENT_ID"));
apiKeys.put("secret", System.getenv("PLAID_SECRET"));
ApiClient apiClient = new ApiClient(apiKeys);
apiClient.setPlaidAdapter(ApiClient.Sandbox);
PlaidApi plaidApi = apiClient.createService(PlaidApi.class);
```

**New SDK**

```java
import com.plaid.client.PlaidClient;
import com.plaid.client.core.Environment;

PlaidClient client = PlaidClient.builder()
    .environment(Environment.SANDBOX)
    .clientId(System.getenv("PLAID_CLIENT_ID"))
    .secret(System.getenv("PLAID_SECRET"))
    .build();
```

Use `Environment.PRODUCTION` for Production. The builder reads `PLAID_CLIENT_ID`, `PLAID_SECRET`, and `PLAID_VERSION` from the environment when they are not set, and the API version defaults to `2020-09-14`. `build()` throws if no secret is set, but not if the client ID is missing.

> [!WARNING]
> Always set the environment explicitly. A client built without one sends requests to Production.

To use a base URL other than Sandbox or Production, such as a proxy, pass `Environment.custom(url)`.

`PlaidClient` is safe to share between threads, so create one and reuse it. Call `close()` on shutdown to stop its threads; it leaves running an `OkHttpClient` you passed in. For a non-blocking client, use `AsyncPlaidClient.builder()`, which takes the same options and returns a `CompletableFuture` from each call.

### Retries

Like the previous SDK, the new SDK does not retry failed requests by default. OkHttp itself still repeats a request once when the response is HTTP 408, or HTTP 503 with a `Retry-After: 0` header (unchanged from the previous SDK, which also uses OkHttp). To retry requests that fail with HTTP 408, 429, or any 5xx status, call `maxRetries` on the builder, which counts retries after the first attempt. Set it for one call with `RequestOptions.builder().maxRetries(2).build()`.

Before enabling retries for operations that move money, such as `/transfer/create` or `/payment_initiation/payment/create`, make sure a repeated request is safe. A request that failed with a 5xx error may already have succeeded.

### Timeouts and HTTP customization

The builder's `timeout`, 60 seconds by default, limits each attempt from connecting until the response body has been read. The previous SDK applied 60 seconds to connecting and to each read separately, so a slow response that kept sending data could take longer than 60 seconds. To set a timeout for one call, pass `RequestOptions.builder().timeout(30).build()` as the call's last argument.

To log requests, pass a `LogConfig` to `logging`. To customize other HTTP behavior, such as a proxy or TLS settings, use `addInterceptor` on the builder, or pass your own `OkHttpClient` with `httpClient`. A client you pass keeps its own timeouts unless you also call `timeout`, and the SDK does not retry requests sent through it, whatever `maxRetries` is set to. Settings made on the previous SDK's `getOkBuilder()` don't apply to the new SDK.

To send additional headers on every request, call `addHeader` on the builder. For one request, use `RequestOptions.builder().addHeader(name, value)`. `RequestOptions` can also set `clientId`, `secret`, and `version` for one call.

## Migrate calls one endpoint at a time

Replace each call to the previous SDK with the equivalent call to the new SDK. The following table summarizes the differences:

| Area               | Previous SDK                                    | New SDK                                                       |
| ------------------ | ----------------------------------------------- | ------------------------------------------------------------- |
| Client             | `PlaidApi` from `ApiClient.createService`       | `PlaidClient.builder()...build()`                             |
| Calls              | `plaidApi.accountsGet(request).execute()`       | `client.accounts().get(request)`                              |
| Responses          | Retrofit `Response`; check `isSuccessful()`     | The response model; failures throw                            |
| Requests           | `new AccountsGetRequest().accessToken(token)`   | `AccountsGetRequest.builder().accessToken(token).build()`     |
| Optional fields    | Getter returns `null`                           | Getter returns `Optional`                                     |
| Enums              | Java `enum`                                     | Class with constants; switch on `getEnumValue()`              |
| Errors             | `response.errorBody()`                          | `PlaidClientApiException` and subclasses                      |
| Downloads          | `ResponseBody`                                  | `InputStream`                                                 |
| Pagination         | Your own loop                                   | `SyncPagingIterable` on supported endpoints                   |
| Response headers   | Retrofit `Response`                             | `withRawResponse()`                                           |
| Asynchronous calls | `enqueue` with a `Callback`                     | `AsyncPlaidClient` returning `CompletableFuture`              |
| Retries            | None                                            | None unless you set `maxRetries`                              |
| JSON               | Gson                                            | Jackson                                                       |

**Previous SDK**

```java
AccountsGetRequest request = new AccountsGetRequest().accessToken(accessToken);
Response<AccountsGetResponse> response = plaidApi.accountsGet(request).execute();
if (response.isSuccessful()) {
  for (AccountBase account : response.body().getAccounts()) {
    System.out.println(account.getAccountId());
  }
}
```

**New SDK**

```java
import com.plaid.client.resources.accounts.requests.AccountsGetRequest;
import com.plaid.client.types.AccountBase;
import com.plaid.client.types.AccountsGetResponse;

AccountsGetResponse response = client.accounts().get(
    AccountsGetRequest.builder().accessToken(accessToken).build());
for (AccountBase account : response.getAccounts()) {
  System.out.println(account.getAccountId());
}
```

The previous SDK returned a response for every status, so code that checked `isSuccessful()` handled errors without an exception. The new SDK throws an unchecked exception instead, which the compiler doesn't require you to catch. See [Update error handling](#update-error-handling).

### Building requests

Request builders ask for required fields in order before they offer `build()`, so a missing required field is a compile error:

```java
import com.plaid.client.resources.link.requests.LinkTokenCreateRequest;
import com.plaid.client.types.CountryCode;
import com.plaid.client.types.LinkTokenCreateRequestUser;
import com.plaid.client.types.Products;

LinkTokenCreateResponse response = client.link().createToken(
    LinkTokenCreateRequest.builder()
        .clientName("My App")
        .language("en")
        .addCountryCodes(CountryCode.US)
        .user(LinkTokenCreateRequestUser.builder().clientUserId(userId).build())
        .products(Arrays.asList(Products.TRANSACTIONS))
        .build());
String linkToken = response.getLinkToken();
```

Models have no setters. To change one field of an existing request, use `builder().from(request)`, then set the field and call `build()`. `from` doesn't copy fields set to `Nullable.ofNull()`, so set those again. Don't reuse a builder after calling `build()`, because later calls change lists in requests it has already built.

### Getting an access token

Exchange the public token returned by Link before calling Item APIs:

```java
ItemPublicTokenExchangeResponse response = client.item().exchangePublicToken(
    ItemPublicTokenExchangeRequest.builder().publicToken(publicToken).build());
String accessToken = response.getAccessToken();
```

### Method names

Methods are usually grouped by the first part of the endpoint's path and named for the rest, such as `client.item().exchangePublicToken` for `/item/public_token/exchange` and `client.accounts().get` for `/accounts/get`. The SDK's `reference.md` lists every method with its request and return types.

Request types for an endpoint live in the product's `requests` package, such as `com.plaid.client.resources.accounts.requests.AccountsGetRequest`. Other models, including responses, live in `com.plaid.client.types`. Some model names, and the casing of acronyms in them, differ from the previous SDK's.

### Optional and nullable fields

Response fields that can be missing or `null` return `Optional`, and both cases return `Optional.empty()`:

```java
AccountBase account = response.getAccounts().get(0);
Double current = account.getBalances().getCurrent().orElse(null);
String mask = account.getMask().orElse("");
```

For nullable request fields, leaving a field unset and setting it to `null` send different requests. A builder method that takes `Nullable` sends an explicit `null` when you pass `Nullable.ofNull()`. Other unset fields are omitted from the request.

Passing `null` to a builder method for a required field throws a `NullPointerException` when you call it.

### Enums

Enums are classes with a constant for each value, such as `Products.TRANSACTIONS`. They can't be used directly in a `switch` statement, so switch on `getEnumValue()` instead, and handle `UNKNOWN`, which the SDK returns for values added to the API after your SDK version was released:

```java
switch (account.getType().getEnumValue()) {
  case DEPOSITORY:
    // ...
    break;
  case UNKNOWN:
  default:
    // A value added after this SDK version. toString() returns it.
    break;
}
```

To create a value from a string, use `Products.valueOf("transactions")`. It takes the API's value, not the constant's name, and returns an `UNKNOWN` value for a string it doesn't recognize instead of throwing. Replace the previous SDK's `fromValue` and `ENUM_UNKNOWN` with `valueOf` and `UNKNOWN`. Compare values with `equals`, not `==`, because unknown values are new instances.

### Default values

The previous SDK's request models filled in some fields that you did not set, such as `count: 100` on `TransactionsSyncRequest` and `days_requested: 90` on `TransactionsGetRequestOptions`. These values are the defaults listed for each field in the [API reference](https://plaid.com/docs/api/), which Plaid also applies when a field is omitted. The new SDK sends only the fields you set, so you do not need to set these values yourself.

### Numbers, dates, and timestamps

Optional number fields are `Optional<Double>` and `Optional<Integer>`. Required number and boolean fields are primitives, such as `int` for `getTotalTransactions()` and `boolean` for `getHasMore()`, so code that compared them with `null` no longer compiles. Dates are `LocalDate` and timestamps are `OffsetDateTime`, also as before. Send timestamps with a time zone offset.

### Status codes and headers

Calls no longer return the HTTP status of a successful response; an error's status is in the exception, as described in [Update error handling](#update-error-handling). To read a successful response's headers, call the method through `withRawResponse()`:

```java
PlaidClientHttpResponse<AccountsGetResponse> raw = client.accounts().withRawResponse().get(request);
AccountsGetResponse response = raw.body();
Map<String, List<String>> headers = raw.headers();
```

Header names in the map keep the case the server sent them in, which is lowercase over HTTP/2, so look them up without regard to case. Most responses also include `request_id` in the body, as `response.getRequestId()`.

### Downloads

Downloads return an `InputStream` instead of a Retrofit `ResponseBody`. The client's timeout includes reading the stream, so read it promptly, and close it when you are done:

```java
try (InputStream pdf = client.assetReport().getPdf(
    AssetReportPdfGetRequest.builder().assetReportToken(assetReportToken).build())) {
  Files.copy(pdf, Paths.get("asset-report.pdf"), StandardCopyOption.REPLACE_EXISTING);
}
```

### Asynchronous calls

Replace `enqueue` and `Callback` with `AsyncPlaidClient`, whose methods return a `CompletableFuture`:

```java
AsyncPlaidClient asyncClient = AsyncPlaidClient.builder()
    .environment(Environment.SANDBOX)
    .build();

asyncClient.item()
    .exchangePublicToken(ItemPublicTokenExchangeRequest.builder().publicToken(publicToken).build())
    .thenAccept(response -> save(response.getAccessToken()))
    .exceptionally(error -> {
      // error is a CompletionException; getCause() is the SDK exception.
      return null;
    });
```

### Webhooks

Webhook models live in `com.plaid.client.types`, such as `SyncUpdatesAvailableWebhook`. Decode them with the SDK's Jackson mapper rather than Gson:

```java
import com.plaid.client.core.ObjectMappers;

SyncUpdatesAvailableWebhook webhook =
    ObjectMappers.JSON_MAPPER.readValue(body, SyncUpdatesAvailableWebhook.class);
```

Read `webhook_type` and `webhook_code` first to choose the model. Verify webhook signatures against the original request body, because decoding the body and serializing it again can change the bytes.

## Update pagination logic

Paginated methods such as `transactions().get` and `transfer().list` return a `SyncPagingIterable` instead of the response model, so code that called `getTotalTransactions()` on the result no longer compiles. Check each method's return type in `reference.md`.

The call sends the first request and throws if it fails. Iterating over the result sends later requests as needed, and any of them can throw:

```java
SyncPagingIterable<Transaction> transactions = client.transactions().get(
    TransactionsGetRequest.builder()
        .accessToken(accessToken)
        .startDate(startDate)
        .endDate(endDate)
        .build());
for (Transaction transaction : transactions) {
  process(transaction);
}
```

To read full pages and their responses rather than individual items:

```java
SyncPage<Transaction> page = client.transactions().get(
    TransactionsGetRequest.builder()
        .accessToken(accessToken)
        .startDate(startDate)
        .endDate(endDate)
        .build());
int read = 0;
while (true) {
  process(page.getItems());
  read += page.getItems().size();
  TransactionsGetResponse response = page.<TransactionsGetResponse>getResponse().get();
  if (page.getItems().isEmpty() || read >= response.getTotalTransactions()) {
    break;
  }
  page = page.nextPage();
}
```

- `getResponse()` returns the page's full response, such as `TransactionsGetResponse` with `getTotalTransactions()`.
- Iteration stops when a page comes back empty, so iterating over every item sends one more request than there are pages of results. To avoid it, read pages and compare the number of items read with the response's total, as above.
- Iterating over a `SyncPagingIterable` a second time reuses the first page and requests the later pages again. If the results fit in memory, collect them into a list once with `streamItems()`.

### Sync transactions

`transactions().sync` returns `added`, `modified`, and `removed` lists rather than an iterable, so keep your cursor loop. Save the final cursor only after you have applied the complete update:

```java
String cursor = savedCursor;
List<Transaction> added = new ArrayList<>();
List<Transaction> modified = new ArrayList<>();
List<RemovedTransaction> removed = new ArrayList<>();
boolean hasMore = true;

while (hasMore) {
  TransactionsSyncResponse page = client.transactions().sync(
      TransactionsSyncRequest.builder().accessToken(accessToken).cursor(cursor).build());
  added.addAll(page.getAdded());
  modified.addAll(page.getModified());
  removed.addAll(page.getRemoved());
  cursor = page.getNextCursor();
  hasMore = page.getHasMore();
}

// Apply added, modified, and removed, then save cursor.
```

If the API returns `TRANSACTIONS_SYNC_MUTATION_DURING_PAGINATION`, discard the partial update and restart from the cursor you saved before the loop.

## Update error handling

Replace checks of `response.isSuccessful()` and `response.errorBody()` with `catch` clauses. An API error exposes the HTTP status as `statusCode()`, the parsed Plaid error as `body()`, and the response headers as `headers()`:

```java
try {
  AccountsGetResponse response = client.accounts().get(request);
} catch (BadRequestError e) {
  e.body().ifPresent(error -> {
    if ("ITEM_LOGIN_REQUIRED".equals(error.getErrorCode())) {
      // Start your Link update mode flow.
    }
  });
  throw e;
} catch (PlaidClientApiException e) {
  int status = e.statusCode();
  throw e;
} catch (PlaidClientException e) {
  // A network error, a timeout, or a response the SDK couldn't read.
  // The request may have reached Plaid.
  throw e;
}
```

| Status    | Error class            |
| --------- | ---------------------- |
| 400       | `BadRequestError`      |
| 401       | `UnauthorizedError`    |
| 429       | `TooManyRequestsError` |
| Other 4xx | `ClientRequestError`   |
| 500       | `InternalServerError`  |
| Other 5xx | `ServerError`          |

The error classes are in `com.plaid.client.errors` and extend `com.plaid.client.core.PlaidClientApiException`, which extends `PlaidClientException`. They don't extend each other, so `catch (ServerError e)` doesn't catch a 500. Catch `PlaidClientApiException` and check `statusCode()` to handle a range of statuses.

- On the classes in the table, `body()` returns `Optional<PlaidError>`. If an error response can't be decoded as a Plaid error, the SDK throws `PlaidClientApiException` itself, whose `body()` returns the decoded JSON or the raw text.
- The request ID is in the error body, as `error.getRequestId()`, which returns an `Optional`.
- Header names in `headers()` keep the case the server sent them in, so look them up without regard to case.
- All SDK exceptions are unchecked.

## Remove the legacy package

After you have migrated every call, remove the `com.plaid.client.legacy` imports and the `ApiClient` setup.

## Getting help

For help with the Java SDK, open an issue in the [Plaid Java SDK repository](https://github.com/plaid/plaid-java/issues) and include the SDK version, endpoint, and request ID.
