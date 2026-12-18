# Reference
## AssetReport
<details><summary><code>client.assetReport.create(request) -> AssetReportCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/asset_report/create` endpoint initiates the process of creating an Asset Report, which can then be retrieved by passing the `asset_report_token` return value to the `/asset_report/get` or `/asset_report/pdf/get` endpoints.

The Asset Report takes some time to be created and is not available immediately after calling `/asset_report/create`. The exact amount of time to create the report will vary depending on how many days of history are requested and will typically range from a few seconds to about one minute. When the Asset Report is ready to be retrieved using `/asset_report/get` or `/asset_report/pdf/get`, Plaid will fire a `PRODUCT_READY` webhook. For full details of the webhook schema, see [Asset Report webhooks](https://plaid.com/docs/api/products/assets/#webhooks).

The `/asset_report/create` endpoint creates an Asset Report at a moment in time. Asset Reports are immutable. To get an updated Asset Report, use the `/asset_report/refresh` endpoint.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.assetReport().create(
    AssetReportCreateRequest
        .builder()
        .daysRequested(1)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessTokens:** `Optional<List<String>>` — An array of access tokens corresponding to the Items that will be included in the report. The `assets` product must have been initialized for the Items during Link; the Assets product cannot be added after initialization.
    
</dd>
</dl>

<dl>
<dd>

**daysRequested:** `Integer` 

The maximum integer number of days of history to include in the Asset Report. If using Fannie Mae Day 1 Certainty, `days_requested` must be at least 61 for new originations or at least 31 for refinancings.

An Asset Report requested with "Additional History" (that is, with more than 61 days of transaction history) will incur an Additional History fee.
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<AssetReportCreateRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.assetReport.get(request) -> AssetReportGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/asset_report/get` endpoint retrieves the Asset Report in JSON format. Before calling `/asset_report/get`, you must first create the Asset Report using `/asset_report/create` (or filter an Asset Report using `/asset_report/filter`) and then wait for the [`PRODUCT_READY`](https://plaid.com/docs/api/products/assets/#product_ready) webhook to fire, indicating that the Report is ready to be retrieved.

By default, an Asset Report includes transaction descriptions as returned by the bank, as opposed to parsed and categorized by Plaid. You can also receive cleaned and categorized transactions, as well as additional insights like merchant name or location information. We call this an Asset Report with Insights. An Asset Report with Insights provides transaction category, location, and merchant information in addition to the transaction strings provided in a standard Asset Report. To retrieve an Asset Report with Insights, call the `/asset_report/get` endpoint with `include_insights` set to `true`.

For latency-sensitive applications, you can optionally call `/asset_report/create` with `options.add_ons` set to `["fast_assets"]`. This will cause Plaid to create two versions of the Asset Report: one with only current and available balance and identity information, and then later on the complete Asset Report. You will receive separate webhooks for each version of the Asset Report.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.assetReport().get(
    AssetReportGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**assetReportToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userToken:** `Optional<String>` — The user token associated with the User for which to create an asset report for. The latest asset report associated with the User will be returned
    
</dd>
</dl>

<dl>
<dd>

**includeInsights:** `Optional<Boolean>` — If `true`, retrieves the Asset Report with Insights.
    
</dd>
</dl>

<dl>
<dd>

**fastReport:** `Optional<Boolean>` — If `true`, retrieves the Fast Asset Report. If `false`, retrieves the Full Asset Report. To set this field to `true`, you must call `/asset_report/create` with `options.add_ons` set to `["fast_assets"]`.
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<AssetReportGetRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.assetReport.getPdf(request) -> InputStream</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/asset_report/pdf/get` endpoint retrieves the Asset Report in PDF format. Before calling `/asset_report/pdf/get`, you must first create the Asset Report using `/asset_report/create` (or filter an Asset Report using `/asset_report/filter`) and then wait for the [`PRODUCT_READY`](https://plaid.com/docs/api/products/assets/#product_ready) webhook to fire, indicating that the Report is ready to be retrieved.

The response to `/asset_report/pdf/get` is the PDF binary data. The `request_id`  is returned in the `Plaid-Request-ID` header.

[View a sample PDF Asset Report](https://plaid.com/documents/sample-asset-report.pdf).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.assetReport().getPdf(
    AssetReportPdfGetRequest
        .builder()
        .assetReportToken("asset_report_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**assetReportToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<AssetReportPdfGetRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.assetReport.refresh(request) -> AssetReportRefreshResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

An Asset Report is an immutable snapshot of a user's assets. In order to "refresh" an Asset Report you created previously, you can use the `/asset_report/refresh` endpoint to create a new Asset Report based on the old one, but with the most recent data available.

The new Asset Report will contain the same Items as the original Report, as well as the same filters applied by any call to `/asset_report/filter`. By default, the new Asset Report will also use the same parameters you submitted with your original `/asset_report/create` request, but the original `days_requested` value and the values of any parameters in the `options` object can be overridden with new values. To change these arguments, simply supply new values for them in your request to `/asset_report/refresh`. Submit an empty string ("") for any previously-populated fields you would like set as empty. You can't clear `options.user.ssn`.

Note: Asset Report refresh is not supported in Canada.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.assetReport().refresh(
    AssetReportRefreshRequest
        .builder()
        .assetReportToken("asset_report_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**assetReportToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**daysRequested:** `Optional<Integer>` — The maximum number of days of history to include in the Asset Report. Must be an integer. If not specified, the value from the original call to `/asset_report/create` will be used.
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<AssetReportRefreshRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.assetReport.filter(request) -> AssetReportFilterResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

By default, an Asset Report will contain all of the accounts on a given Item. In some cases, you may not want the Asset Report to contain all accounts. For example, you might have the end user choose which accounts are relevant in Link using the Account Select view, which you can enable in the dashboard. Or, you might always exclude certain account types or subtypes, which you can identify by using the `/accounts/get` endpoint. To narrow an Asset Report to only a subset of accounts, use the `/asset_report/filter` endpoint.

To exclude certain Accounts from an Asset Report, first use the `/asset_report/create` endpoint to create the report, then send the `asset_report_token` along with a list of `account_ids` to exclude to the `/asset_report/filter` endpoint, to create a new Asset Report which contains only a subset of the original Asset Report's data.

Because Asset Reports are immutable, calling `/asset_report/filter` does not alter the original Asset Report in any way; rather, `/asset_report/filter` creates a new Asset Report with a new token and id. Asset Reports created via `/asset_report/filter` do not contain new Asset data, and are not billed.

Plaid will fire a [`PRODUCT_READY`](https://plaid.com/docs/api/products/assets/#product_ready) webhook once generation of the filtered Asset Report has completed.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.assetReport().filter(
    AssetReportFilterRequest
        .builder()
        .assetReportToken("asset_report_token")
        .accountIdsToExclude(
            Arrays.asList("account_ids_to_exclude")
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**assetReportToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**accountIdsToExclude:** `List<String>` — The accounts to exclude from the Asset Report, identified by `account_id`.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.assetReport.remove(request) -> AssetReportRemoveResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/item/remove` endpoint allows you to invalidate an `access_token`, meaning you will not be able to create new Asset Reports with it. Removing an Item does not affect any Asset Reports or Audit Copies you have already created, which will remain accessible until you remove them specifically.

The `/asset_report/remove` endpoint allows you to remove access to an Asset Report. Removing an Asset Report invalidates its `asset_report_token`, meaning you will no longer be able to use it to access Report data or create new Audit Copies. Removing an Asset Report does not affect the underlying Items, but does invalidate any `audit_copy_tokens` associated with the Asset Report.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.assetReport().remove(
    AssetReportRemoveRequest
        .builder()
        .assetReportToken("asset_report_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**assetReportToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.assetReport.createAuditCopy(request) -> AssetReportAuditCopyCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Plaid can provide an Audit Copy of any Asset Report directly to a participating third party on your behalf. For example, Plaid can supply an Audit Copy directly to the GSEs on your behalf if you participate in Fannie Mae's Day 1 Certainty™ program or utilize Freddie Mac's Loan Product Advisor® (LPA®) Asset and Income Modeler (AIM). An Audit Copy contains the same underlying data as the Asset Report.

To grant access to an Audit Copy, use the `/asset_report/audit_copy/create` endpoint to create an `audit_copy_token` and then pass that token to the third party who needs access. Each third party has its own `auditor_id`, for example `fannie_mae`. You'll need to create a separate Audit Copy for each third party to whom you want to grant access to the Report.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.assetReport().createAuditCopy(
    AssetReportAuditCopyCreateRequest
        .builder()
        .assetReportToken("asset_report_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**assetReportToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**auditorId:** `Optional<String>` — The `auditor_id` of the third party with whom you would like to share the Asset Report. If omitted, the Audit Copy is shared with both Fannie Mae and Freddie Mac.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.assetReport.getAuditCopy(request) -> AssetReportGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/asset_report/audit_copy/get` allows auditors to get a copy of an Asset Report that was previously shared via the `/asset_report/audit_copy/create` endpoint.  The caller of `/asset_report/audit_copy/create` must provide the `audit_copy_token` to the auditor.  This token can then be used to call `/asset_report/audit_copy/get`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.assetReport().getAuditCopy(
    AssetReportAuditCopyGetRequest
        .builder()
        .auditCopyToken("audit_copy_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**auditCopyToken:** `String` — The `audit_copy_token` granting access to the Audit Copy you would like to get.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.assetReport.getAuditCopyPdf(request) -> InputStream</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/asset_report/audit_copy/pdf/get` endpoint retrieves an Asset Report Audit Copy in PDF format. The caller must provide the `audit_copy_token` that was shared via the `/asset_report/audit_copy/create` endpoint.

The response to `/asset_report/audit_copy/pdf/get` is the PDF binary data. The `request_id` is returned in the `Plaid-Request-ID` header.

[View a sample PDF Asset Report](https://plaid.com/documents/sample-asset-report.pdf).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.assetReport().getAuditCopyPdf(
    AssetReportAuditCopyPdfGetRequest
        .builder()
        .auditCopyToken("audit_copy_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**auditCopyToken:** `String` — The `audit_copy_token` granting access to the Audit Copy you would like to get as a PDF.
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<AssetReportPdfGetRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.assetReport.removeAuditCopy(request) -> AssetReportAuditCopyRemoveResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/asset_report/audit_copy/remove` endpoint allows you to remove an Audit Copy. Removing an Audit Copy invalidates the `audit_copy_token` associated with it, meaning both you and any third parties holding the token will no longer be able to use it to access Report data. Items associated with the Asset Report, the Asset Report itself and other Audit Copies of it are not affected and will remain accessible after removing the given Audit Copy.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.assetReport().removeAuditCopy(
    AssetReportAuditCopyRemoveRequest
        .builder()
        .auditCopyToken("audit_copy_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**auditCopyToken:** `String` — The `audit_copy_token` granting access to the Audit Copy you would like to revoke.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## MonitoringInsights
<details><summary><code>client.monitoringInsights.subscribe(request) -> CraMonitoringInsightsSubscribeResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

This endpoint allows you to subscribe to insights for a user's linked CRA Item, which are updated between one and four times per day (best-effort). Only one Item per user may be subscribed. This endpoint is part of the legacy Cash Flow Updates product and is available only to integrations already using it; other integrations should use `/cra/servicing/subscription/create` instead.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.monitoringInsights().subscribe(
    CraMonitoringInsightsSubscribeRequest
        .builder()
        .webhook("webhook")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**itemId:** `Optional<String>` — The Item ID to subscribe for Cash Flow Updates.
    
</dd>
</dl>

<dl>
<dd>

**webhook:** `String` — URL to which Plaid will send Cash Flow Updates webhooks, for example when the requested Cash Flow Updates report is ready.
    
</dd>
</dl>

<dl>
<dd>

**incomeCategories:** `Optional<List<CreditBankIncomeCategory>>` — Income categories to include in Cash Flow Updates. If empty or `null`, this field will default to including all possible categories.
    
</dd>
</dl>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.monitoringInsights.unsubscribe(request) -> CraMonitoringInsightsUnsubscribeResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

This endpoint allows you to remove a subscription created by `/cra/monitoring_insights/subscribe`. This endpoint is part of the legacy Cash Flow Updates product and is available only to integrations already using it; other integrations should use `/cra/servicing/subscription/delete` instead.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.monitoringInsights().unsubscribe(
    CraMonitoringInsightsUnsubscribeRequest
        .builder()
        .subscriptionId("subscription_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**subscriptionId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.monitoringInsights.get(request) -> CraMonitoringInsightsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

This endpoint allows you to retrieve a Cash Flow Updates report by passing in the `user_id` referred to in the webhook you received. This endpoint is part of the legacy Cash Flow Updates product and is available only to integrations already using it. CRA Servicing has no direct equivalent; other integrations should handle the `CRA_REPORT_UPDATED` webhook and pass its `report_id` to the relevant product `/get` endpoint, such as `/cra/check_report/base_report/get`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.monitoringInsights().get(
    CraMonitoringInsightsGetRequest
        .builder()
        .consumerReportPermissiblePurpose(MonitoringConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**consumerReportPermissiblePurpose:** `MonitoringConsumerReportPermissiblePurpose` 
    
</dd>
</dl>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Credit
<details><summary><code>client.credit.updateAuditCopyToken(request) -> CreditAuditCopyTokenUpdateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/credit/audit_copy_token/update` endpoint updates an existing Audit Copy Token by adding the report tokens in the `report_tokens` field to the `audit_copy_token`. If the Audit Copy Token already contains a report of a certain type, it will be replaced with the token provided in the `report_tokens` field.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credit().updateAuditCopyToken(
    CreditAuditCopyTokenUpdateRequest
        .builder()
        .auditCopyToken("audit_copy_token")
        .reportTokens(
            Arrays.asList("report_tokens")
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**auditCopyToken:** `String` — The `audit_copy_token` you would like to update.
    
</dd>
</dl>

<dl>
<dd>

**reportTokens:** `List<String>` — Asset Report tokens used to update the specified Audit Copy Token. You can provide at most one standard (VOA) Asset Report token and one VOE Asset Report token.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.credit.getSessions(request) -> CreditSessionsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

This endpoint can be used for your end users after they complete the Link flow. This endpoint returns a list of Link sessions that your user completed, where each session includes the results from the Link flow.

These results include details about the Item that was created and some product related metadata (showing, for example, whether the user finished the bank income verification step).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credit().getSessions(
    CreditSessionsGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.credit.createAuditCopyToken(request) -> CreditAuditCopyTokenCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Plaid can create an Audit Copy token of an Asset Report to share with a participating Government-Sponsored Enterprise (GSE) if you participate in Fannie Mae's Day 1 Certainty™ program or utilize Freddie Mac's Loan Product Advisor® (LPA®) Asset and Income Modeler (AIM). An Audit Copy token contains the same underlying data as the Asset Report.

Use the `/credit/audit_copy_token/create` endpoint to create an `audit_copy_token` and then pass that token to the GSE who needs access.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credit().createAuditCopyToken(
    CreditAuditCopyTokenCreateRequest
        .builder()
        .reportTokens(
            Arrays.asList("report_tokens")
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**reportTokens:** `List<String>` — List of report tokens; can include at most one VOA/standard Asset Report tokens and one VOE Asset Report Token.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.credit.removeAuditCopyToken(request) -> CreditAuditCopyTokenRemoveResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/credit/audit_copy_token/remove` endpoint allows you to remove an Audit Copy. Removing an Audit Copy invalidates the `audit_copy_token` associated with it, meaning both you and any third parties holding the token will no longer be able to use it to access Report data. Items associated with the Report data and other Audit Copies of it are not affected and will remain accessible after removing the given Audit Copy.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credit().removeAuditCopyToken(
    CreditAuditCopyTokenRemoveRequest
        .builder()
        .auditCopyToken("audit_copy_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**auditCopyToken:** `String` — The `audit_copy_token` granting access to the Audit Copy you would like to revoke.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.credit.getAssetReportFreddieMac(request) -> AssetReportFreddieGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/credit/asset_report/freddie_mac/get` endpoint retrieves the Asset Report in Freddie Mac's JSON format.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credit().getAssetReportFreddieMac(
    AssetReportFreddieGetRequest
        .builder()
        .auditCopyToken("audit_copy_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**auditCopyToken:** `String` — A token that can be shared with a third party auditor to allow them to obtain access to the Asset Report. This token should be stored securely.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.credit.getFreddieMacReports(request) -> CreditFreddieMacReportsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/credit/freddie_mac/reports/get` endpoint retrieves the Verification of Assets and Verification of Employment reports.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credit().getFreddieMacReports(
    CreditFreddieMacReportsGetRequest
        .builder()
        .auditCopyToken("audit_copy_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**auditCopyToken:** `String` — A token that can be shared with a third party auditor to allow them to obtain access to the Asset Report. This token should be stored securely.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.credit.getBankEmployment(request) -> CreditBankEmploymentGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/beta/credit/v1/bank_employment/get` returns the employment report(s) derived from bank transaction data for a specified user.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credit().getBankEmployment(
    CreditBankEmploymentGetRequest
        .builder()
        .userToken("user_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.credit.getBankIncome(request) -> CreditBankIncomeGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/credit/bank_income/get` returns the bank income report(s) for a specified user. A single report corresponds to all institutions linked in a single Link session. To include multiple institutions in a single report, use [Multi-Item Link](https://plaid.com/docs/link/multi-item-link). To return older reports, use the `options.count` field.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credit().getBankIncome(
    CreditBankIncomeGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<CreditBankIncomeGetRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.credit.getBankIncomePdf(request) -> InputStream</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/credit/bank_income/pdf/get` returns the most recent bank income report for a specified user in PDF format.  A single report corresponds to all institutions linked in a single Link session. To include multiple institutions in a single report, use [Multi-Item Link](https://plaid.com/docs/link/multi-item-link).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credit().getBankIncomePdf(
    CreditBankIncomePdfGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.credit.refreshBankIncome(request) -> CreditBankIncomeRefreshResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/credit/bank_income/refresh` is deprecated. The backend implementation was removed (returns an `Unimplemented` error at runtime), and the endpoint is no longer part of the documented API surface. To refresh Bank Income data for an existing user, send the user through Link's update mode so they can confirm their income sources. For a fully backend refresh, migrate to CRA Income Insights and call `/cra/check_report/create`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credit().refreshBankIncome(
    CreditBankIncomeRefreshRequest
        .builder()
        .userToken("user_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<CreditBankIncomeRefreshRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.credit.updateBankIncomeWebhook(request) -> CreditBankIncomeWebhookUpdateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/credit/bank_income/webhook/update` is deprecated and no longer available; requests return an `INVALID_REQUEST` error with code `NOT_FOUND`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credit().updateBankIncomeWebhook(
    CreditBankIncomeWebhookUpdateRequest
        .builder()
        .userToken("user_token")
        .enableWebhooks(true)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**enableWebhooks:** `Boolean` — Whether the user should be enabled for proactive webhook notifications when their income changes
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.credit.updatePayrollIncomeParsingConfig(request) -> CreditPayrollIncomeParsingConfigUpdateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/credit/payroll_income/parsing_config/update` updates the parsing configuration for a document income verification.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credit().updatePayrollIncomeParsingConfig(
    CreditPayrollIncomeParsingConfigUpdateRequest
        .builder()
        .parsingConfig(
            Arrays.asList(IncomeVerificationDocParsingConfig.OCR)
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**itemId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**parsingConfig:** `List<IncomeVerificationDocParsingConfig>` — The types of analysis to enable for the document income verification session
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.credit.getBankStatementsUploads(request) -> CreditBankStatementsUploadsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/credit/bank_statements/uploads/get` returns parsed data from bank statements uploaded by users as part of the Document Income flow. If your account is not enabled for Document Parsing, contact your account manager to request access.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credit().getBankStatementsUploads(
    CreditBankStatementsUploadsGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<CreditBankStatementsUploadsGetRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.credit.getPayrollIncome(request) -> CreditPayrollIncomeGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

This endpoint gets payroll income information for a specific user, either as a result of the user connecting to their payroll provider or uploading a pay related document.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credit().getPayrollIncome(
    CreditPayrollIncomeGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<CreditPayrollIncomeGetRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.credit.getPayrollIncomeRiskSignals(request) -> CreditPayrollIncomeRiskSignalsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/credit/payroll_income/risk_signals/get` can be used as part of the Document Income flow to assess a user-uploaded document for signs of potential fraud or tampering. It returns a risk score for each uploaded document that indicates the likelihood of the document being fraudulent, in addition to details on the individual risk signals contributing to the score.

To trigger risk signal generation for an Item, call `/link/token/create` with `parsing_config` set to include `risk_signals`, or call `/credit/payroll_income/parsing_config/update`. Once risk signal generation has been triggered, `/credit/payroll_income/risk_signals/get` can be called at any time after the `INCOME_VERIFICATION_RISK_SIGNALS` webhook has been fired.

`/credit/payroll_income/risk_signals/get` is offered as an add-on to Document Income and is billed separately. To request access to this endpoint, submit a product access request or contact your Plaid account manager.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credit().getPayrollIncomeRiskSignals(
    CreditPayrollIncomeRiskSignalsGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.credit.precheckPayrollIncome(request) -> CreditPayrollIncomePrecheckResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/credit/payroll_income/precheck` is an optional endpoint that can be called before initializing a Link session for income verification. It evaluates whether a given user is supportable by digital income verification. If the user is eligible for digital verification, that information will be associated with the user token, and in this way will generate a Link UI optimized for the end user and their specific employer. If the user cannot be confirmed as eligible, the user can still use the income verification flow, but they may be required to manually upload a paystub to verify their income.

While all request fields are optional, providing `employer` data will increase the chance of receiving a useful result.

When testing in Sandbox, you can control the results by providing special test values in the `access_tokens` field. `access_good` and `access_bad` will result in `HIGH` and `LOW` confidence values, respectively. Any other valid Sandbox access token will result in `UNKNOWN` confidence; other strings return an `INVALID_ACCESS_TOKEN` error.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credit().precheckPayrollIncome(
    CreditPayrollIncomePrecheckRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**accessTokens:** `Optional<List<String>>` — An array of access tokens corresponding to Items belonging to the user whose eligibility is being checked. Note that if the Items specified here are not already initialized with `transactions`, providing them in this field will cause these Items to be initialized with (and billed for) the Transactions product.
    
</dd>
</dl>

<dl>
<dd>

**employer:** `Optional<IncomeVerificationPrecheckEmployer>` 
    
</dd>
</dl>

<dl>
<dd>

**usMilitaryInfo:** `Optional<IncomeVerificationPrecheckMilitaryInfo>` 
    
</dd>
</dl>

<dl>
<dd>

**payrollInstitution:** `Optional<IncomeVerificationPrecheckPayrollInstitution>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.credit.getEmployment(request) -> CreditEmploymentGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/credit/employment/get` returns a list of items with employment information from a user's payroll provider that was verified by an end user.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credit().getEmployment(
    CreditEmploymentGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.credit.refreshPayrollIncome(request) -> CreditPayrollIncomeRefreshResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/credit/payroll_income/refresh` refreshes a given digital payroll income verification.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credit().refreshPayrollIncome(
    CreditPayrollIncomeRefreshRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<CreditPayrollIncomeRefreshRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.credit.createRelay(request) -> CreditRelayCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Plaid can share an Asset Report directly with a participating third party on your behalf. The shared Asset Report is the exact same Asset Report originally created in `/asset_report/create`.

To grant a third party access to an Asset Report, use the `/credit/relay/create` endpoint to create a `relay_token` and then pass that token to your third party. Each third party has its own `secondary_client_id`; for example, `ce5bd328dcd34123456`. You'll need to create a separate `relay_token` for each third party that needs access to the report on your behalf.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credit().createRelay(
    CreditRelayCreateRequest
        .builder()
        .secondaryClientId("secondary_client_id")
        .reportTokens(
            Arrays.asList("report_tokens")
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**reportTokens:** `List<String>` — List of report token strings, with at most one token of each report type. Currently only Asset Report token is supported.
    
</dd>
</dl>

<dl>
<dd>

**secondaryClientId:** `String` — The `secondary_client_id` is the client id of the third party with whom you would like to share the relay token.
    
</dd>
</dl>

<dl>
<dd>

**webhook:** `Optional<String>` — URL to which Plaid will send webhooks when the Secondary Client successfully retrieves an Asset Report by calling `/credit/relay/get`.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.credit.getRelay(request) -> AssetReportGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/credit/relay/get` allows third parties to receive a report that was shared with them, using a `relay_token` that was created by the report owner.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credit().getRelay(
    CreditRelayGetRequest
        .builder()
        .relayToken("relay_token")
        .reportType(ReportType.ASSET)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**relayToken:** `String` — The `relay_token` granting access to the report you would like to get.
    
</dd>
</dl>

<dl>
<dd>

**reportType:** `ReportType` 
    
</dd>
</dl>

<dl>
<dd>

**includeInsights:** `Optional<Boolean>` — `true` if you would like to retrieve the Asset Report with Insights, `false` otherwise. This field defaults to `false` if omitted.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.credit.getRelayPdf(request) -> InputStream</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/credit/relay/pdf/get` allows third parties to receive a PDF report that was shared with them, using a `relay_token` that was created by the report owner.

The `/credit/relay/pdf/get` endpoint retrieves the Asset Report in PDF format. Before calling `/credit/relay/pdf/get`, you must first create the Asset Report using `/credit/relay/create` and then wait for the [`PRODUCT_READY`](https://plaid.com/docs/api/products/assets/#product_ready) webhook to fire, indicating that the Report is ready to be retrieved.

The response to `/credit/relay/pdf/get` is the PDF binary data. The `request_id` is returned in the `Plaid-Request-ID` header.

[View a sample PDF Asset Report](https://plaid.com/documents/sample-asset-report.pdf).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credit().getRelayPdf(
    CreditRelayPdfGetRequest
        .builder()
        .relayToken("relay_token")
        .reportType(ReportType.ASSET)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**relayToken:** `String` — The `relay_token` granting access to the report you would like to get.
    
</dd>
</dl>

<dl>
<dd>

**reportType:** `ReportType` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.credit.refreshRelay(request) -> CreditRelayRefreshResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/credit/relay/refresh` endpoint allows third parties to refresh a report that was relayed to them, using a `relay_token` that was created by the report owner. A new report will be created with the original report parameters, but with the most recent data available based on the `days_requested` value of the original report.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credit().refreshRelay(
    CreditRelayRefreshRequest
        .builder()
        .relayToken("relay_token")
        .reportType(ReportType.ASSET)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**relayToken:** `String` — The `relay_token` granting access to the report you would like to refresh.
    
</dd>
</dl>

<dl>
<dd>

**reportType:** `ReportType` 
    
</dd>
</dl>

<dl>
<dd>

**webhook:** `Optional<String>` — The URL registered to receive webhooks when the report of a relay token has been refreshed.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.credit.removeRelay(request) -> CreditRelayRemoveResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/credit/relay/remove` endpoint allows you to invalidate a `relay_token`. The third party holding the token will no longer be able to access or refresh the reports which the `relay_token` gives access to. The original report, associated Items, and other relay tokens that provide access to the same report are not affected and will remain accessible after removing the given `relay_token`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credit().removeRelay(
    CreditRelayRemoveRequest
        .builder()
        .relayToken("relay_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**relayToken:** `String` — The `relay_token` you would like to revoke.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## CheckReport
<details><summary><code>client.checkReport.getIncomeInsights(request) -> CraCheckReportIncomeInsightsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

This endpoint allows you to retrieve the Income Insights report for your user. You should call this endpoint after you've received a `CHECK_REPORT_READY` or a `USER_CHECK_REPORT_READY` webhook, either after the Link session for the user or after calling `/cra/check_report/create`. If the most recent consumer report for the user doesn't have sufficient data to generate the report, or the consumer report has expired, you will receive an error indicating that you should create a new consumer report by calling `/cra/check_report/create`.

NOTE: The following schema was updated in April 2026 to reflect the response when the provided version is "II2". Please see [this document](https://docs.google.com/document/d/1kQkQ7FOgFaC4n-sUGUk74hoXZNY_L_nJeCuMe7Keip4/edit?tab=t.0#heading=h.rudamzinus2i) for guidance on migrating to II2 if you are currently using the II1 version, and [this section](https://docs.google.com/document/d/1kQkQ7FOgFaC4n-sUGUk74hoXZNY_L_nJeCuMe7Keip4/edit?tab=t.0#bookmark=id.tdcc2wpk0h60) for an example II1 response along with its [documentation](https://docs.google.com/document/d/1kQkQ7FOgFaC4n-sUGUk74hoXZNY_L_nJeCuMe7Keip4/edit?tab=t.36c85n2ircqk#heading=h.79dwr5c1iszl).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.checkReport().getIncomeInsights(
    CraCheckReportIncomeInsightsGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**thirdPartyUserToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<CraCheckReportIncomeInsightsGetOptions>` 
    
</dd>
</dl>

<dl>
<dd>

**reportId:** `Optional<String>` — The CRA report token (formatted `cra-report-<env>-<uuid>`) identifying a specific consumer report. When provided alongside `consumer_report_permissible_purpose`, pins retrieval to that report and stamps its permissible purpose. If omitted, the most recently generated report for the user is returned.
    
</dd>
</dl>

<dl>
<dd>

**consumerReportPermissiblePurpose:** `Optional<CraCheckReportPermissiblePurpose>` — The permissible purpose under which the consumer report is being retrieved.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.checkReport.getBaseReport(request) -> CraCheckReportBaseReportGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

This endpoint allows you to retrieve the Base Report for your user, allowing you to receive comprehensive bank account and cash flow data. You should call this endpoint after you've received a `CHECK_REPORT_READY` or a `USER_CHECK_REPORT_READY` webhook, either after the Link session for the user or after calling `/cra/check_report/create`. If the most recent consumer report for the user doesn't have sufficient data to generate the base report, or the consumer report has expired, you will receive an error indicating that you should create a new consumer report by calling `/cra/check_report/create`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.checkReport().getBaseReport(
    CraCheckReportBaseReportGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**thirdPartyUserToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**itemIds:** `Optional<List<String>>` — The Item IDs to include in the Base Report. If not provided, all Items associated with the user will be included.
    
</dd>
</dl>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userTier:** `Optional<CraUserTier>` 
    
</dd>
</dl>

<dl>
<dd>

**reportId:** `Optional<String>` — The CRA report token (formatted `cra-report-<env>-<uuid>`) identifying a specific consumer report. When provided alongside `consumer_report_permissible_purpose`, pins retrieval to that report and stamps its permissible purpose. If omitted, the most recently generated report for the user is returned.
    
</dd>
</dl>

<dl>
<dd>

**consumerReportPermissiblePurpose:** `Optional<CraCheckReportPermissiblePurpose>` — The permissible purpose under which the consumer report is being retrieved.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.checkReport.getPdf(request) -> InputStream</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/cra/check_report/pdf/get` retrieves the most recent Consumer Report in PDF format. The most recent Base Report for the user is always included. Use the `add_ons` field to also include the most recent Income Insights, Partner Insights or LendScore report in the PDF.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.checkReport().getPdf(
    CraCheckReportPdfGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**thirdPartyUserToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**addOns:** `Optional<List<CraPdfAddOns>>` — Use this field to include the most recent Income Insights, Partner Insights, or LendScore report in the PDF.
    
</dd>
</dl>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.checkReport.create(request) -> CraCheckReportCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use `/cra/check_report/create` to refresh data in an existing report. A Consumer Report will last for 24 hours before expiring; you should call any `/get` endpoints on the report before it expires. If a report expires, you can call `/cra/check_report/create` again to re-generate it and refresh the data in the report. The report is generated from all Items associated with the user, excluding [duplicate Items](https://plaid.com/docs/check/add-to-app-legacy/#duplicate-items) and Items that cannot supply data.

Each call to `/cra/check_report/create` creates a new, independent report. `/get` endpoints will retrieve the most recently created report for the requested user.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.checkReport().create(
    CraCheckReportCreateRequest
        .builder()
        .webhook("webhook")
        .daysRequested(1)
        .consumerReportPermissiblePurpose(ConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**webhook:** `String` — The destination URL to which webhooks will be sent. When the request uses a delegated OAuth2 access token, the webhooks for this report go to the URL the partner provides here.
    
</dd>
</dl>

<dl>
<dd>

**daysRequested:** `Integer` — The number of days of data to request for the report. Maximum is 731.
    
</dd>
</dl>

<dl>
<dd>

**daysRequired:** `Optional<Integer>` — The minimum number of days of data required for the report to be successfully generated.
    
</dd>
</dl>

<dl>
<dd>

**clientReportId:** `Optional<String>` — Client-generated identifier, which can be used by lenders to track loan applications.
    
</dd>
</dl>

<dl>
<dd>

**products:** `Optional<List<Products>>` — Specifies a list of products to generate when creating the report (in addition to the Base Report, which is always generated except for requests for only `cra_network_insights` or for FICO-only Partner Insights). These products will be made available before a success webhook is sent. Note that specifying `cra_partner_insights` in this field will trigger a billable event. Other products are not billed until the respective reports are retrieved via their product-specific `/get` endpoints.
    
</dd>
</dl>

<dl>
<dd>

**baseReport:** `Optional<CraCheckReportCreateBaseReportOptions>` 
    
</dd>
</dl>

<dl>
<dd>

**cashflowInsights:** `Optional<CraCheckReportCreateCashflowInsightsOptions>` 
    
</dd>
</dl>

<dl>
<dd>

**partnerInsights:** `Optional<CraCheckReportCreatePartnerInsightsOptions>` 
    
</dd>
</dl>

<dl>
<dd>

**lendScore:** `Optional<CraCheckReportCreateLendScoreOptions>` 
    
</dd>
</dl>

<dl>
<dd>

**networkInsights:** `Optional<CraCheckReportCreateNetworkInsightsOptions>` 
    
</dd>
</dl>

<dl>
<dd>

**includeInvestments:** `Optional<Boolean>` — Indicates that investment data should be extracted from the linked account(s).
    
</dd>
</dl>

<dl>
<dd>

**incomeInsights:** `Optional<CraCheckReportCreateIncomeInsightsOptions>` 
    
</dd>
</dl>

<dl>
<dd>

**consumerReportPermissiblePurpose:** `ConsumerReportPermissiblePurpose` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.checkReport.getPartnerInsights(request) -> CraCheckReportPartnerInsightsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

This endpoint allows you to retrieve the Partner Insights report for your user. You should call this endpoint after you've received a `CHECK_REPORT_READY` or a `USER_CHECK_REPORT_READY` webhook, either after the Link session for the user or after calling `/cra/check_report/create`. If the most recent consumer report for the user doesn't have sufficient data to generate the report, or the consumer report has expired, you will receive an error indicating that you should create a new consumer report by calling `/cra/check_report/create`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.checkReport().getPartnerInsights(
    CraCheckReportPartnerInsightsGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**thirdPartyUserToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userTier:** `Optional<CraUserTier>` 
    
</dd>
</dl>

<dl>
<dd>

**partnerInsights:** `Optional<CraCheckReportPartnerInsightsGetPartnerInsights>` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<CraCheckReportPartnerInsightsGetOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.checkReport.getCashflowInsights(request) -> CraCheckReportCashflowInsightsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

This endpoint allows you to retrieve the Cashflow Insights report for your user. You should call this endpoint after you've received a `CHECK_REPORT_READY` or a `USER_CHECK_REPORT_READY` webhook, either after the Link session for the user or after calling `/cra/check_report/create`. If the most recent consumer report for the user doesn't have sufficient data to generate the report, or the consumer report has expired, you will receive an error indicating that you should create a new consumer report by calling `/cra/check_report/create`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.checkReport().getCashflowInsights(
    CraCheckReportCashflowInsightsGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**thirdPartyUserToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<CraCheckReportCashflowInsightsGetOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.checkReport.getLendScore(request) -> CraCheckReportLendScoreGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

This endpoint allows you to retrieve the LendScore report for your user. You should call this endpoint after you've received a `CHECK_REPORT_READY` or a `USER_CHECK_REPORT_READY` webhook, either after the Link session for the user or after calling `/cra/check_report/create`. If the most recent consumer report for the user doesn't have sufficient data to generate the report, or the consumer report has expired, you will receive an error indicating that you should create a new consumer report by calling `/cra/check_report/create`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.checkReport().getLendScore(
    CraCheckReportLendScoreGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**thirdPartyUserToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<CraCheckReportLendScoreGetOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.checkReport.getNetworkInsights(request) -> CraCheckReportNetworkInsightsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

This endpoint allows you to retrieve the Network Insights report for your user. You should call this endpoint after you've received a `CHECK_REPORT_READY` or a `USER_CHECK_REPORT_READY` webhook, either after the Link session for the user or after calling `/cra/check_report/create`. If the most recent consumer report for the user doesn't have sufficient data to generate the report, or the consumer report has expired, you will receive an error indicating that you should create a new consumer report by calling `/cra/check_report/create`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.checkReport().getNetworkInsights(
    CraCheckReportNetworkInsightsGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<CraCheckReportNetworkInsightsGetOptions>` 
    
</dd>
</dl>

<dl>
<dd>

**thirdPartyUserToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.checkReport.getVerification(request) -> CraCheckReportVerificationGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

This endpoint allows you to retrieve home lending reports for a user. To obtain a VoA or Employment Refresh report, you need to make sure that `cra_base_report` is included in the `products` parameter when calling `/link/token/create` or `/cra/check_report/create`.

You should call this endpoint after you've received a `CHECK_REPORT_READY` or a `USER_CHECK_REPORT_READY` webhook, either after the Link session for the user or after calling `/cra/check_report/create`.

If the most recent consumer report for the user doesn't have sufficient data to generate the report, or the consumer report has expired, you will receive an error indicating that you should create a new consumer report by calling `/cra/check_report/create`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.checkReport().getVerification(
    CraCheckReportVerificationGetRequest
        .builder()
        .reportsRequested(
            Arrays.asList(CraCheckReportVerificationGetReportType.VOA)
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**reportsRequested:** `List<CraCheckReportVerificationGetReportType>` — Specifies which types of home lending reports are expected in the response
    
</dd>
</dl>

<dl>
<dd>

**employmentRefreshOptions:** `Optional<CraCheckReportVerificationGetEmploymentRefreshOptions>` 
    
</dd>
</dl>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.checkReport.getVerificationPdf(request) -> InputStream</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/cra/check_report/verification/pdf/get` endpoint retrieves the most recent Consumer Report in PDF format, specifically formatted for Home Lending verification use cases. Before calling this endpoint, ensure that you've created a VOA report through Link or the `/cra/check_report/create` endpoint, and have received a `CHECK_REPORT_READY` or a `USER_CHECK_REPORT_READY` webhook.

If the Consumer Report was requested with fewer than 31 days of history, this endpoint returns `INSUFFICIENT_TRANSACTION_DATA` when generating an Employment Refresh PDF. To request a new report, set `cra_options.days_requested` on `/link/token/create` or `days_requested` on `/cra/check_report/create` to at least 31.

The response to `/cra/check_report/verification/pdf/get` is the PDF binary data. The `request_id`  is returned in the `Plaid-Request-ID` header.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.checkReport().getVerificationPdf(
    CraCheckReportVerificationPdfGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**thirdPartyUserToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**reportRequested:** `Optional<CraCheckReportVerificationPdfGetRequestReportRequested>` — Deprecated. Use `reports_requested` instead.
    
</dd>
</dl>

<dl>
<dd>

**reportsRequested:** `Optional<List<CraCheckReportVerificationPdfReportType>>` — Specifies which types of verification reports to include in the returned PDF. Supported combinations are: `[voa]`, `[employment_refresh]`, `[income]`, or `[voa, income]`. Other combinations are not supported.
    
</dd>
</dl>

<dl>
<dd>

**hideGseDetails:** `Optional<Boolean>` — If `true`, the GSE identifiers (the Report ID and `gse_reference_id`) are omitted from the returned Home Lending Report PDF. Defaults to `false`. These identifiers are always present in the `/cra/check_report/verification/get` JSON response regardless of this field.
    
</dd>
</dl>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Loans
<details><summary><code>client.loans.registerApplications(request) -> CraLoansApplicationsRegisterResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/cra/loans/applications/register` registers loan applications and decisions.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.loans().registerApplications(
    CraLoansApplicationsRegisterRequest
        .builder()
        .applications(
            Arrays.asList(
                CraLoanApplication
                    .builder()
                    .userToken("user_token")
                    .applicationId("application_id")
                    .type(CraLoanType.PERSONAL)
                    .decision(CraLoanApplicationDecision.APPROVED)
                    .build()
            )
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**applications:** `List<CraLoanApplication>` — A list of loan applications to register.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.loans.register(request) -> CraLoansRegisterResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/cra/loans/register` registers a list of loans to their applicants.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.loans().register(
    CraLoansRegisterRequest
        .builder()
        .loans(
            Arrays.asList(
                CraLoanRegister
                    .builder()
                    .userToken("user_token")
                    .loanId("loan_id")
                    .type(CraLoanType.PERSONAL)
                    .paymentSchedule(CraLoanPaymentSchedule.DAILY)
                    .openedDate(LocalDate.parse("2023-01-15"))
                    .openedWithStatus(
                        CraLoanOpenedStatus
                            .builder()
                            .status(CraLoanStatus.APPROVED)
                            .date(LocalDate.parse("2023-01-15"))
                            .build()
                    )
                    .build()
            )
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**loans:** `List<CraLoanRegister>` — A list of loans to register.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.loans.update(request) -> CraLoansUpdateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/cra/loans/update` updates loan information such as the status and payment history.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.loans().update(
    CraLoansUpdateRequest
        .builder()
        .loans(
            Arrays.asList(
                CraLoanUpdate
                    .builder()
                    .build()
            )
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**loans:** `List<CraLoanUpdate>` — A list of loans to update.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.loans.unregister(request) -> CraLoanUnregisterResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/cra/loans/unregister` indicates the loans have reached a final status and no further updates are expected.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.loans().unregister(
    CraLoansUnregisterRequest
        .builder()
        .loans(
            Arrays.asList(
                CraLoanUnregister
                    .builder()
                    .loanId("loan_id")
                    .closedWithStatus(
                        CraLoanClosedStatus
                            .builder()
                            .status(CraLoanStatus.APPROVED)
                            .date(LocalDate.parse("2023-01-15"))
                            .build()
                    )
                    .build()
            )
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**loans:** `List<CraLoanUnregister>` — A list of loans to unregister.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## CraReport
<details><summary><code>client.craReport.create(request) -> CraReportCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/cra/report/create` generates a Consumer Report for a user. With `scope` set to `PLAID_NETWORK`, the report is generated from the Plaid Network view of the user's profile. With `CLIENT_USER`, the report is generated from only the Items the user linked to your client.

Each requested product is generated asynchronously. Use the returned `report_id` to retrieve the report once its products are ready.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.craReport().create(
    CraReportCreateRequest
        .builder()
        .userId("user_id")
        .scope(CraReportCreateRequestScope.PLAID_NETWORK)
        .decisionStage(CraReportDecisionStage.PREQUALIFICATION)
        .products(
            Arrays.asList(
                CraReportProduct.craBaseReport(
                    CraReportCreateBaseReportProductConfig
                        .builder()
                        .version("version")
                        .build()
                )
            )
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**products:** `List<CraReportProduct>` — The Plaid Check products, versions, and options to generate for the report. `cra_base_report`, `cra_home_lending_voa`, `cra_prism`, and `cra_ultrafico` require a `scope` of `CLIENT_USER`.
    
</dd>
</dl>

<dl>
<dd>

**scope:** `CraReportCreateRequestScope` — Determines which Items are used to generate the report. `PLAID_NETWORK` uses the Plaid Network view of the user's profile. `CLIENT_USER` uses only the Items linked by this client.
    
</dd>
</dl>

<dl>
<dd>

**decisionStage:** `CraReportDecisionStage` 
    
</dd>
</dl>

<dl>
<dd>

**consumerReportPermissiblePurpose:** `Optional<CraReportCreateRequestConsumerReportPermissiblePurpose>` 

Required when the report scope is `PLAID_NETWORK` or `CLIENT_USER`.

Describes the reason you are generating a Consumer Report for this user. The purpose must be one of the allowable permissible purposes for the `decision_stage`.

`EXTENSION_OF_CREDIT`: In connection with a credit transaction initiated by and involving the consumer pursuant to FCRA Section 604(a)(3)(A).

`LEGITIMATE_BUSINESS_NEED_TENANT_SCREENING`: For a legitimate business need in connection with a business transaction initiated by the consumer primarily for personal, family, or household purposes in connection with a property rental assessment pursuant to FCRA Section 604(a)(3)(F)(i).

`LEGITIMATE_BUSINESS_NEED_OTHER`: For a legitimate business need in connection with a business transaction made primarily for personal, family, or household initiated by the consumer pursuant to FCRA Section 604(a)(3)(F)(i).

`WRITTEN_INSTRUCTION_PREQUALIFICATION`: In accordance with the written instructions of the consumer pursuant to FCRA Section 604(a)(2), to evaluate an application's profile to make an offer to the consumer.

`WRITTEN_INSTRUCTION_OTHER`: In accordance with the written instructions of the consumer pursuant to FCRA Section 604(a)(2), such as when an individual agrees to act as a guarantor or assumes personal liability for a consumer, business, or commercial loan.

`ELIGIBILITY_FOR_GOVT_BENEFITS`: In connection with an eligibility determination for a government benefit where the entity is required to consider an applicant's financial status pursuant to FCRA Section 604(a)(3)(D).

`INSURANCE_UNDERWRITING`: In connection with the underwriting of insurance involving the consumer pursuant to FCRA Section 604(a)(3)(C).
    
</dd>
</dl>

<dl>
<dd>

**clientReportId:** `Optional<String>` — Client-generated identifier, which can be used by lenders to track loan applications.
    
</dd>
</dl>

<dl>
<dd>

**daysRequested:** `Optional<Integer>` — The number of days of history to include in Plaid Check products. Maximum is 731. If a value lower than 180 is provided, a minimum of 180 days of history will be requested.
    
</dd>
</dl>

<dl>
<dd>

**daysRequired:** `Optional<Integer>` — The minimum number of days of data required for the report to be successfully generated.
    
</dd>
</dl>

<dl>
<dd>

**includeInvestments:** `Optional<Boolean>` — Indicates that investment data should be extracted from the linked account(s).
    
</dd>
</dl>

<dl>
<dd>

**includeIdentityMatch:** `Optional<Boolean>` — Indicates that identity match results should be included for all products in the report that contain identity information. Defaults to `false`.
    
</dd>
</dl>

<dl>
<dd>

**webhook:** `Optional<String>` — The destination URL to which the report's webhooks will be sent.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.craReport.get(request) -> CraReportGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/cra/report/get` retrieves a Consumer Report for a user.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.craReport().get(
    CraReportGetRequest
        .builder()
        .userId("user_id")
        .decisionStage(CraReportGetRequestDecisionStage.PREQUALIFICATION)
        .products(
            Arrays.asList(
                CraReportGetRequestProduct.craQualify(
                    CraQualifyProduct
                        .builder()
                        .version("version")
                        .build()
                )
            )
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**products:** `List<CraReportGetRequestProduct>` — The requested products and their versions, e.g. `[{"product":"cra_income_insights","version":"V2"}]`. `cra_base_report`, `cra_home_lending_voa`, `cra_prism`, and `cra_ultrafico` require a `scope` of `CLIENT_USER`. `cra_qualify` and `cra_home_lending` require a `scope` of `PLAID_NETWORK`.
    
</dd>
</dl>

<dl>
<dd>

**scope:** `Optional<CraReportScope>` 
    
</dd>
</dl>

<dl>
<dd>

**decisionStage:** `CraReportGetRequestDecisionStage` 

The stage in the credit or other eligibility decisioning lifecycle for which a given report will be utilized.

Allowable permissible purposes for `PREQUALIFICATION`:

- `WRITTEN_INSTRUCTION_PREQUALIFICATION`

Allowable permissible purposes for `DECISIONING`:

- `ELIGIBILITY_FOR_GOVT_BENEFITS`
- `EXTENSION_OF_CREDIT`
- `INSURANCE_UNDERWRITING`
- `LEGITIMATE_BUSINESS_NEED_OTHER`
- `LEGITIMATE_BUSINESS_NEED_TENANT_SCREENING`
- `WRITTEN_INSTRUCTION_OTHER`

Allowable permissible purposes for `SERVICING`:

- `ACCOUNT_REVIEW_CREDIT`
- `ACCOUNT_REVIEW_NON_CREDIT`
- `SECONDARY_INVESTOR`
- `WRITTEN_INSTRUCTION_OTHER`

If an incompatible `decision_stage` and `consumer_report_permissible_purpose` pairing is requested, an `INVALID_FIELD` error is returned. If your client isn't yet enabled for a given `decision_stage` on a product, a `DECISION_STAGE_NOT_ENABLED` error is returned instead (contact your Plaid account manager to enable it).
    
</dd>
</dl>

<dl>
<dd>

**consumerReportPermissiblePurpose:** `Optional<CraReportGetRequestConsumerReportPermissiblePurpose>` 

Required when the report scope is `PLAID_NETWORK` or `CLIENT_USER`.

Describes the reason you are generating a Consumer Report for this user. The purpose must be one of the allowable permissible purposes for the `decision_stage`.

`ACCOUNT_REVIEW_CREDIT`: In connection with a consumer credit transaction for the review or collection of an account pursuant to FCRA Section 604(a)(3)(A).

`ACCOUNT_REVIEW_NON_CREDIT`: For a legitimate business need of the information to review a non-credit account provided primarily for personal, family, or household purposes to determine whether the consumer continues to meet the terms of the account pursuant to FCRA Section 604(a)(3)(F)(ii).

`EXTENSION_OF_CREDIT`: In connection with a credit transaction initiated by and involving the consumer pursuant to FCRA Section 604(a)(3)(A).

`LEGITIMATE_BUSINESS_NEED_TENANT_SCREENING`: For a legitimate business need in connection with a business transaction initiated by the consumer primarily for personal, family, or household purposes in connection with a property rental assessment pursuant to FCRA Section 604(a)(3)(F)(i).

`LEGITIMATE_BUSINESS_NEED_OTHER`: For a legitimate business need in connection with a business transaction made primarily for personal, family, or household initiated by the consumer pursuant to FCRA Section 604(a)(3)(F)(i).

`WRITTEN_INSTRUCTION_PREQUALIFICATION`: In accordance with the written instructions of the consumer pursuant to FCRA Section 604(a)(2), to evaluate an application's profile to make an offer to the consumer.

`WRITTEN_INSTRUCTION_OTHER`: In accordance with the written instructions of the consumer pursuant to FCRA Section 604(a)(2), such as when an individual agrees to act as a guarantor or assumes personal liability for a consumer, business, or commercial loan.

`ELIGIBILITY_FOR_GOVT_BENEFITS`: In connection with an eligibility determination for a government benefit where the entity is required to consider an applicant's financial status pursuant to FCRA Section 604(a)(3)(D).

`INSURANCE_UNDERWRITING`: In connection with the underwriting of insurance involving the consumer pursuant to FCRA Section 604(a)(3)(C).

`SECONDARY_INVESTOR`: As a potential investor or servicer, or current insurer, in connection with a valuation of, or an assessment of the credit or prepayment risks associated with, an existing credit obligation pursuant to FCRA Section 604(a)(3)(E).
    
</dd>
</dl>

<dl>
<dd>

**reportId:** `Optional<String>` — A unique ID identifying a Consumer Report. Like all Plaid identifiers, this ID is case sensitive. Required when `scope` is `CLIENT_USER` or `decision_stage` is `SERVICING`; for `SERVICING`, pass the `report_id` from the `CRA_REPORT_UPDATED` webhook. When provided, that specific report is returned. Otherwise, the report is built from the user's latest Plaid Network data, and the request returns a `REPORT_NOT_FOUND` error if that data is missing or expired. Omit this field when retrieving a report without a prior `/cra/report/create` or `/link/token/create` request.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## ConsumerReport
<details><summary><code>client.consumerReport.getPdf(request) -> InputStream</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Retrieves all existing CRB Bank Income and Base reports for the consumer in PDF format.

Response is PDF binary data. The `request_id` is returned in the `Plaid-Request-ID` header.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.consumerReport().getPdf(
    ConsumerReportPdfGetRequest
        .builder()
        .userToken("user_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## OAuth
<details><summary><code>client.oAuth.token(request) -> OAuthTokenResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/oauth/token` issues an access token and refresh token depending on the `grant_type` provided. This endpoint supports `Content-Type: application/x-www-form-urlencoded` as well as JSON. The fields for the form are equivalent to the fields for JSON and conform to the OAuth 2.0 specification.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.oAuth().token(
    OAuthTokenRequest
        .builder()
        .grantType(OAuthGrantType.REFRESH_TOKEN)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**grantType:** `OAuthGrantType` 
    
</dd>
</dl>

<dl>
<dd>

**clientSecret:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**scope:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**refreshToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**resource:** `Optional<String>` — URI of the target resource server
    
</dd>
</dl>

<dl>
<dd>

**audience:** `Optional<String>` 

Used when exchanging a token. The meaning depends on the `subject_token_type`:

- For `urn:plaid:params:tokens:user`: Must be the same as the `client_id`.
- For `urn:plaid:params:oauth:user-token`: The other `client_id` to exchange tokens to.
- For `urn:plaid:params:credit:multi-user`:  a `client_id` or one of the supported CRA partner URNs: `urn:plaid:params:cra-partner:experian`, `urn:plaid:params:cra-partner:fannie-mae`, or `urn:plaid:params:cra-partner:freddie-mac`.
    
</dd>
</dl>

<dl>
<dd>

**subjectToken:** `Optional<String>` — Token representing the subject. The meaning depends on the `subject_token_type`. For `urn:plaid:params:tokens:user`, the `subject_token` must be a Plaid-issued user token from the `/user/create` endpoint. For `urn:plaid:params:oauth:user-token`, the `subject_token` must be an OAuth refresh token issued from the `/oauth/token` endpoint.
    
</dd>
</dl>

<dl>
<dd>

**subjectTokenType:** `Optional<OAuthSubjectTokenType>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.oAuth.introspect(request) -> OAuthIntrospectResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/oauth/introspect` returns metadata about an access token or refresh token.

Note: This endpoint supports `Content-Type: application/x-www-form-urlencoded` as well as JSON. The fields for the form are equivalent to the fields for JSON and conform to the OAuth 2.0 specification.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.oAuth().introspect(
    OAuthIntrospectRequest
        .builder()
        .token("token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**token:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**clientSecret:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.oAuth.revoke(request) -> OAuthRevokeResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/oauth/revoke` revokes an access or refresh token, preventing any further use. If a refresh token is revoked, all access and refresh tokens derived from it are also revoked, including exchanged tokens.

Note: This endpoint supports `Content-Type: application/x-www-form-urlencoded` as well as JSON. The fields for the form are equivalent to the fields for JSON and conform to the OAuth 2.0 specification.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.oAuth().revoke(
    OAuthRevokeRequest
        .builder()
        .token("token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**token:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**clientSecret:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Statements
<details><summary><code>client.statements.list(request) -> StatementsListResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/statements/list` endpoint retrieves a list of all statements associated with an Item.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.statements().list(
    StatementsListRequest
        .builder()
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.statements.download(request) -> InputStream</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/statements/download` endpoint retrieves a single statement PDF in binary format.  The response will contain a `Plaid-Content-Hash` header containing a SHA 256 checksum of the statement. This can be used to verify that the file being sent by Plaid is the same file that was downloaded to your system.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.statements().download(
    StatementsDownloadRequest
        .builder()
        .accessToken("access_token")
        .statementId("statement_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**statementId:** `String` — Plaid's unique identifier for the statement.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.statements.refresh(request) -> StatementsRefreshResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/statements/refresh` initiates an on-demand extraction to fetch the statements for the provided dates.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.statements().refresh(
    StatementsRefreshRequest
        .builder()
        .accessToken("access_token")
        .startDate(LocalDate.parse("2023-01-15"))
        .endDate(LocalDate.parse("2023-01-15"))
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**startDate:** `LocalDate` — The start date for statements, in "YYYY-MM-DD" format, e.g. "2023-08-30". To determine whether a statement falls within the specified date range, Plaid will use the statement posted date. The statement posted date is typically either the last day of the statement period, or the following day.
    
</dd>
</dl>

<dl>
<dd>

**endDate:** `LocalDate` — The end date for statements, in "YYYY-MM-DD" format, e.g. "2023-10-30". You can request up to two years of data. To determine whether a statement falls within the specified date range, Plaid will use the statement posted date. The statement posted date is typically either the last day of the statement period, or the following day.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Consent
<details><summary><code>client.consent.getEvents(request) -> ConsentEventsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

List a historical log of Item consent events. Consent logs are only available for events occurring on or after November 7, 2024. Extremely recent events (occurring within the past 12 hours) may not be available via this endpoint. Up to three years of consent logs will be available via the endpoint.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.consent().getEvents(
    ConsentEventsGetRequest
        .builder()
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Item
<details><summary><code>client.item.listActivity(request) -> SyncPagingIterable&amp;lt;Activity&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

List a historical log of user consent events
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.item().listActivity(
    ItemActivityListRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**cursor:** `Optional<String>` — Cursor used for pagination.
    
</dd>
</dl>

<dl>
<dd>

**count:** `Optional<Integer>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.item.listApplications(request) -> ItemApplicationListResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

List a user's connected applications
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.item().listApplications(
    ItemApplicationListRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.item.unlinkApplication(request) -> ItemApplicationUnlinkResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Unlink a user's connected application. On an unlink request, Plaid will immediately revoke the Application's access to the User's data.  The User will have to redo the OAuth authentication process in order to restore functionality.

This endpoint only removes ongoing data access permissions, therefore the User will need to reach out to the Application itself in order to disable and delete their account and delete any data that the Application already received (if the Application does not do so by default).

This endpoint should be called in real time as the User is unlinking an Application, and should not be batched in order to ensure that the change is reflected as soon as possible.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.item().unlinkApplication(
    ItemApplicationUnlinkRequest
        .builder()
        .accessToken("access_token")
        .applicationId("application_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**applicationId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.item.updateApplicationScopes(request) -> ItemApplicationScopesUpdateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Enable consumers to update product access on selected accounts for an application.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.item().updateApplicationScopes(
    ItemApplicationScopesUpdateRequest
        .builder()
        .accessToken("access_token")
        .applicationId("application_id")
        .scopes(
            Scopes
                .builder()
                .build()
        )
        .context(ScopesContext.ENROLLMENT)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**applicationId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**scopes:** `Scopes` 
    
</dd>
</dl>

<dl>
<dd>

**state:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**context:** `ScopesContext` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.item.get(request) -> ItemGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Returns information about the status of an Item.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.item().get(
    ItemGetRequest
        .builder()
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.item.remove(request) -> ItemRemoveResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/item/remove` endpoint allows you to remove an Item. Once removed, the `access_token`, as well as any processor tokens or bank account tokens associated with the Item, is no longer valid and cannot be used to access any data that was associated with the Item.

Calling `/item/remove` is a recommended best practice when offboarding users or if a user chooses to disconnect an account linked via Plaid. For subscription products, such as Transactions, Liabilities, and Investments, calling `/item/remove` is required to end subscription billing for the Item, unless the end user revoked permission (e.g. via [https://my.plaid.com/](https://my.plaid.com/)). For more details, see [Subscription fee model](https://plaid.com/docs/account/billing/#subscription-fee).

On a Trial plan, calling `/item/remove` does not impact the number of remaining Trial Items (bank connections) you have available.

Removing an Item does not affect any Asset Reports or Audit Copies you have already created, which will remain accessible until you remove access to them specifically using the `/asset_report/remove` endpoint.

Also note that for certain OAuth-based institutions, an Item removed via `/item/remove` may still show as an active connection in the institution's OAuth permission manager.

API versions 2019-05-29 and earlier return a `removed` boolean as part of the response.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.item().remove(
    ItemRemoveRequest
        .builder()
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**reasonCode:** `Optional<ItemRemoveReasonCode>` 
    
</dd>
</dl>

<dl>
<dd>

**reasonNote:** `Optional<String>` — Additional context or details about the reason for removing the Item. Personally identifiable information, such as an email address or phone number, should not be included in the `reason_note`.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.item.terminateProducts(request) -> ItemProductsTerminateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/item/products/terminate` endpoint allows you to terminate an Item. Once terminated, the `access_token` associated with the Item is no longer valid, billing for the Item's products is ended, and relevant webhooks are fired.

`/item/products/terminate` is the recommended way to offboard users or disconnect accounts linked via Plaid.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.item().terminateProducts(
    ItemProductsTerminateRequest
        .builder()
        .accessToken("access_token")
        .reasonCode(ProductsTerminateReasonCode.FRAUD_FIRST_PARTY)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**reasonCode:** `ProductsTerminateReasonCode` 
    
</dd>
</dl>

<dl>
<dd>

**reasonNote:** `Optional<String>` — Additional context or details about the reason for terminating products on the Item. Personally identifiable information, such as an email address or phone number, should not be included in the `reason_note`.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.item.updateWebhook(request) -> ItemWebhookUpdateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The POST `/item/webhook/update` allows you to update the webhook URL associated with an Item. This request triggers a [`WEBHOOK_UPDATE_ACKNOWLEDGED`](https://plaid.com/docs/api/items/#webhook_update_acknowledged) webhook to the newly specified webhook URL.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.item().updateWebhook(
    ItemWebhookUpdateRequest
        .builder()
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**webhook:** `Optional<String>` — The new webhook URL to associate with the Item. To remove a webhook from an Item, set to `null`.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.item.invalidateAccessToken(request) -> ItemAccessTokenInvalidateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

By default, the `access_token` associated with an Item does not expire and should be stored in a persistent, secure manner.

You can use the `/item/access_token/invalidate` endpoint to rotate the `access_token` associated with an Item. The endpoint returns a new `access_token` and immediately invalidates the previous `access_token`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.item().invalidateAccessToken(
    ItemAccessTokenInvalidateRequest
        .builder()
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.item.exchangePublicToken(request) -> ItemPublicTokenExchangeResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Exchange a Link `public_token` for an API `access_token`. Link hands off the `public_token` client-side via the `onSuccess` callback once a user has successfully created an Item. The `public_token` is ephemeral and expires after 30 minutes. An `access_token` does not expire, but can be revoked by calling `/item/remove`.

The response also includes an `item_id` that should be stored with the `access_token`. The `item_id` is used to identify an Item in a webhook. The `item_id` can also be retrieved by making an `/item/get` request.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.item().exchangePublicToken(
    ItemPublicTokenExchangeRequest
        .builder()
        .publicToken("public_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**publicToken:** `String` — Your `public_token`, obtained from the Link `onSuccess` callback or `/sandbox/public_token/create`.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.item.createPublicToken(request) -> ItemPublicTokenCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Note: As of July 2020, the `/item/public_token/create` endpoint is deprecated. Instead, use `/link/token/create` with an `access_token` to create a Link token for use with [update mode](https://plaid.com/docs/link/update-mode).

If you need your user to take action to restore or resolve an error associated with an Item, generate a public token with the `/item/public_token/create` endpoint and then initialize Link with that `public_token`.

A `public_token` is one-time use and expires after 30 minutes. You use a `public_token` to initialize Link in [update mode](https://plaid.com/docs/link/update-mode) for a particular Item. You can generate a `public_token` for an Item even if you did not use Link to create the Item originally.

The `/item/public_token/create` endpoint is **not** used to create your initial `public_token`. If you have not already received an `access_token` for a specific Item, use Link to obtain your `public_token` instead. See the [Quickstart](https://plaid.com/docs/quickstart) for more information.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.item().createPublicToken(
    ItemPublicTokenCreateRequest
        .builder()
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.item.import_(request) -> ItemImportResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/item/import` creates an Item for one of your customers and returns an `access_token`, which the other Permissions Manager endpoints take in place of a customer identifier. You supply your own identifier for the customer as `user_auth.user_id`.

The endpoint is idempotent and the `access_token` it returns is long-lived: repeated calls for the same `user_auth.user_id` return the same token.

Upon creating an Item via `/item/import`, Plaid will automatically begin an extraction of that Item through the data provider API endpoints you have already integrated.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.item().import_(
    ItemImportRequest
        .builder()
        .userAuth(
            ItemImportRequestUserAuth
                .builder()
                .userId("user_id")
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**institutionId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**products:** `Optional<List<Products>>` — Array of product strings. Sent only by a Plaid-internal caller, the Data Partner Dashboard validation tool; external callers never need it. Not required for Permissions Manager callers, who authenticate with `user_auth.user_id`.
    
</dd>
</dl>

<dl>
<dd>

**userAuth:** `ItemImportRequestUserAuth` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<ItemImportRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Application
<details><summary><code>client.application.get(request) -> ApplicationGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Allows financial institutions to retrieve information about Plaid clients for the purpose of building control-tower experiences
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.application().get(
    ApplicationGetRequest
        .builder()
        .applicationId("application_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**applicationId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Profile
<details><summary><code>client.profile.getNetworkStatus(request) -> ProfileNetworkStatusGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/profile/network_status/get` endpoint can be used to check whether Plaid has a matching profile for the user.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.profile().getNetworkStatus(
    ProfileNetworkStatusGetRequest
        .builder()
        .user(
            NetworkStatusGetUser
                .builder()
                .phoneNumber("phone_number")
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**user:** `NetworkStatusGetUser` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Network
<details><summary><code>client.network.getStatus(request) -> NetworkStatusGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/network/status/get` endpoint can be used to check whether Plaid has a matching profile for the user.
This is useful for determining if a user is eligible for a streamlined experience, such as Layer. To access this endpoint, contact your Plaid account manager.

Note: it is strongly recommended to check for Layer eligibility in the frontend. `/network/status/get` should only be used for checking Layer eligibility if a frontend check is not possible for your use case.
For instructions on performing a frontend eligibility check, see the [Layer documentation](https://plaid.com/docs/layer/#integration-overview).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.network().getStatus(
    NetworkStatusGetRequest
        .builder()
        .user(
            NetworkStatusGetUser
                .builder()
                .phoneNumber("phone_number")
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**user:** `NetworkStatusGetUser` 
    
</dd>
</dl>

<dl>
<dd>

**templateId:** `Optional<String>` — The id of a template defined in Plaid Dashboard. This field is used if you have additional criteria that you want to check against (e.g. Layer eligibility).
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Auth
<details><summary><code>client.auth.get(request) -> AuthGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/auth/get` endpoint returns the bank account and bank identification numbers (such as routing numbers, for US accounts) associated with an Item's Auth-eligible accounts (by default, checking, savings, and cash management accounts; see [Enabling additional account types for Auth](https://plaid.com/docs/auth/#enabling-additional-account-types-for-auth)), along with high-level account data and balances when available.

Versioning note: In API version 2017-03-08, the schema of the `numbers` object returned by this endpoint is substantially different. For details, see [Plaid API versioning](https://plaid.com/docs/api/versioning/#version-2018-05-22).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.auth().get(
    AuthGetRequest
        .builder()
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<AuthGetRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.auth.verify(request) -> AuthVerifyResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/auth/verify` endpoint verifies bank account and routing numbers and (optionally) account owner names against Plaid's database via [Database Auth](https://plaid.com/docs/auth/coverage/database-auth/). It can be used to verify account numbers that were not collected via the Plaid Link flow. `/auth/verify` supports US accounts only.

This endpoint is currently in Early Availability; contact sales or your Plaid account manager to request access.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.auth().verify(
    AuthVerifyRequest
        .builder()
        .numbers(
            AuthVerifyRequestNumbers
                .builder()
                .ach(
                    AuthVerifyNumbersAch
                        .builder()
                        .account("account")
                        .routing("routing")
                        .build()
                )
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**legalName:** `Optional<String>` — Account owner's legal name
    
</dd>
</dl>

<dl>
<dd>

**numbers:** `AuthVerifyRequestNumbers` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Transactions
<details><summary><code>client.transactions.get(request) -> SyncPagingIterable&amp;lt;Transaction&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Note: All new implementations are encouraged to use `/transactions/sync` rather than `/transactions/get`. `/transactions/sync` provides the same functionality as `/transactions/get` and improves developer ease-of-use for handling transactions updates.
The `/transactions/get` endpoint allows developers to receive user-authorized transaction data for credit, depository, and loan-type accounts (coverage may be limited). For transaction history from investment accounts, use the [Investments endpoint](https://plaid.com/docs/api/products/investments/) instead. Transaction data is standardized across financial institutions, and in many cases transactions are linked to a clean name, entity type, location, and category. Similarly, account data is standardized and returned with a clean name, number, balance, and other meta information where available.
Transactions are returned in reverse-chronological order, and the sequence of transaction ordering is stable and will not shift.  Transactions are not immutable and can also be removed altogether by the institution; a removed transaction will no longer appear in `/transactions/get`.  For more details, see [Pending and posted transactions](https://plaid.com/docs/transactions/transactions-data/#pending-and-posted-transactions).
Due to the potentially large number of transactions associated with an Item, results are paginated. Manipulate the `count` and `offset` parameters in conjunction with the `total_transactions` response body field to fetch all available transactions.
Data returned by `/transactions/get` will be the data available for the Item as of the most recent successful check for new transactions. Plaid typically checks for new data multiple times a day, but these checks may occur less frequently, such as once a day, depending on the institution. To find out when the Item was last updated, use the [Item Debugger](https://plaid.com/docs/account/activity/#troubleshooting-with-item-debugger) or call `/item/get`; the `item.status.transactions.last_successful_update` field will show the timestamp of the most recent successful update. To force Plaid to check for new transactions, you can use the `/transactions/refresh` endpoint.


Note that data may not be immediately available to `/transactions/get`. Plaid will begin to prepare transactions data upon Item link, if Link was initialized with `transactions`, or upon the first call to `/transactions/get`, if it wasn't. To be alerted when transaction data is ready to be fetched, listen for the [`INITIAL_UPDATE`](https://plaid.com/docs/api/products/transactions/#initial_update) and [`HISTORICAL_UPDATE`](https://plaid.com/docs/api/products/transactions/#historical_update) webhooks. If no transaction history is ready when `/transactions/get` is called, it will return a `PRODUCT_NOT_READY` error.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transactions().get(
    TransactionsGetRequest
        .builder()
        .accessToken("access_token")
        .startDate(LocalDate.parse("2023-01-15"))
        .endDate(LocalDate.parse("2023-01-15"))
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**options:** `Optional<TransactionsGetRequestOptions>` 
    
</dd>
</dl>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**startDate:** `LocalDate` — The earliest date for which data should be returned. Dates should be formatted as YYYY-MM-DD. Plaid returns all transaction history stored for the Item (up to 2 years prior to the initial linking of the Item).
    
</dd>
</dl>

<dl>
<dd>

**endDate:** `LocalDate` — The latest date for which data should be returned. Dates should be formatted as YYYY-MM-DD.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transactions.refresh(request) -> TransactionsRefreshResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/transactions/refresh` is an optional endpoint that initiates an on-demand extraction to fetch the newest transactions for an Item. The on-demand extraction takes place in addition to the periodic extractions that automatically occur one or more times per day for any Transactions-enabled Item. The Item must already have Transactions added as a product in order to call `/transactions/refresh`.

If changes to transactions are discovered after calling `/transactions/refresh`, Plaid will fire a webhook: for `/transactions/sync` users, [`SYNC_UPDATES_AVAILABLE`](https://plaid.com/docs/api/products/transactions/#sync_updates_available) will be fired if there are any transactions updated, added, or removed. For users of both `/transactions/sync` and `/transactions/get`, [`TRANSACTIONS_REMOVED`](https://plaid.com/docs/api/products/transactions/#transactions_removed) will be fired if any removed transactions are detected, and [`DEFAULT_UPDATE`](https://plaid.com/docs/api/products/transactions/#default_update) will be fired if any new transactions are detected. New transactions can be fetched by calling `/transactions/get` or `/transactions/sync`.

Note that `/transactions/refresh` returns a `PRODUCTS_NOT_SUPPORTED` error for a Capital One (`ins_128026`) Item that contains only non-depository accounts, if the Item was created before May 18, 2026 and hasn't been through update mode since.

As this endpoint triggers a synchronous request for fresh data, latency may be higher than for other Plaid endpoints (typically less than 10 seconds, but occasionally up to 30 seconds or more); if you encounter errors, you may find it necessary to adjust your timeout period when making requests.

`/transactions/refresh` is offered as an optional add-on to Transactions and has a separate [fee model](https://plaid.com/docs/account/billing/#per-request-flat-fee). To request access to this endpoint, submit a [product access request](https://dashboard.plaid.com/team/products) or contact your Plaid account manager.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transactions().refresh(
    TransactionsRefreshRequest
        .builder()
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transactions.getRecurring(request) -> TransactionsRecurringGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/transactions/recurring/get` endpoint allows developers to receive a summary of the recurring outflow and inflow streams (expenses and deposits) from a user's checking, savings or credit card accounts. Additionally, Plaid provides key insights about each recurring stream including the category, merchant, last amount, and more. Developers can use these insights to build tools and experiences that help their users better manage cash flow, monitor subscriptions, reduce spend, and stay on track with bill payments.

This endpoint is offered as an add-on to Transactions. To request access to this endpoint, submit a [product access request](https://dashboard.plaid.com/team/products) or contact your Plaid account manager.

This endpoint can only be called on an Item that has already been initialized with Transactions (either during Link, by specifying it in `/link/token/create`; or after Link, by calling `/transactions/get` or `/transactions/sync`).

When using Recurring Transactions, for best results, make sure to use the [`days_requested`](https://plaid.com/docs/api/link/#link-token-create-request-transactions-days-requested) parameter to request at least 180 days of history when initializing Items with Transactions. Once all historical transactions have been fetched, call `/transactions/recurring/get` to receive the Recurring Transactions streams and subscribe to the [`RECURRING_TRANSACTIONS_UPDATE`](https://plaid.com/docs/api/products/transactions/#recurring_transactions_update) webhook. To know when historical transactions have been fetched, if you are using `/transactions/sync` listen for the [`SYNC_UPDATES_AVAILABLE`](https://plaid.com/docs/api/products/transactions/#SyncUpdatesAvailableWebhook-historical-update-complete) webhook and check that the `historical_update_complete` field in the payload is `true`. If using `/transactions/get`, listen for the [`HISTORICAL_UPDATE`](https://plaid.com/docs/api/products/transactions/#historical_update) webhook.

After the initial call, you can call the `/transactions/recurring/get` endpoint at any point in the future to retrieve the latest summary of recurring streams. Listen to the [`RECURRING_TRANSACTIONS_UPDATE`](https://plaid.com/docs/api/products/transactions/#recurring_transactions_update) webhook to be notified when new updates are available.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transactions().getRecurring(
    TransactionsRecurringGetRequest
        .builder()
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<TransactionsRecurringGetRequestOptions>` 
    
</dd>
</dl>

<dl>
<dd>

**accountIds:** `Optional<List<String>>` 

An optional list of `account_ids` to retrieve for the Item. Retrieves all active accounts on item if no `account_id`s are provided.

Note: An error will be returned if a provided `account_id` is not associated with the Item.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transactions.sync(request) -> TransactionsSyncResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/transactions/sync` endpoint retrieves transactions associated with an Item and can fetch updates using a cursor to track which updates have already been seen.

For important instructions on integrating with `/transactions/sync`, see the [Transactions integration overview](https://plaid.com/docs/transactions/#integration-overview). If you are migrating from an existing integration using `/transactions/get`, see the [Transactions Sync migration guide](https://plaid.com/docs/transactions/sync-migration/).

This endpoint supports `credit`, `depository`, and `loan`-type accounts. For `investments` accounts, use `/investments/transactions/get` instead.

When retrieving paginated updates, track both the `next_cursor` from the latest response and the original cursor from the first call in which `has_more` was `true`; if a call to `/transactions/sync` fails when retrieving a paginated update (e.g. due to the [`TRANSACTIONS_SYNC_MUTATION_DURING_PAGINATION`](https://plaid.com/docs/errors/transactions/#transactions_sync_mutation_during_pagination) error), the entire pagination request loop must be restarted beginning with the cursor for the first page of the update, rather than retrying only the single request that failed.

If transactions data is not yet available for the Item, which can happen if the Item was not initialized with transactions during the `/link/token/create` call or if `/transactions/sync` was called within a few seconds of Item creation, `/transactions/sync` will return empty transactions arrays.

Plaid typically checks for new transactions data between one and four times per day, depending on the institution. To find out when transactions were last updated for an Item, use the [Item Debugger](https://plaid.com/docs/account/activity/#troubleshooting-with-item-debugger) or call `/item/get`; the `item.status.transactions.last_successful_update` field will show the timestamp of the most recent successful update. To force Plaid to check for new transactions, use the `/transactions/refresh` endpoint.

To be alerted when new transactions are available, listen for the [`SYNC_UPDATES_AVAILABLE`](https://plaid.com/docs/api/products/transactions/#sync_updates_available) webhook.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transactions().sync(
    TransactionsSyncRequest
        .builder()
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**cursor:** `Optional<String>` 

The cursor value represents the last update requested. Providing it will cause the response to only return changes after this update.
If omitted, the entire history of updates will be returned, starting with the first-added transactions on the Item. The cursor also accepts the special value of `"now"`, which can be used to fast-forward the cursor as part of migrating an existing Item from `/transactions/get` to `/transactions/sync`. For more information, see the [Transactions sync migration guide](https://plaid.com/docs/transactions/sync-migration/). Note that using the `"now"` value is not supported for any use case other than migrating existing Items from `/transactions/get`.

The upper-bound length of this cursor is 256 characters of base64.
    
</dd>
</dl>

<dl>
<dd>

**count:** `Optional<Integer>` — The number of transaction updates to fetch.
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<TransactionsSyncRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transactions.enrich(request) -> TransactionsEnrichResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/transactions/enrich` endpoint enriches raw transaction data generated by your own banking products or retrieved from other non-Plaid sources.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transactions().enrich(
    TransactionsEnrichRequest
        .builder()
        .accountType("account_type")
        .transactions(
            Arrays.asList(
                ClientProvidedTransaction
                    .builder()
                    .id("id")
                    .description("description")
                    .amount(1.1)
                    .direction(EnrichTransactionDirection.INFLOW)
                    .isoCurrencyCode("iso_currency_code")
                    .build()
            )
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accountType:** `String` — The account type for the requested transactions (either `depository` or `credit`).
    
</dd>
</dl>

<dl>
<dd>

**transactions:** `List<ClientProvidedTransaction>` — An array of transaction objects to be enriched by Plaid. Maximum of 100 transactions per request.
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<TransactionsEnrichRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transactions.createRule(request) -> TransactionsRulesCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/beta/transactions/rules/v1/create` endpoint creates transaction categorization rules.

Rules will be applied on the Item's transactions returned in `/transactions/get` response.

The product is currently in beta. To request access, contact transactions-feedback@plaid.com.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transactions().createRule(
    TransactionsRulesCreateRequest
        .builder()
        .clientUserId("your-client-user-id")
        .pfcPrimaryCategory("FOOD_AND_DRINK")
        .pfcDetailedCategory("FOOD_AND_DRINK_FAST_FOOD")
        .ruleDetails(
            TransactionsRuleDetails
                .builder()
                .field(TransactionsRuleField.MERCHANT_NAME)
                .type(TransactionsRuleType.SUBSTRING_MATCH)
                .query("Burger Shack")
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**clientUserId:** `String` — A unique ID representing the end user. This ID is used to associate rules with a specific user.
    
</dd>
</dl>

<dl>
<dd>

**pfcPrimaryCategory:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**pfcDetailedCategory:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**ruleDetails:** `TransactionsRuleDetails` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transactions.listRules(request) -> TransactionsRulesListResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/beta/transactions/rules/v1/list` returns a list of transaction rules created for the end user specified by `client_user_id`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transactions().listRules(
    TransactionsRulesListRequest
        .builder()
        .clientUserId("your-client-user-id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**clientUserId:** `String` — A unique ID representing the end user whose rules should be listed.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transactions.removeRule(request) -> TransactionsRulesRemoveResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/beta/transactions/rules/v1/remove` endpoint is used to remove a transaction rule.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transactions().removeRule(
    TransactionsRulesRemoveRequest
        .builder()
        .clientUserId("your-client-user-id")
        .ruleId("eVBnVMp7zdTJLkRNr33Rs6zr7KNJqBF")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**clientUserId:** `String` — A unique ID representing the end user the rule belongs to.
    
</dd>
</dl>

<dl>
<dd>

**ruleId:** `String` — A rule's unique identifier
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transactions.getUserInsights(request) -> TransactionsUserInsightsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/beta/transactions/user_insights/v1/get` gets user insights for clients who have enriched data with `/transactions/enrich`.

The product is currently in beta.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transactions().getUserInsights(
    TransactionsUserInsightsGetRequest
        .builder()
        .clientUserId("client_user_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**clientUserId:** `String` — A unique client-provided `client_user_id` to retrieve insights for.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Sandbox
<details><summary><code>client.sandbox.createTransactions(request) -> SandboxTransactionsCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/sandbox/transactions/create` endpoint to create new transactions for an existing Item. This endpoint can be used to add up to 10 transactions to any Item at a time.

This endpoint can be used with any Sandbox Item that has Transactions enabled. Added transactions appear in the next `/transactions/sync` response without a call to `/transactions/refresh`, and persist across subsequent calls to `/transactions/get` and `/transactions/sync`.

Each transaction is added to the account named by its `account_id`. When `account_id` is omitted, the transaction is added to the Item's checking account, or, for a custom Sandbox user, to the first depository account listed in its `override_accounts`, or its first account if it has no depository account.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().createTransactions(
    SandboxTransactionsCreateRequest
        .builder()
        .accessToken("access_token")
        .transactions(
            Arrays.asList(
                CustomSandboxTransaction
                    .builder()
                    .dateTransacted(LocalDate.parse("2023-01-15"))
                    .datePosted(LocalDate.parse("2023-01-15"))
                    .amount(1.1)
                    .description("description")
                    .build()
            )
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**transactions:** `List<CustomSandboxTransaction>` — List of transactions to be added
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.createProcessorToken(request) -> SandboxProcessorTokenCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/sandbox/processor_token/create` endpoint to create a valid `processor_token` for an arbitrary institution ID and test credentials. The created `processor_token` corresponds to a new Sandbox Item. You can then use this `processor_token` with the `/processor/` API endpoints in Sandbox. You can also use `/sandbox/processor_token/create` with the [`user_custom` test username](https://plaid.com/docs/sandbox/user-custom) to generate a test account with custom data.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().createProcessorToken(
    SandboxProcessorTokenCreateRequest
        .builder()
        .institutionId("institution_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**institutionId:** `String` — The ID of the institution the Item will be associated with
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<SandboxProcessorTokenCreateRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.createPublicToken(request) -> SandboxPublicTokenCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/sandbox/public_token/create` endpoint to create a valid `public_token`  for an arbitrary institution ID, initial products, and test credentials. The created `public_token` maps to a new Sandbox Item. You can then call `/item/public_token/exchange` to exchange the `public_token` for an `access_token` and perform all API actions. `/sandbox/public_token/create` can also be used with the [`user_custom` test username](https://plaid.com/docs/sandbox/user-custom) to generate a test account with custom data, or with Plaid's [pre-populated Sandbox test accounts](https://plaid.com/docs/sandbox/test-credentials/).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().createPublicToken(
    SandboxPublicTokenCreateRequest
        .builder()
        .institutionId("institution_id")
        .initialProducts(
            Arrays.asList(Products.ASSETS)
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**institutionId:** `String` — The ID of the institution the Item will be associated with
    
</dd>
</dl>

<dl>
<dd>

**initialProducts:** `List<Products>` — The products to initially pull for the Item. May be any products that the specified `institution_id` supports. This array may not be empty.
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<SandboxPublicTokenCreateRequestOptions>` 
    
</dd>
</dl>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.fireItemWebhook(request) -> SandboxItemFireWebhookResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/sandbox/item/fire_webhook` endpoint is used to test that code correctly handles webhooks. This endpoint can trigger the following webhooks:

`DEFAULT_UPDATE`: Webhook to be fired for a given Sandbox Item simulating a default update event for the respective product as specified with the `webhook_type` in the request body. Valid Sandbox `DEFAULT_UPDATE` webhook types include: `AUTH`, `IDENTITY`, `TRANSACTIONS`, `INVESTMENTS_TRANSACTIONS`, `LIABILITIES`, `HOLDINGS`. If the Item does not support the product, a `SANDBOX_PRODUCT_NOT_ENABLED` error will result.

`HISTORICAL_UPDATE`: Investments webhook to be fired for a given Sandbox Item simulating the completion of a background pull of its investment transaction history. `webhook_type` must be `INVESTMENTS_TRANSACTIONS`, and the webhook reports 0 new and 0 cancelled investment transactions. If the Item does not support Investments, a `SANDBOX_PRODUCT_NOT_ENABLED` error will result.

`NEW_ACCOUNTS_AVAILABLE`: Fired to indicate that a new account is available on the Item and you can launch update mode to request access to it.

`SMS_MICRODEPOSITS_VERIFICATION`: Fired when a given Same-Day Micro-deposit Item is verified via SMS verification.

`LOGIN_REPAIRED`: Fired when an Item recovers from the `ITEM_LOGIN_REQUIRED` without the user going through update mode in your app.

`PENDING_DISCONNECT`: Fired when an Item will stop working in the near future (e.g. due to a planned bank migration) and must be sent through update mode to continue working.

`CONSENT_UPDATED`: Fired when the user changes the consent duration at their institution and the Item's `consent_expiration_time` changes. The payload's `consent_expiration_time` is the Item's, or one year from the time the webhook is fired if the Item has none.

`PENDING_EXPIRATION`: Fired when an Item's access consent is expiring in 7 days, for Items at institutions in Europe (including the UK). The payload's `consent_expiration_time` is the Item's, or 7 days from the time the webhook is fired if the Item has none.

`RECURRING_TRANSACTIONS_UPDATE`: Recurring Transactions webhook to be fired for a given Sandbox Item. If your client is not enabled for Recurring Transactions, a `SANDBOX_PRODUCT_NOT_ENABLED` error will result.

`SYNC_UPDATES_AVAILABLE`: Transactions webhook to be fired for a given Sandbox Item.  If your client is not enabled for Transactions, a `SANDBOX_PRODUCT_NOT_ENABLED` error will result.

`PRODUCT_READY`: Assets webhook to be fired when a given asset report has been successfully generated. If the Item does not support Assets, a `SANDBOX_PRODUCT_NOT_ENABLED` error will result.

`ERROR`: Assets webhook to be fired when asset report generation has failed. If the Item does not support Assets, a `SANDBOX_PRODUCT_NOT_ENABLED` error will result.

`USER_PERMISSION_REVOKED`: Indicates an end user has revoked the permission that they previously granted to access an Item. May not always fire upon revocation, as some institutions' consent portals do not trigger this webhook. Upon receiving this webhook, it is recommended to delete any stored data from Plaid associated with the account or Item.

`USER_ACCOUNT_REVOKED`: Fired when an end user has revoked access to their account on the Data Provider's portal. This webhook is currently sent only for Chase, PNC, and Truist Items, but may be sent in the future for other financial institutions. Upon receiving this webhook, it is recommended to delete any stored data from Plaid associated with the account or Item.

Note that this endpoint is provided for developer ease-of-use and is not required for testing webhooks; webhooks will also fire in Sandbox under the same conditions that they would in Production (except for webhooks of type `TRANSFER`).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().fireItemWebhook(
    SandboxItemFireWebhookRequest
        .builder()
        .accessToken("access_token")
        .webhookCode(SandboxItemFireWebhookRequestWebhookCode.DEFAULT_UPDATE)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**webhookType:** `Optional<WebhookType>` 
    
</dd>
</dl>

<dl>
<dd>

**webhookCode:** `SandboxItemFireWebhookRequestWebhookCode` — The webhook codes that can be fired by this test endpoint.
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<SandboxItemFireWebhookRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.fireUserWebhook(request) -> SandboxUserFireWebhookResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/sandbox/user/fire_webhook` functions the same as `/sandbox/item/fire_webhook`, but fires webhooks associated with a user rather than an Item. This endpoint can trigger the following webhooks:

`USER_CHECK_REPORT_READY`: Fired when a Check Report is ready to be retrieved.

`USER_CHECK_REPORT_FAILED`: Fired when a Check Report has failed to generate.

`CHECK_REPORT_READY` / `CHECK_REPORT_FAILED`: The equivalents of the above for integrations that predate the [New User APIs](https://plaid.com/docs/api/users/user-apis).

Note that this endpoint is provided for developer ease-of-use and is not required for testing webhooks; webhooks will also fire in Sandbox under the same conditions that they would in Production.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().fireUserWebhook(
    SandboxUserFireWebhookRequest
        .builder()
        .webhookType(SandboxUserFireWebhookType.CHECK_REPORT)
        .webhookCode(SandboxUserFireWebhookCode.USER_CHECK_REPORT_READY)
        .webhook("webhook")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**webhookType:** `SandboxUserFireWebhookType` 
    
</dd>
</dl>

<dl>
<dd>

**webhookCode:** `SandboxUserFireWebhookCode` 
    
</dd>
</dl>

<dl>
<dd>

**webhook:** `String` — The destination URL that the test webhook will be sent to.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.resetItemLogin(request) -> SandboxItemResetLoginResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/sandbox/item/reset_login` forces an Item into an `ITEM_LOGIN_REQUIRED` state in order to simulate an Item whose login is no longer valid. This makes it easy to test Link's [update mode](https://plaid.com/docs/link/update-mode) flow in the Sandbox environment.  After calling `/sandbox/item/reset_login`, you can then use Plaid Link update mode to restore the Item to a good state. An `ITEM_LOGIN_REQUIRED` webhook will also be fired after a call to this endpoint, if one is associated with the Item.
In the Sandbox, Items will transition to an `ITEM_LOGIN_REQUIRED` error state automatically after 30 days, even if this endpoint is not called.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().resetItemLogin(
    SandboxItemResetLoginRequest
        .builder()
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.seedItemApplication(request) -> SandboxItemApplicationSeedResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/sandbox/item/application/seed` creates a test connected application on an existing Permissions Manager Item's login. The seeded application will appear in subsequent calls to `/item/application/list`.

The `access_token` must belong to a Permissions Manager Item created via `/item/import` in Sandbox. The `application_id` identifies the application to seed as a connected app. To disconnect a seeded application, use `/item/application/unlink`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().seedItemApplication(
    SandboxItemApplicationSeedRequest
        .builder()
        .accessToken("access_token")
        .applicationId("application_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**applicationId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.seedFdxConsent(request) -> SandboxFdxConsentSeedResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/sandbox/fdx/consent/seed` creates a test FDX consent grant (and a backing Item) for a data provider's customer in Sandbox, so the FDX Consent API endpoints can be exercised end-to-end without a live data provider connection.

`customer_id` is the data provider's identifier for the end user and `application_id` identifies the data recipient application the consent is granted to; both are required. Optionally provide `consent_id` (a UUIDv4) to control the seeded grant's identifier; one is generated when omitted. The seeded grant is returned by `/fdx/consents` and `/fdx/consents/{consentId}`, and can be revoked via `/fdx/consents/{consentId}/revocation`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().seedFdxConsent(
    SandboxFdxConsentSeedRequest
        .builder()
        .customerId("customer_id")
        .applicationId("application_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**customerId:** `String` — The data provider's identifier for the end user to associate the seeded consent grant with.
    
</dd>
</dl>

<dl>
<dd>

**applicationId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**consentId:** `Optional<String>` — Optional UUIDv4 identifier for the seeded consent grant. If omitted, one is generated. Seeding fails if a grant with this identifier already exists.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.setItemVerificationStatus(request) -> SandboxItemSetVerificationStatusResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/sandbox/item/set_verification_status` endpoint can be used to change the verification status of an Item in the Sandbox in order to simulate the Automated Micro-deposit flow.

For more information on testing Automated Micro-deposits in Sandbox, see [Auth full coverage testing](https://plaid.com/docs/auth/coverage/testing#).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().setItemVerificationStatus(
    SandboxItemSetVerificationStatusRequest
        .builder()
        .accessToken("access_token")
        .accountId("account_id")
        .verificationStatus(SandboxItemSetVerificationStatusRequestVerificationStatus.AUTOMATICALLY_VERIFIED)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**accountId:** `String` — The `account_id` of the account whose verification status is to be modified
    
</dd>
</dl>

<dl>
<dd>

**verificationStatus:** `SandboxItemSetVerificationStatusRequestVerificationStatus` — The verification status to set the account to.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.resetUserLogin(request) -> SandboxUserResetLoginResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/sandbox/user/reset_login` functions the same as `/sandbox/item/reset_login`, but will modify Items related to a User. This endpoint forces each Item into an `ITEM_LOGIN_REQUIRED` state in order to simulate an Item whose login is no longer valid. This makes it easy to test Link's [update mode](https://plaid.com/docs/link/update-mode) flow in the Sandbox environment.  After calling `/sandbox/user/reset_login`, you can then use Plaid Link update mode to restore Items associated with the User to a good state. An `ITEM_LOGIN_REQUIRED` webhook will also be fired after a call to this endpoint, if one is associated with the Item.
In the Sandbox, Items will transition to an `ITEM_LOGIN_REQUIRED` error state automatically after 30 days, even if this endpoint is not called.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().resetUserLogin(
    SandboxUserResetLoginRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**itemIds:** `Optional<List<String>>` — An array of `item_id`s associated with the User to be reset.  If empty or `null`, this field will default to resetting all Items associated with the User.
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.simulateBankTransfer(request) -> SandboxBankTransferSimulateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/sandbox/bank_transfer/simulate` endpoint to simulate a bank transfer event in the Sandbox environment.  Note that while an event will be simulated and will appear when using endpoints such as `/bank_transfer/event/sync` or `/bank_transfer/event/list`, no transactions will actually take place and funds will not move between accounts, even within the Sandbox.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().simulateBankTransfer(
    SandboxBankTransferSimulateRequest
        .builder()
        .bankTransferId("bank_transfer_id")
        .eventType("event_type")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**bankTransferId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**eventType:** `String` 

The asynchronous event to be simulated. May be: `posted`, `failed`, or `reversed`.

An error will be returned if the event type is incompatible with the current transfer status. Compatible status --> event type transitions include:

`pending` --> `failed`

`pending` --> `posted`

`posted` --> `reversed`
    
</dd>
</dl>

<dl>
<dd>

**failureReason:** `Optional<BankTransferFailure>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.simulateTransferSweep(request) -> SandboxTransferSweepSimulateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/sandbox/transfer/sweep/simulate` endpoint to create a sweep and associated events in the Sandbox environment. Upon calling this endpoint, all transfers with a sweep status of `swept` will become `swept_settled`, all `posted` or `pending` transfers with a sweep status of `unswept` will become `swept`, and all `returned` transfers with a sweep status of `swept` will become `return_swept`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().simulateTransferSweep(
    SandboxTransferSweepSimulateRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**testClockId:** `Optional<String>` — Plaid's unique identifier for a test clock. If provided, the sweep to be simulated is created on the day of the `virtual_time` on the `test_clock`. If the date of `virtual_time` is on weekend or a federal holiday, the next available banking day is used.
    
</dd>
</dl>

<dl>
<dd>

**webhook:** `Optional<String>` — The webhook URL to which a `TRANSFER_EVENTS_UPDATE` webhook should be sent.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.simulateTransfer(request) -> SandboxTransferSimulateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/sandbox/transfer/simulate` endpoint to simulate a transfer event in the Sandbox environment. The event will appear when using endpoints such as `/transfer/event/sync` or `/transfer/event/list`, and Plaid Ledger balances will change as they would for the same event in Production. The balance of the end user's account will not change, and no transaction will be added to that account.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().simulateTransfer(
    SandboxTransferSimulateRequest
        .builder()
        .transferId("transfer_id")
        .eventType("event_type")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**transferId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**testClockId:** `Optional<String>` — Plaid's unique identifier for a test clock. If provided, the event to be simulated is created at the `virtual_time` on the provided `test_clock`.
    
</dd>
</dl>

<dl>
<dd>

**eventType:** `String` 

The asynchronous event to be simulated. May be: `posted`, `settled`, `failed`, `funds_available`, or `returned`.

An error will be returned if the event type is incompatible with the current transfer status. Compatible status --> event type transitions include:

`pending` --> `failed`

`pending` --> `posted`

`posted` --> `returned`

`posted` --> `settled`

`settled` --> `funds_available` (only applicable to ACH debits.)
    
</dd>
</dl>

<dl>
<dd>

**failureReason:** `Optional<TransferFailure>` 
    
</dd>
</dl>

<dl>
<dd>

**webhook:** `Optional<String>` — The webhook URL to which a `TRANSFER_EVENTS_UPDATE` webhook should be sent.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.simulateTransferRefund(request) -> SandboxTransferRefundSimulateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/sandbox/transfer/refund/simulate` endpoint to simulate a refund event in the Sandbox environment. The event will appear when using endpoints such as `/transfer/event/sync` or `/transfer/event/list`, and Plaid Ledger balances will change as they would for the same event in Production. The balance of the end user's account will not change, and no transaction will be added to that account.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().simulateTransferRefund(
    SandboxTransferRefundSimulateRequest
        .builder()
        .refundId("refund_id")
        .eventType("event_type")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**refundId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**testClockId:** `Optional<String>` — Plaid's unique identifier for a test clock. If provided, the event to be simulated is created at the `virtual_time` on the provided `test_clock`.
    
</dd>
</dl>

<dl>
<dd>

**eventType:** `String` 

The asynchronous event to be simulated. May be: `refund.posted`, `refund.settled`, `refund.failed`, or `refund.returned`.

An error will be returned if the event type is incompatible with the current refund status. Compatible status --> event type transitions include:

`refund.pending` --> `refund.failed`

`refund.pending` --> `refund.posted`

`refund.posted` --> `refund.returned`

`refund.posted` --> `refund.settled`

`refund.posted` events can only be simulated if the refunded transfer has been transitioned to settled. This mimics the ordering of events in Production.
    
</dd>
</dl>

<dl>
<dd>

**failureReason:** `Optional<TransferFailure>` 
    
</dd>
</dl>

<dl>
<dd>

**webhook:** `Optional<String>` — The webhook URL to which a `TRANSFER_EVENTS_UPDATE` webhook should be sent.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.simulateTransferLedgerAvailable(request) -> SandboxTransferLedgerSimulateAvailableResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/sandbox/transfer/ledger/simulate_available` endpoint to simulate converting pending balance to available balance for all originators in the Sandbox environment.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().simulateTransferLedgerAvailable(
    SandboxTransferLedgerSimulateAvailableRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**ledgerId:** `Optional<String>` — Specify which ledger balance to simulate converting pending balance to available balance. If this field is left blank, pending balance is converted to available balance for all of your ledgers (or all of the given originator's ledgers).
    
</dd>
</dl>

<dl>
<dd>

**originatorClientId:** `Optional<String>` — Client ID of the end customer (i.e. the originator). Only applicable to Transfer for Platforms customers.
    
</dd>
</dl>

<dl>
<dd>

**testClockId:** `Optional<String>` — Plaid's unique identifier for a test clock. If provided, only the pending balance that is due before the `virtual_time` on the test clock will be converted.
    
</dd>
</dl>

<dl>
<dd>

**webhook:** `Optional<String>` — The webhook URL to which a `TRANSFER_EVENTS_UPDATE` webhook should be sent.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.simulateTransferLedgerDeposit(request) -> SandboxTransferLedgerDepositSimulateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/sandbox/transfer/ledger/deposit/simulate` endpoint to simulate a ledger deposit event in the Sandbox environment.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().simulateTransferLedgerDeposit(
    SandboxTransferLedgerDepositSimulateRequest
        .builder()
        .sweepId("sweep_id")
        .eventType(TransferLedgerSweepSimulateEventType.SWEEP_POSTED)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**sweepId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**eventType:** `TransferLedgerSweepSimulateEventType` 
    
</dd>
</dl>

<dl>
<dd>

**failureReason:** `Optional<TransferFailure>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.simulateTransferLedgerWithdraw(request) -> SandboxTransferLedgerWithdrawSimulateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/sandbox/transfer/ledger/withdraw/simulate` endpoint to simulate a ledger withdraw event in the Sandbox environment.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().simulateTransferLedgerWithdraw(
    SandboxTransferLedgerWithdrawSimulateRequest
        .builder()
        .sweepId("sweep_id")
        .eventType(TransferLedgerSweepSimulateEventType.SWEEP_POSTED)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**sweepId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**eventType:** `TransferLedgerSweepSimulateEventType` 
    
</dd>
</dl>

<dl>
<dd>

**failureReason:** `Optional<TransferFailure>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.fireTransferWebhook(request) -> SandboxTransferFireWebhookResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/sandbox/transfer/fire_webhook` endpoint to manually trigger a `TRANSFER_EVENTS_UPDATE` webhook in the Sandbox environment.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().fireTransferWebhook(
    SandboxTransferFireWebhookRequest
        .builder()
        .webhook("webhook")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**webhook:** `String` — The URL to which the webhook should be sent.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.createTransferTestClock(request) -> SandboxTransferTestClockCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/sandbox/transfer/test_clock/create` endpoint to create a `test_clock` in the Sandbox environment.

A test clock object represents an independent timeline and has a `virtual_time` field indicating the current timestamp of the timeline. Test clocks are used for testing recurring transfers in Sandbox.

A test clock can be associated with up to 5 recurring transfers.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().createTransferTestClock(
    SandboxTransferTestClockCreateRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**virtualTime:** `Optional<OffsetDateTime>` — The virtual timestamp on the test clock. If not provided, the current timestamp will be used. This will be of the form `2006-01-02T15:04:05Z`.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.advanceTransferTestClock(request) -> SandboxTransferTestClockAdvanceResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/sandbox/transfer/test_clock/advance` endpoint to advance a `test_clock` in the Sandbox environment.

A test clock object represents an independent timeline and has a `virtual_time` field indicating the current timestamp of the timeline. A test clock can be advanced by incrementing `virtual_time`, but may never go back to a lower `virtual_time`.

If a test clock is advanced, we will simulate the changes that ought to occur during the time that elapsed.

For example, a client creates a weekly recurring transfer with a test clock set at t. When the client advances the test clock by setting `virtual_time` = t + 15 days, 2 new originations should be created, along with the webhook events.

The advancement of the test clock from its current `virtual_time` should be limited such that there are no more than 20 originations resulting from the advance operation on each `recurring_transfer` associated with the `test_clock`.

For example, if the recurring transfer associated with this test clock originates once every 4 weeks, you can advance the `virtual_time` up to 80 weeks on each API call.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().advanceTransferTestClock(
    SandboxTransferTestClockAdvanceRequest
        .builder()
        .testClockId("test_clock_id")
        .newVirtualTime(OffsetDateTime.parse("2024-01-15T09:30:00Z"))
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**testClockId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**newVirtualTime:** `OffsetDateTime` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.getTransferTestClock(request) -> SandboxTransferTestClockGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/sandbox/transfer/test_clock/get` endpoint to get a `test_clock` in the Sandbox environment.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().getTransferTestClock(
    SandboxTransferTestClockGetRequest
        .builder()
        .testClockId("test_clock_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**testClockId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.listTransferTestClocks(request) -> SyncPagingIterable&amp;lt;TransferTestClock&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/sandbox/transfer/test_clock/list` endpoint to see a list of all your test clocks in the Sandbox environment, by descending `virtual_time`. Results are paginated; use the `count` and `offset` query parameters to retrieve the desired test clocks.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().listTransferTestClocks(
    SandboxTransferTestClockListRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**startVirtualTime:** `Optional<OffsetDateTime>` — The start virtual timestamp of test clocks to return. This should be in RFC 3339 format (i.e. `2019-12-06T22:35:49Z`)
    
</dd>
</dl>

<dl>
<dd>

**endVirtualTime:** `Optional<OffsetDateTime>` — The end virtual timestamp of test clocks to return. This should be in RFC 3339 format (i.e. `2019-12-06T22:35:49Z`)
    
</dd>
</dl>

<dl>
<dd>

**count:** `Optional<Integer>` — The maximum number of test clocks to return.
    
</dd>
</dl>

<dl>
<dd>

**offset:** `Optional<Integer>` — The number of test clocks to skip before returning results.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.resetPaymentProfileLogin(request) -> SandboxPaymentProfileResetLoginResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/sandbox/payment_profile/reset_login` forces a Payment Profile into a state where the login is no longer valid. This makes it easy to test update mode for Payment Profile in the Sandbox environment.

 After calling `/sandbox/payment_profile/reset_login`, calls to the `/transfer/authorization/create` with the Payment Profile will result in a `decision_rationale` `PAYMENT_PROFILE_LOGIN_REQUIRED`. You can then use update mode for Payment Profile to restore it into a good state.

 In order to invoke this endpoint, you must first [create a Payment Profile](https://plaid.com/docs/transfer/add-to-app/#create-a-payment-profile-optional) and [go through the Link flow](https://plaid.com/docs/transfer/add-to-app/#create-a-link-token).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().resetPaymentProfileLogin(
    SandboxPaymentProfileResetLoginRequest
        .builder()
        .paymentProfileToken("payment_profile_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**paymentProfileToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.simulatePayment(request) -> SandboxPaymentSimulateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/sandbox/payment/simulate` endpoint to simulate various payment events in the Sandbox environment. This endpoint will trigger the corresponding payment status webhook.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().simulatePayment(
    SandboxPaymentSimulateRequest
        .builder()
        .paymentId("payment_id")
        .webhook("webhook")
        .status("status")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**paymentId:** `String` — The ID of the payment to simulate
    
</dd>
</dl>

<dl>
<dd>

**webhook:** `String` — The webhook URL to use for any payment events triggered by the simulated status change. Used only if the payment is not yet associated with an Item; otherwise, events are sent to the Item's webhook.
    
</dd>
</dl>

<dl>
<dd>

**status:** `String` 

The status to set the payment to.

Valid statuses include:
- `PAYMENT_STATUS_INITIATED`
- `PAYMENT_STATUS_INSUFFICIENT_FUNDS`
- `PAYMENT_STATUS_FAILED`
- `PAYMENT_STATUS_EXECUTED`
- `PAYMENT_STATUS_SETTLED`
- `PAYMENT_STATUS_CANCELLED`
- `PAYMENT_STATUS_REJECTED`
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.fireBankTransferWebhook(request) -> SandboxBankTransferFireWebhookResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/sandbox/bank_transfer/fire_webhook` endpoint to manually trigger a Bank Transfers webhook in the Sandbox environment.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().fireBankTransferWebhook(
    SandboxBankTransferFireWebhookRequest
        .builder()
        .webhook("webhook")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**webhook:** `String` — The URL to which the webhook should be sent.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.fireIncomeWebhook(request) -> SandboxIncomeFireWebhookResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/sandbox/income/fire_webhook` endpoint to manually trigger a Payroll or Document Income webhook in the Sandbox environment.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().fireIncomeWebhook(
    SandboxIncomeFireWebhookRequest
        .builder()
        .itemId("item_id")
        .webhook("webhook")
        .webhookCode(SandboxIncomeWebhookFireRequestWebhookCode.INCOME_VERIFICATION)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**itemId:** `String` — The Item ID associated with the verification.
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` — The user identifier to include in the test webhook. For `USER_INCOME_VERIFICATION` and `USER_INCOME_VERIFICATION_RISK_SIGNALS`, use the `user_id` returned by `/user/create`, which begins with `usr_`. For `INCOME_VERIFICATION` and `INCOME_VERIFICATION_RISK_SIGNALS`, use the legacy webhook `user_id` associated with the user token.
    
</dd>
</dl>

<dl>
<dd>

**webhook:** `String` — The URL to which the webhook should be sent.
    
</dd>
</dl>

<dl>
<dd>

**verificationStatus:** `Optional<SandboxIncomeFireWebhookRequestVerificationStatus>` 

Required when `webhook_code` is `INCOME_VERIFICATION` or `USER_INCOME_VERIFICATION`.

`VERIFICATION_STATUS_PROCESSING_COMPLETE`: The income verification status processing has completed. If the user uploaded multiple documents, this webhook will fire when all documents have finished processing. Call the `/income/verification/paystubs/get` endpoint and check the document metadata to see which documents were successfully parsed.

`VERIFICATION_STATUS_PROCESSING_FAILED`: A failure occurred when attempting to process the verification documentation.

`VERIFICATION_STATUS_DOCUMENT_REJECTED`: The documentation was rejected.
    
</dd>
</dl>

<dl>
<dd>

**webhookCode:** `SandboxIncomeWebhookFireRequestWebhookCode` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.fireBankIncomeWebhook(request) -> SandboxBankIncomeFireWebhookResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/sandbox/bank_income/fire_webhook` endpoint to manually trigger a Bank Income webhook in the Sandbox environment.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().fireBankIncomeWebhook(
    SandboxBankIncomeFireWebhookRequest
        .builder()
        .webhookCode(SandboxBankIncomeWebhookFireRequestWebhookCode.BANK_INCOME_REFRESH_UPDATE)
        .webhookFields(
            SandboxBankIncomeWebhookFireRequestWebhookFields
                .builder()
                .userId("user_id")
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**webhookOverride:** `Optional<String>` — The URL to which the webhook should be sent. If provided, this will override the URL set in the dashboard.
    
</dd>
</dl>

<dl>
<dd>

**webhookCode:** `SandboxBankIncomeWebhookFireRequestWebhookCode` 
    
</dd>
</dl>

<dl>
<dd>

**webhookFields:** `SandboxBankIncomeWebhookFireRequestWebhookFields` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.updateCraCashflowUpdates(request) -> SandboxCraCashflowUpdatesUpdateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/sandbox/cra/cashflow_updates/update` endpoint to manually trigger an update for the legacy Cash Flow Updates product in the Sandbox environment. To simulate a report generation for a CRA Servicing subscription, use `/sandbox/cra/servicing/simulate`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().updateCraCashflowUpdates(
    SandboxCraCashflowUpdatesUpdateRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**webhookCodes:** `Optional<List<CashFlowUpdatesEventWebhookCodes>>` — Webhook codes corresponding to the Cash Flow Updates events to be simulated.
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.simulateCraServicing(request) -> SandboxCraServicingSimulateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/sandbox/cra/servicing/simulate` endpoint to simulate a report update for a CRA Servicing subscription in the Sandbox environment. The endpoint seeds a report, returns a `report_id` that can be fetched via `/cra/report/get` with `decision_stage` set to `SERVICING`, and fires a `CRA_REPORT_UPDATED` webhook, mirroring the notification a live subscription would emit.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().simulateCraServicing(
    SandboxCraServicingSimulateRequest
        .builder()
        .subscriptionId("subscription_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**subscriptionId:** `String` — The Servicing subscription to simulate an update for. Upon calling this endpoint, Plaid will simulate a report creation for all products referenced by this subscription ID.
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` — The user to simulate an update for, in place of a `subscription_id`.
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<SandboxCraServicingSimulateRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.sandbox.selectOauthAccounts(request) -> Map&amp;lt;String, Object&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Save the selected accounts when connecting to the Platypus OAuth institution
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.sandbox().selectOauthAccounts(
    SandboxOauthSelectAccountsRequest
        .builder()
        .oauthStateId("oauth_state_id")
        .accounts(
            Arrays.asList("accounts")
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**oauthStateId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**accounts:** `List<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## CashflowReport
<details><summary><code>client.cashflowReport.refresh(request) -> CashflowReportRefreshResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/cashflow_report/refresh` is an endpoint that initiates an on-demand extraction to fetch the newest transactions for an Item (given an `item_id`). The Item must already have Cashflow Report added as a product in order to call `/cashflow_report/refresh`.

After calling `/cashflow_report/refresh`, Plaid will fire a webhook `CASHFLOW_REPORT_READY` alerting clients that new transactions data can then be ingested via `/cashflow_report/get` or the webhook will contain an error code informing there was an error in refreshing transactions data.

As this endpoint triggers a synchronous request for fresh data, latency may be higher than for other Plaid endpoints (typically less than 10 seconds, but up to 30 seconds or more). If you encounter errors, you may find it necessary to adjust your timeout period for requests.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.cashflowReport().refresh(
    CashflowReportRefreshRequest
        .builder()
        .accessToken("access_token")
        .daysRequested(1)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**daysRequested:** `Integer` — Number of days to retrieve transactions data for (1 to 730)
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.cashflowReport.get(request) -> CashflowReportGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/cashflow_report/get` endpoint retrieves transactions data associated with an Item. Transactions data is standardized across financial institutions.
Transactions are returned in reverse-chronological order, and the sequence of transaction ordering is stable and will not shift. Transactions are not immutable and can also be removed altogether by the institution; a removed transaction will no longer appear in `/cashflow_report/get`.  For more details, see [Pending and posted transactions](https://plaid.com/docs/transactions/transactions-data/#pending-and-posted-transactions).
Due to the potentially large number of transactions associated with an Item, results are paginated. Manipulate the `count` and `cursor` parameters in conjunction with the `has_more` response body field to fetch all available transactions.
Note that data isn't likely to be immediately available to `/cashflow_report/get`. Plaid will begin to prepare transactions data upon Item link, if Link was initialized with `cashflow_report`, or if it wasn't, upon the first call to `/cashflow_report/refresh`. To be alerted when transaction data is ready to be fetched, listen for the `CASHFLOW_REPORT_READY` webhook.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.cashflowReport().get(
    CashflowReportGetRequest
        .builder()
        .accessToken("access_token")
        .daysRequested(1)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**daysRequested:** `Integer` — Number of days to retrieve transactions data for (1 to 730)
    
</dd>
</dl>

<dl>
<dd>

**count:** `Optional<Integer>` — Number of transactions to fetch per call
    
</dd>
</dl>

<dl>
<dd>

**cursor:** `Optional<String>` — The cursor value represents the last update requested. Pass in the empty string "" in the first call.
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<CashflowReportGetRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.cashflowReport.getTransactions(request) -> CashflowReportTransactionsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/cashflow_report/transactions/get` endpoint retrieves transactions data associated with an Item. Transactions data is standardized across financial institutions.
Transactions are returned in reverse-chronological order, and the sequence of transaction ordering is stable and will not shift. Transactions are not immutable and can also be removed altogether by the institution; a removed transaction will no longer appear in `/cashflow_report/transactions/get`.  For more details, see [Pending and posted transactions](https://plaid.com/docs/transactions/transactions-data/#pending-and-posted-transactions).
Due to the potentially large number of transactions associated with an Item, results are paginated. Manipulate the `count` and `cursor` parameters in conjunction with the `has_more` response body field to fetch all available transactions.
Note that data isn't likely to be immediately available to `/cashflow_report/transactions/get`. Plaid will begin to prepare transactions data upon Item link, if Link was initialized with `cashflow_report`, or if it wasn't, upon the first call to `/cashflow_report/refresh`. To be alerted when transaction data is ready to be fetched, listen for the `CASHFLOW_REPORT_READY` webhook.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.cashflowReport().getTransactions(
    CashflowReportTransactionsGetRequest
        .builder()
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**count:** `Optional<Integer>` — Number of transactions to fetch per call
    
</dd>
</dl>

<dl>
<dd>

**cursor:** `Optional<String>` — The cursor value represents the last update requested. Pass in the empty string "" in the first call.
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<CashflowReportTransactionsGetRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.cashflowReport.getInsights(request) -> CashflowReportInsightsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/cashflow_report/insights/get` endpoint retrieves insights data associated with an Item. Insights are only calculated on credit and depository accounts.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.cashflowReport().getInsights(
    CashflowReportInsightsGetRequest
        .builder()
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## User
<details><summary><code>client.user.refreshTransactions(request) -> UserTransactionsRefreshResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/user/transactions/refresh` is an optional endpoint that initiates an on-demand extraction to fetch the newest transactions for a User using the Transactions bundle.
This bundle refreshes only the Transactions product data.
This endpoint is for clients who use the Transactions Insights bundle and want to proactively update all linked Items under a user.
The refresh may succeed or fail on a per-Item basis. Use the `results` array in the response to understand the outcome for each Item.

This endpoint is distinct from `/transactions/refresh`, which triggers a refresh for a single Item. Use `/user/transactions/refresh` to target all Items for a user instead.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.user().refreshTransactions(
    UserTransactionsRefreshRequest
        .builder()
        .userId("usr_8c3ZbDBYjaqUXZ")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `String` — A Plaid-generated ID that identifies the end user.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.user.refreshFinancialData(request) -> UserFinancialDataRefreshResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/user/financial_data/refresh` is an optional endpoint that initiates an on-demand extraction to fetch the newest transactions for a User using the Financial Insights bundle.
This bundle refreshes the Transactions and Investments product data.
This endpoint is for clients who use the Financial Insights bundle and want to proactively update all linked Items under a user.
The refresh may succeed or fail on a per-Item basis. Use the `results` array in the response to understand the outcome for each Item.

This endpoint is distinct from `/transactions/refresh`, which triggers a refresh for a single Item. Use `/user/financial_data/refresh` to target all Items for a user instead.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.user().refreshFinancialData(
    UserFinancialDataRefreshRequest
        .builder()
        .userId("usr_8c3ZbDBYjaqUXZ")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `String` — A Plaid-generated ID that identifies the end user.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.user.create(request) -> UserCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

For Plaid products and flows that use the user object, `/user/create` provides you a single token to access all data associated with the user. You must call this endpoint before calling `/link/token/create` if you are using any of the following: Plaid Check, Income Verification, Multi-Item Link, or Plaid Protect (Identity). If you are using Plaid Protect Link session scoring, you do not need to call `/user/create` first; Plaid will resolve or create the user when `user.client_user_id` is provided in `/link/token/create`.
For customers who began using this endpoint on or after December 10, 2025, this endpoint takes a `client_user_id` and an `identity` object and will return a `user_id`. For customers who began using it before that date, the endpoint takes a `client_user_id` and a `consumer_report_user_identity` object and will return a `user_token` and `user_id`. For more details, see [New User APIs](https://plaid.com/docs/api/users/user-apis).
In order to create a Plaid Check Consumer Report for a user, or to use Payment Initiation, Variable Recurring Payments, or Virtual Accounts, the `identity` (new) or `consumer_report_user_identity` (legacy) object must be present. If it is not provided during the `/user/create` call, it can be added later by calling `/user/update`.


When using Payment Initiation, Variable Recurring Payments, or Virtual Accounts, the `identity` object must contain a `name` and either an email address or a phone number.


In order to generate a Plaid Check Consumer Report, the following `identity` fields, at minimum, are required and must be non-empty: `name`, `date_of_birth`, `emails`, `phone_numbers`, and `addresses` (with at least one email, phone number, and address designated as `primary`). Plaid Check Consumer Reports can only be created for US-based users; the user's address country must be `US`. If creating a report for sharing with a GSE such as Fannie or Freddie, the user's full SSN must be provided via the `id_numbers` field. Providing at least a partial SSN is also strongly recommended for all use cases, since it improves the accuracy of matching user records during compliance processes such as file disclosure, dispute, or security freeze requests.


When using Plaid Protect, it is highly recommended that you provide an `identity` object to better identify and block fraud across your Link sessions.


Plaid will normalize identity fields before storing them and utilize the same identity across different user-based products.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.user().create(
    UserCreateRequest
        .builder()
        .clientUserId("client_user_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**plaidNewUserApiEnabled:** `Optional<Boolean>` — The HTTP header used in API requests to determine which set of User APIs to invoke: the legacy CRA version or the new User API version.
    
</dd>
</dl>

<dl>
<dd>

**clientUserId:** `String` — A unique ID representing the end user. Maximum of 128 characters. Typically this will be a user ID number from your application. Personally identifiable information, such as an email address or phone number, should not be used in the `client_user_id`.
    
</dd>
</dl>

<dl>
<dd>

**identity:** `Optional<ClientUserIdentity>` 
    
</dd>
</dl>

<dl>
<dd>

**endCustomer:** `Optional<String>` — A unique ID representing a CRA reseller's end customer. Maximum of 128 characters.
    
</dd>
</dl>

<dl>
<dd>

**consumerReportUserIdentity:** `Optional<ConsumerReportUserIdentity>` 
    
</dd>
</dl>

<dl>
<dd>

**withUpgradedUser:** `Optional<Boolean>` — If your integration with the User API predates December 10, 2025, set this field to `true` to opt into the [New User APIs](https://plaid.com/docs/api/users/user-apis/). When enabled, you can use the `identity` field instead of `consumer_report_user_identity`.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.user.get(request) -> UserGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Get user details using a `user_id`. This endpoint only supports users that were created on the new user API flow, without a `user_token`. For more details, see [New User APIs](https://plaid.com/docs/api/users/user-apis).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.user().get(
    UserGetRequest
        .builder()
        .userId("user_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**plaidNewUserApiEnabled:** `Optional<Boolean>` — The HTTP header used in API requests to determine which set of User APIs to invoke: the legacy CRA version or the new User API version.
    
</dd>
</dl>

<dl>
<dd>

**userId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.user.removeIdentity(request) -> UserIdentityRemoveResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

This endpoint allows customers to explicitly purge identity/PII data provided to Plaid for a given user. This is not exposed to customers by default, as it is meant for special scenarios or requests, but Plaid is obligated to enable customers to delete PII provided to us.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.user().removeIdentity(
    UserIdentityRemoveRequest
        .builder()
        .userId("user_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**plaidNewUserApiEnabled:** `Optional<Boolean>` — The HTTP header used in API requests to determine which set of User APIs to invoke: the legacy CRA version or the new User API version.
    
</dd>
</dl>

<dl>
<dd>

**userId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.user.update(request) -> UserUpdateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

This endpoint updates user information for an existing `user_id` or `user_token`. If an existing `user_id` or `user_token` is missing fields required for a given use case (e.g. creating a Consumer Report) use `/user/update` to add values for those fields.

Identity updates use merge semantics: provided fields overwrite existing ones; omitted fields remain unchanged.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.user().update(
    UserUpdateRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**plaidNewUserApiEnabled:** `Optional<Boolean>` — The HTTP header used in API requests to determine which set of User APIs to invoke: the legacy CRA version or the new User API version.
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**identity:** `Optional<ClientUserIdentity>` 
    
</dd>
</dl>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**consumerReportUserIdentity:** `Optional<ConsumerReportUserIdentity>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.user.remove(request) -> UserRemoveResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/user/remove` deletes a `user_id` or `user_token` and associated information, including any Items associated with the user.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.user().remove(
    UserRemoveRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**plaidNewUserApiEnabled:** `Optional<Boolean>` — The HTTP header used in API requests to determine which set of User APIs to invoke: the legacy CRA version or the new User API version.
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.user.terminateProducts(request) -> UserProductsTerminateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Terminates Financial Management, Plaid Protect, and Servicing products associated with a `user_id`. Use this endpoint when offboarding a user or ending their subscriptions. Item access tokens are not required.

For Financial Management products, including Transactions, Liabilities, and Investments, this endpoint removes each associated Item that contains one of these products. Removal makes the Item inaccessible, initiates deletion of its product data, and terminates its per-Item subscription billing. The entire Item is removed, including access to any other products on that Item. To connect the accounts again, the user must complete Link to create a new Item.

If the user has at least one associated Item and every associated Item contains a Financial Management product, this endpoint also removes the associated Plaid user. The removed `user_id` can no longer be used to access the user.

For Plaid Protect, this endpoint terminates Protect products. For Servicing, it cancels the subscription and preserves CRA Items and historical data for future report requests.

To learn how terminating products affects billing, see [Billing](https://plaid.com/docs/account/billing/#subscription-fee).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.user().terminateProducts(
    UserProductsTerminateRequest
        .builder()
        .userId("usr_8c3ZbDBYjaqUXZ")
        .reasonCode(ProductsTerminateReasonCode.CONSUMER_ACCOUNT_CLOSED)
        .reasonNote("User closed account with client.")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**reasonCode:** `ProductsTerminateReasonCode` 
    
</dd>
</dl>

<dl>
<dd>

**reasonNote:** `Optional<String>` — Additional context or details about the reason for terminating user-based products. Personally identifiable information, such as an email address or phone number, should not be included in the `reason_note`.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.user.getTransferLimits(request) -> UserTransferLimitsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Retrieve the user's current Guaranteed ACH per-transaction limit and configured daily, weekly, and monthly ceilings. Amounts are returned as decimal strings in dollars with two decimal places and an ISO currency code. Access to this endpoint must be enabled for your client.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.user().getTransferLimits(
    UserTransferLimitsGetRequest
        .builder()
        .userId("user_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.user.getItems(request) -> UserItemsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Returns Items associated with a `user_id`, along with their corresponding statuses. Plaid associates an Item with a User when it has been successfully connected within a Link session initialized with that `user_id`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.user().getItems(
    UserItemsGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.user.associateItems(request) -> UserItemsAssociateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Associates Items with a `user_id`. If an Item is already associated with a different `user_id`, calling this endpoint will disassociate it from that User and reassociate it with the target User instead. A single request can associate up to 100 Items.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.user().associateItems(
    UserItemsAssociateRequest
        .builder()
        .userId("user_id")
        .itemIds(
            Arrays.asList("item_ids")
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**itemIds:** `List<String>` — An array of `item_id`s to be associated with the `user_id`.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.user.removeItems(request) -> UserItemsRemoveResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Removes specific Items associated with a user. It is equivalent to calling `/item/remove` on each Item individually, but supports use cases (such as Plaid Check) where access tokens are not available. All specified Items must belong to the user or the entire operation fails. Similar to `/item/remove`, this deletes Item product data and terminates billing on the Item's products. Once removed, Items cannot be reconnected without going through Link again.
This endpoint is not intended to remove all data for a user, as it will only remove Items and no other data for the user. If the user has any user-based recurring subscription products (Financial Management, Plaid Protect, or CRA Servicing) and is deleting their account with your product, also call `/user/products/terminate` to end those subscriptions; per-Item billing is already terminated by this endpoint. For a user initiated data deletion request, see the [Consumer Service Center](https://plaid.com/check/consumer-service-center/) to revoke access to data.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.user().removeItems(
    UserItemsRemoveRequest
        .builder()
        .itemIds(
            Arrays.asList("item_ids")
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**itemIds:** `List<String>` — An array of `item_id`s to be deleted. All Items for removal must be currently associated with the provided `user_id` or `user_token`. Otherwise, the entire operation will error and no Items will be deleted.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.user.createThirdPartyToken(request) -> UserThirdPartyTokenCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

This endpoint is used to create a third-party user token. This token can be shared with and used by a specified third-party client to access data associated with the user through supported endpoints.

Ensure you store the `third_party_user_token` along with the `user_token` and `third_party_client_id`, as it is not possible to retrieve a previously created `third_party_user_token`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.user().createThirdPartyToken(
    UserThirdPartyTokenCreateRequest
        .builder()
        .thirdPartyClientId("third_party_client_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**thirdPartyClientId:** `String` — The Plaid API `client_id` of the third-party client the token will be shared with. The token will only be valid for the specified client.
    
</dd>
</dl>

<dl>
<dd>

**expirationTime:** `Optional<OffsetDateTime>` — The expiration date and time for the third-party user token in [ISO 8601](https://wikipedia.org/wiki/ISO_8601) format (`YYYY-MM-DDThh:mm:ssZ`). The expiration is restricted to a maximum of 24 hours from the token's creation time. If not provided, the token will automatically expire after 24 hours.
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.user.removeThirdPartyToken(request) -> UserThirdPartyTokenRemoveResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

This endpoint is used to delete a third-party user token. Once removed, the token can no longer be used to access data associated with the user.

Any subsequent calls to retrieve information using the same third-party user token will result in an error stating the third-party user token does not exist.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.user().removeThirdPartyToken(
    UserThirdPartyTokenRemoveRequest
        .builder()
        .thirdPartyUserToken("third_party_user_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**thirdPartyUserToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Institutions
<details><summary><code>client.institutions.get(request) -> SyncPagingIterable&amp;lt;Institution&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Returns a JSON response containing details on all financial institutions currently supported by Plaid. Because Plaid supports thousands of institutions, results are paginated.

If there is no overlap between an institution's enabled products and a client's enabled products, then the institution will be filtered out from the response. As a result, the number of institutions returned may not match the count specified in the call.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.institutions().get(
    InstitutionsGetRequest
        .builder()
        .count(1)
        .offset(1)
        .countryCodes(
            Arrays.asList(CountryCode.US)
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**count:** `Integer` — The total number of Institutions to return.
    
</dd>
</dl>

<dl>
<dd>

**offset:** `Integer` — The number of Institutions to skip.
    
</dd>
</dl>

<dl>
<dd>

**countryCodes:** `List<CountryCode>` 

Specify which country or countries to include institutions from, using the ISO-3166-1 alpha-2 country code standard.

In API versions 2019-05-29 and earlier, the `country_codes` parameter is an optional parameter within the `options` object and will default to `[US]` if it is not supplied.
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<InstitutionsGetRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.institutions.search(request) -> InstitutionsSearchResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Returns a JSON response containing details for institutions that match the query parameters, up to a maximum of ten institutions per query. Institutions that Plaid does not support for new connections are not included in search results, but can still be retrieved by ID with `/institutions/get_by_id`.

Versioning note: API versions 2019-05-29 and earlier allow use of the `public_key` parameter instead of the `client_id` and `secret` parameters to authenticate to this endpoint. The `public_key` parameter has since been deprecated; all customers are encouraged to use `client_id` and `secret` instead.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.institutions().search(
    InstitutionsSearchRequest
        .builder()
        .query("query")
        .countryCodes(
            Arrays.asList(CountryCode.US)
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**query:** `String` — The search query. Institutions with names matching the query are returned
    
</dd>
</dl>

<dl>
<dd>

**products:** `Optional<List<Products>>` — Filter the Institutions based on whether they support all products listed in `products`. Provide `null` to get institutions regardless of supported products. Note that when `auth` is specified as a product, if you are enabled for Instant Match or Automated Micro-deposits, institutions that support those products will be returned even if `auth` is not present in their product array. To search for Transfer support, use `auth`; to search for Signal Transaction Scores support, use `balance`.
    
</dd>
</dl>

<dl>
<dd>

**countryCodes:** `List<CountryCode>` — Specify which country or countries to include institutions from, using the ISO-3166-1 alpha-2 country code standard. In API versions 2019-05-29 and earlier, the `country_codes` parameter is an optional parameter within the `options` object and will default to `[US]` if it is not supplied.
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<InstitutionsSearchRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.institutions.getById(request) -> InstitutionsGetByIdResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Returns a JSON response containing details on a specified financial institution.

Institutions that Plaid does not support for new connections are still returned by this endpoint, so that an `institution_id` stored on an existing Item can still be looked up. These institutions are not returned by `/institutions/get` or `/institutions/search`, and attempting to create a new Item for one of them returns an `INSTITUTION_NO_LONGER_SUPPORTED` error. Use `connection_availability` to tell the two cases apart.

Versioning note: API versions 2019-05-29 and earlier allow use of the `public_key` parameter instead of the `client_id` and `secret` to authenticate to this endpoint. The `public_key` has been deprecated; all customers are encouraged to use `client_id` and `secret` instead.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.institutions().getById(
    InstitutionsGetByIdRequest
        .builder()
        .institutionId("institution_id")
        .countryCodes(
            Arrays.asList(CountryCode.US)
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**institutionId:** `String` — The ID of the institution to get details about
    
</dd>
</dl>

<dl>
<dd>

**countryCodes:** `List<CountryCode>` — Specify which country or countries to include institutions from, using the ISO-3166-1 alpha-2 country code standard. In API versions 2019-05-29 and earlier, the `country_codes` parameter is an optional parameter within the `options` object and will default to `[US]` if it is not supplied.
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<InstitutionsGetByIdRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Accounts
<details><summary><code>client.accounts.get(request) -> AccountsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/accounts/get` endpoint can be used to retrieve a list of accounts associated with any linked Item. Plaid will only return active bank accounts -- that is, accounts that are not closed and are capable of carrying a balance.
To return new accounts that were created after the user linked their Item, you can listen for the [`NEW_ACCOUNTS_AVAILABLE`](https://plaid.com/docs/api/items/#new_accounts_available) webhook and then use Link's [update mode](https://plaid.com/docs/link/update-mode/) to request that the user share this new account with you.

`/accounts/get` is free to use and retrieves cached information, rather than extracting fresh information from the institution. The balance returned will reflect the balance at the time of the last successful Item update. If the Item is enabled for a regularly updating product, such as Transactions, Investments, or Liabilities, the balance will typically update about once a day, as long as the Item is healthy. If the Item is enabled only for products that do not frequently update, such as Auth or Identity, balance data may be much older.

For real-time balance information, use the paid endpoints `/accounts/balance/get` or `/signal/evaluate` instead.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.accounts().get(
    AccountsGetRequest
        .builder()
        .accessToken("string")
        .options(
            AccountsGetRequestOptions
                .builder()
                .accountIds(
                    Optional.of(
                        Arrays.asList("string")
                    )
                )
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<AccountsGetRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.accounts.getBalance(request) -> AccountsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/accounts/balance/get` endpoint returns the real-time balance for each of an Item's accounts. While other endpoints, such as `/accounts/get`, return a balance object,  `/accounts/balance/get` forces the available and current balance fields to be refreshed rather than cached. This endpoint can be used for existing Items that were added via any of Plaid's other products. This endpoint can be used as long as Link has been initialized with any other product; `balance` itself is not a product that can be used to initialize Link. As this endpoint triggers a synchronous request for fresh data, latency may be higher than for other Plaid endpoints (typically less than 10 seconds, but occasionally up to 30 seconds or more); if you encounter errors, you may find it necessary to adjust your timeout period when making requests.

Note: If you are getting real-time balance for the purpose of assessing the return risk of a proposed ACH transaction, it is recommended to use `/signal/evaluate` instead of `/accounts/balance/get`. `/signal/evaluate` returns the same real-time balance information and also provides access to Signal Rules, which provides no-code transaction business logic configuration, backtesting and recommendations for tuning your transaction acceptance logic, and the ability to easily switch between Balance and Signal Transaction Scores as needed for ultra-low-latency, ML-powered risk assessments. For more details, see the [Balance documentation](https://plaid.com/docs/balance/#balance-integration-options).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.accounts().getBalance(
    AccountsBalanceGetRequest
        .builder()
        .accessToken("string")
        .options(
            AccountsBalanceGetRequestOptions
                .builder()
                .accountIds(
                    Optional.of(
                        Arrays.asList("string")
                    )
                )
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<AccountsBalanceGetRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Categories
<details><summary><code>client.categories.get(request) -> CategoriesGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Send a request to the `/categories/get` endpoint to get detailed information on legacy categories returned by Plaid. This endpoint does not require authentication.

All implementations are recommended to [use the newer `personal_finance_category` taxonomy](https://plaid.com/docs/transactions/pfc-migration/) instead of the legacy `category` taxonomy supported by this endpoint.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.categories().get(
    new HashMap<String, Object>() {{
        put("key", "value");
    }}
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**request:** `Map<String, Object>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Identity
<details><summary><code>client.identity.get(request) -> IdentityGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/identity/get` endpoint allows you to retrieve various account holder information on file with the financial institution, including names, emails, phone numbers, and addresses. Only name data is guaranteed to be returned; other fields will be empty arrays if not provided by the institution.

Note: In API versions 2018-05-22 and earlier, the `owners` object is not returned, and instead identity information is returned in the top level `identity` object. For more details, see [Plaid API versioning](https://plaid.com/docs/api/versioning/#version-2019-05-29).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.identity().get(
    IdentityGetRequest
        .builder()
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<IdentityGetRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.identity.getDocumentUploads(request) -> IdentityDocumentsUploadsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use `/identity/documents/uploads/get` to retrieve identity details when using [Identity Document Upload](https://plaid.com/docs/identity/identity-document-upload/).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.identity().getDocumentUploads(
    IdentityDocumentsUploadsGetRequest
        .builder()
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<IdentityDocumentsUploadsGetRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.identity.match(request) -> IdentityMatchResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/identity/match` endpoint generates a match score, which indicates how well the provided identity data matches the identity information on file with the account holder's financial institution.

Fields within the `balances` object will always be null when retrieved by `/identity/match`. Instead, use the free `/accounts/get` endpoint to request balance cached data, or `/accounts/balance/get` or `/signal/evaluate` for real-time data.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.identity().match(
    IdentityMatchRequest
        .builder()
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**user:** `Optional<IdentityMatchUser>` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<IdentityMatchRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.identity.listMatches(request) -> SyncPagingIterable&amp;lt;IdentityMatchListAttempt&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Returns a chronological history of Link-originated Identity Match attempts for a client, ordered by creation time with the oldest attempt first.

This endpoint requires separate enablement in addition to access to Identity Match. To request endpoint access, contact your account manager or [submit a product access support ticket](https://dashboard.plaid.com/support/new/product-and-development/product-troubleshooting/request-product-access).

Results are retained for up to one year. Attempts marked as deleted are omitted.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.identity().listMatches(
    IdentityMatchListRequest
        .builder()
        .startTime(OffsetDateTime.parse("2024-01-15T09:30:00Z"))
        .endTime(OffsetDateTime.parse("2024-01-15T09:30:00Z"))
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**startTime:** `OffsetDateTime` — Inclusive start of the query window in RFC 3339 format. On the first request, this cannot be earlier than one calendar year before the current time.
    
</dd>
</dl>

<dl>
<dd>

**endTime:** `OffsetDateTime` — Inclusive end of the query window in RFC 3339 format. Must be on or after `start_time`.
    
</dd>
</dl>

<dl>
<dd>

**count:** `Optional<Integer>` — Maximum number of attempts to return in one page.
    
</dd>
</dl>

<dl>
<dd>

**cursor:** `Optional<String>` — Opaque pagination cursor. Omit on the first request. For subsequent requests, set this field to the `next_cursor` from the previous response and use the same `start_time` and `end_time`. You may change `count` between pages.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.identity.refresh(request) -> IdentityRefreshResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/identity/refresh` is an optional endpoint for users of the Identity product. It initiates an on-demand extraction to fetch the most up to date Identity information from the Financial Institution. This on-demand extraction takes place in addition to the periodic extractions that automatically occur for any Identity-enabled Item. If changes to Identity are discovered after calling `/identity/refresh`, Plaid will fire a webhook [`DEFAULT_UPDATE`](https://plaid.com/docs/api/products/identity/#default_update).

As this endpoint triggers a synchronous request for fresh data, latency may be higher than for other Plaid endpoints (typically less than 10 seconds, but occasionally up to 30 seconds or more); if you encounter errors, you may find it necessary to adjust your timeout period when making requests.

`/identity/refresh` is offered as an add-on to Identity and has a separate [fee model](https://plaid.com/docs/account/billing/#per-request-flat-fee). To request access to this endpoint, submit a [product access request](https://dashboard.plaid.com/team/products) or contact your Plaid account manager.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.identity().refresh(
    IdentityRefreshRequest
        .builder()
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## DashboardUser
<details><summary><code>client.dashboardUser.get(request) -> DashboardUserGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/dashboard_user/get` endpoint provides details (such as email address) about a specific Dashboard user based on the `dashboard_user_id` field, which is returned in the `audit_trail` object of certain Monitor and Beacon endpoints. This can be used to identify the specific reviewer who performed a Dashboard action.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.dashboardUser().get(
    DashboardUserGetRequest
        .builder()
        .dashboardUserId("54350110fedcbaf01234ffee")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**dashboardUserId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.dashboardUser.list(request) -> SyncPagingIterable&amp;lt;DashboardUser&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/dashboard_user/list` endpoint provides details (such as email address) about all Dashboard users associated with your account. This can be used to audit or track the list of reviewers for Monitor, Beacon, and Identity Verification products.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.dashboardUser().list(
    DashboardUserListRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**cursor:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## WatchlistScreeningEntity
<details><summary><code>client.watchlistScreeningEntity.create(request) -> WatchlistScreeningEntityCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Create a new entity watchlist screening to check your customer against watchlists defined in the associated entity watchlist program. If your associated program has ongoing screening enabled, this is the profile information that will be used to monitor your customer over time.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.watchlistScreeningEntity().create(
    WatchlistScreeningEntityCreateRequest
        .builder()
        .searchTerms(
            EntityWatchlistSearchTerms
                .builder()
                .entityWatchlistProgramId("entprg_2eRPsDnL66rZ7H")
                .legalName("Al-Qaida")
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**searchTerms:** `EntityWatchlistSearchTerms` 
    
</dd>
</dl>

<dl>
<dd>

**clientUserId:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.watchlistScreeningEntity.get(request) -> WatchlistScreeningEntityGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Retrieve an entity watchlist screening.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.watchlistScreeningEntity().get(
    WatchlistScreeningEntityGetRequest
        .builder()
        .entityWatchlistScreeningId("entscr_52xR9LKo77r1Np")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**entityWatchlistScreeningId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.watchlistScreeningEntity.listHistory(request) -> SyncPagingIterable&amp;lt;EntityWatchlistScreening&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

List all changes to the entity watchlist screening in reverse-chronological order. If the watchlist screening has not been edited, no history will be returned.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.watchlistScreeningEntity().listHistory(
    WatchlistScreeningEntityHistoryListRequest
        .builder()
        .entityWatchlistScreeningId("entscr_52xR9LKo77r1Np")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**entityWatchlistScreeningId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**cursor:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.watchlistScreeningEntity.listHits(request) -> SyncPagingIterable&amp;lt;EntityWatchlistScreeningHit&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

List all hits for the entity watchlist screening.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.watchlistScreeningEntity().listHits(
    WatchlistScreeningEntityHitListRequest
        .builder()
        .entityWatchlistScreeningId("entscr_52xR9LKo77r1Np")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**entityWatchlistScreeningId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**cursor:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.watchlistScreeningEntity.list(request) -> SyncPagingIterable&amp;lt;EntityWatchlistScreening&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

List all entity screenings.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.watchlistScreeningEntity().list(
    WatchlistScreeningEntityListRequest
        .builder()
        .entityWatchlistProgramId("entprg_2eRPsDnL66rZ7H")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**entityWatchlistProgramId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**clientUserId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**status:** `Optional<WatchlistScreeningStatus>` 
    
</dd>
</dl>

<dl>
<dd>

**assignee:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**cursor:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.watchlistScreeningEntity.getProgram(request) -> WatchlistScreeningEntityProgramGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Get an entity watchlist screening program
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.watchlistScreeningEntity().getProgram(
    WatchlistScreeningEntityProgramGetRequest
        .builder()
        .entityWatchlistProgramId("entprg_2eRPsDnL66rZ7H")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**entityWatchlistProgramId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.watchlistScreeningEntity.listPrograms(request) -> SyncPagingIterable&amp;lt;EntityWatchlistProgram&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

List all entity watchlist screening programs
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.watchlistScreeningEntity().listPrograms(
    WatchlistScreeningEntityProgramListRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**cursor:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.watchlistScreeningEntity.createReview(request) -> WatchlistScreeningEntityReviewCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Create a review for an entity watchlist screening. Reviews are compliance reports created by users in your organization regarding the relevance of potential hits found by Plaid.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.watchlistScreeningEntity().createReview(
    WatchlistScreeningEntityReviewCreateRequest
        .builder()
        .entityWatchlistScreeningId("entscr_52xR9LKo77r1Np")
        .confirmedHits(
            Arrays.asList("enthit_52xR9LKo77r1Np")
        )
        .dismissedHits(
            Arrays.asList("enthit_52xR9LKo77r1Np")
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**confirmedHits:** `List<String>` — Hits to mark as a true positive after thorough manual review. These hits will never recur or be updated once confirmed. In most cases, confirmed hits indicate that the customer should be rejected.
    
</dd>
</dl>

<dl>
<dd>

**dismissedHits:** `List<String>` — Hits to mark as a false positive after thorough manual review. These hits will never recur or be updated once dismissed.
    
</dd>
</dl>

<dl>
<dd>

**comment:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**entityWatchlistScreeningId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.watchlistScreeningEntity.listReviews(request) -> SyncPagingIterable&amp;lt;EntityWatchlistScreeningReview&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

List all reviews for a particular entity watchlist screening. Reviews are compliance reports created by users in your organization regarding the relevance of potential hits found by Plaid.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.watchlistScreeningEntity().listReviews(
    WatchlistScreeningEntityReviewListRequest
        .builder()
        .entityWatchlistScreeningId("entscr_52xR9LKo77r1Np")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**entityWatchlistScreeningId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**cursor:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.watchlistScreeningEntity.update(request) -> WatchlistScreeningEntityUpdateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Update an entity watchlist screening.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.watchlistScreeningEntity().update(
    WatchlistScreeningEntityUpdateRequest
        .builder()
        .entityWatchlistScreeningId("entscr_52xR9LKo77r1Np")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**entityWatchlistScreeningId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**searchTerms:** `Optional<UpdateEntityScreeningRequestSearchTerms>` 
    
</dd>
</dl>

<dl>
<dd>

**assignee:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**status:** `Optional<UpdateWatchlistScreeningStatus>` 
    
</dd>
</dl>

<dl>
<dd>

**clientUserId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**resetFields:** `Optional<List<WatchlistScreeningEntityUpdateRequestResettableField>>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## WatchlistScreeningIndividual
<details><summary><code>client.watchlistScreeningIndividual.create(request) -> WatchlistScreeningIndividualCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Create a new Watchlist Screening to check your customer against watchlists defined in the associated Watchlist Program. If your associated program has ongoing screening enabled, this is the profile information that will be used to monitor your customer over time.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.watchlistScreeningIndividual().create(
    WatchlistScreeningIndividualCreateRequest
        .builder()
        .searchTerms(
            WatchlistScreeningRequestSearchTerms
                .builder()
                .watchlistProgramId("prg_2eRPsDnL66rZ7H")
                .legalName("Aleksey Potemkin")
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**searchTerms:** `WatchlistScreeningRequestSearchTerms` 
    
</dd>
</dl>

<dl>
<dd>

**clientUserId:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.watchlistScreeningIndividual.get(request) -> WatchlistScreeningIndividualGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Retrieve a previously created individual watchlist screening
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.watchlistScreeningIndividual().get(
    WatchlistScreeningIndividualGetRequest
        .builder()
        .watchlistScreeningId("scr_52xR9LKo77r1Np")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**watchlistScreeningId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.watchlistScreeningIndividual.listHistory(request) -> SyncPagingIterable&amp;lt;WatchlistScreeningIndividual&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

List all changes to the individual watchlist screening in reverse-chronological order. If the watchlist screening has not been edited, no history will be returned.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.watchlistScreeningIndividual().listHistory(
    WatchlistScreeningIndividualHistoryListRequest
        .builder()
        .watchlistScreeningId("scr_52xR9LKo77r1Np")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**watchlistScreeningId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**cursor:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.watchlistScreeningIndividual.listHits(request) -> SyncPagingIterable&amp;lt;WatchlistScreeningHit&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

List all hits found by Plaid for a particular individual watchlist screening.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.watchlistScreeningIndividual().listHits(
    WatchlistScreeningIndividualHitListRequest
        .builder()
        .watchlistScreeningId("scr_52xR9LKo77r1Np")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**watchlistScreeningId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**cursor:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.watchlistScreeningIndividual.list(request) -> SyncPagingIterable&amp;lt;WatchlistScreeningIndividual&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

List previously created watchlist screenings for individuals
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.watchlistScreeningIndividual().list(
    WatchlistScreeningIndividualListRequest
        .builder()
        .watchlistProgramId("prg_2eRPsDnL66rZ7H")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**watchlistProgramId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**clientUserId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**status:** `Optional<WatchlistScreeningStatus>` 
    
</dd>
</dl>

<dl>
<dd>

**assignee:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**cursor:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.watchlistScreeningIndividual.getProgram(request) -> WatchlistScreeningIndividualProgramGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Get an individual watchlist screening program
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.watchlistScreeningIndividual().getProgram(
    WatchlistScreeningIndividualProgramGetRequest
        .builder()
        .watchlistProgramId("prg_2eRPsDnL66rZ7H")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**watchlistProgramId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.watchlistScreeningIndividual.listPrograms(request) -> SyncPagingIterable&amp;lt;IndividualWatchlistProgram&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

List all individual watchlist screening programs
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.watchlistScreeningIndividual().listPrograms(
    WatchlistScreeningIndividualProgramListRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**cursor:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.watchlistScreeningIndividual.createReview(request) -> WatchlistScreeningIndividualReviewCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Create a review for the individual watchlist screening. Reviews are compliance reports created by users in your organization regarding the relevance of potential hits found by Plaid.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.watchlistScreeningIndividual().createReview(
    WatchlistScreeningIndividualReviewCreateRequest
        .builder()
        .watchlistScreeningId("scr_52xR9LKo77r1Np")
        .confirmedHits(
            Arrays.asList("scrhit_52xR9LKo77r1Np")
        )
        .dismissedHits(
            Arrays.asList("scrhit_52xR9LKo77r1Np")
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**confirmedHits:** `List<String>` — Hits to mark as a true positive after thorough manual review. These hits will never recur or be updated once confirmed. In most cases, confirmed hits indicate that the customer should be rejected.
    
</dd>
</dl>

<dl>
<dd>

**dismissedHits:** `List<String>` — Hits to mark as a false positive after thorough manual review. These hits will never recur or be updated once dismissed.
    
</dd>
</dl>

<dl>
<dd>

**comment:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**watchlistScreeningId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.watchlistScreeningIndividual.listReviews(request) -> SyncPagingIterable&amp;lt;WatchlistScreeningReview&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

List all reviews for the individual watchlist screening.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.watchlistScreeningIndividual().listReviews(
    WatchlistScreeningIndividualReviewListRequest
        .builder()
        .watchlistScreeningId("scr_52xR9LKo77r1Np")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**watchlistScreeningId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**cursor:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.watchlistScreeningIndividual.update(request) -> WatchlistScreeningIndividualUpdateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Update a specific individual watchlist screening. This endpoint can be used to add additional customer information, correct outdated information, add a reference id, assign the individual to a reviewer, and update which program it is associated with. Please note that you may not update `search_terms` and `status` at the same time since editing `search_terms` may trigger an automatic `status` change.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.watchlistScreeningIndividual().update(
    WatchlistScreeningIndividualUpdateRequest
        .builder()
        .watchlistScreeningId("scr_52xR9LKo77r1Np")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**watchlistScreeningId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**searchTerms:** `Optional<UpdateIndividualScreeningRequestSearchTerms>` 
    
</dd>
</dl>

<dl>
<dd>

**assignee:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**status:** `Optional<UpdateWatchlistScreeningStatus>` 
    
</dd>
</dl>

<dl>
<dd>

**clientUserId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**resetFields:** `Optional<List<WatchlistScreeningIndividualUpdateRequestResettableField>>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## BeaconAccountRisk
<details><summary><code>client.beaconAccountRisk.evaluate(request) -> BeaconAccountRiskEvaluateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use `/beacon/account_risk/v1/evaluate` to get risk insights for a linked account.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.beaconAccountRisk().evaluate(
    BeaconAccountRiskEvaluateRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<BeaconAccountRiskEvaluateRequestOptions>` 
    
</dd>
</dl>

<dl>
<dd>

**clientUserId:** `Optional<String>` — A unique ID that identifies the end user in your system. This ID is used to correlate requests by a user with multiple evaluations and/or multiple linked accounts. Personally identifiable information, such as an email address or phone number, should not be used in the `client_user_id`.
    
</dd>
</dl>

<dl>
<dd>

**clientEvaluationId:** `Optional<String>` — Unique identifier of what you are looking to evaluate (account add, information change, etc.) to allow us to tie the activity to the decisions and possible fraud outcome sent via our feedback endpoints. You can use your internal request ID or similar.
    
</dd>
</dl>

<dl>
<dd>

**evaluationReason:** `Optional<BeaconAccountRiskEvaluateEvaluationReason>` 
    
</dd>
</dl>

<dl>
<dd>

**device:** `Optional<SignalDevice>` 
    
</dd>
</dl>

<dl>
<dd>

**evaluateTime:** `Optional<String>` — The time the event for evaluation has occurred. Populate this field for backfilling data. If you don't populate this field, we'll use the timestamp at the time of receipt. Use ISO 8601 format (YYYY-MM-DDTHH:mm:ssZ).
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## BeaconUser
<details><summary><code>client.beaconUser.create(request) -> BeaconUserCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Create and scan a Beacon User against your Beacon Program, according to your program's settings.

When you submit a new user to `/beacon/user/create`, several checks are performed immediately:

  - The user's PII (provided within the `user` object) is searched against all other users within the Beacon Program you specified. If a match is found that violates your program's "Duplicate Information Filtering" settings, the user will be returned with a status of `pending_review`.

  - The user's PII is also searched against all fraud reports created by your organization across all of your Beacon Programs. If the user's data matches a fraud report that your team created, the user will be returned with a status of `rejected`.

  - Finally, the user's PII is searched against all fraud reports shared with the Beacon Network by other companies. If a matching fraud report is found, the user will be returned with a `pending_review` status if your program has enabled automatic flagging based on network fraud.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.beaconUser().create(
    BeaconUserCreateRequest
        .builder()
        .programId("becprg_11111111111111")
        .clientUserId("your-db-id-3b24110")
        .user(
            BeaconUserRequestData
                .builder()
                .name(
                    BeaconUserName
                        .builder()
                        .givenName("Leslie")
                        .familyName("Knope")
                        .build()
                )
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**programId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**clientUserId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**user:** `BeaconUserRequestData` 
    
</dd>
</dl>

<dl>
<dd>

**accessTokens:** `Optional<List<String>>` 

Send this array of access tokens to link accounts to the Beacon User and have them evaluated for Account Insights.
A maximum of 50 accounts total can be added to a single Beacon User.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.beaconUser.get(request) -> BeaconUserGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Fetch a Beacon User.

The Beacon User is returned with all of their associated information and a `status` based on the Beacon Network duplicate record and fraud checks.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.beaconUser().get(
    BeaconUserGetRequest
        .builder()
        .beaconUserId("becusr_42cF1MNo42r9Xj")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**beaconUserId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.beaconUser.review(request) -> BeaconUserGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Update the status of a Beacon User.

When updating a Beacon User's status via this endpoint, Plaid validates that the status change is consistent with the related state for this Beacon User. Specifically, we will check:

1. Whether there are any associated Beacon Reports connected to the Beacon User, and
2. Whether there are any confirmed Beacon Report Syndications connected to the Beacon User.

When updating a Beacon User's status to `rejected`, we enforce that either a Beacon Report has been created for the Beacon User or a Beacon Report Syndication has been confirmed.
When updating a Beacon User's status to `cleared`, we enforce that there are no active Beacon Reports or confirmed Beacon Report Syndications associated with the user. If you previously created a Beacon Report for this user, you must delete it before updating the Beacon User's status to `cleared`.
There are no restrictions on updating a Beacon User's status to `pending_review`.

If these conditions are not met, the request will be rejected with an error explaining the issue.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.beaconUser().review(
    BeaconUserReviewRequest
        .builder()
        .beaconUserId("becusr_42cF1MNo42r9Xj")
        .status(BeaconUserStatus.REJECTED)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**beaconUserId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**status:** `BeaconUserStatus` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.beaconUser.update(request) -> BeaconUserUpdateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Update the identity data for a Beacon User in your Beacon Program or add new accounts to the Beacon User.

Similar to `/beacon/user/create`, several checks are performed immediately when you submit an identity data change to `/beacon/user/update`:

  - The user's updated PII is searched against all other users within the Beacon Program you specified. If a match is found that violates your program's "Duplicate Information Filtering" settings, the user will be returned with a status of `pending_review`.

  - The user's updated PII is also searched against all fraud reports created by your organization across all of your Beacon Programs. If the user's data matches a fraud report that your team created, the user will be returned with a status of `rejected`.

  - Finally, the user's PII is searched against all fraud reports shared with the Beacon Network by other companies. If a matching fraud report is found, the user will be returned with a `pending_review` status if your program has enabled automatic flagging based on network fraud.

Plaid maintains a version history for each Beacon User, so the Beacon User's identity data before and after the update is retained as separate versions.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.beaconUser().update(
    BeaconUserUpdateRequest
        .builder()
        .beaconUserId("becusr_42cF1MNo42r9Xj")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**beaconUserId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**user:** `Optional<BeaconUserUpdateRequestData>` 
    
</dd>
</dl>

<dl>
<dd>

**accessTokens:** `Optional<List<String>>` 

Send this array of access tokens to add accounts to this user for evaluation.
This will add accounts to this Beacon User. If left null only existing accounts will be returned in response.
A maximum of 50 accounts total can be added to a Beacon User.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.beaconUser.listHistory(request) -> SyncPagingIterable&amp;lt;BeaconUser&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

List all changes to the Beacon User in reverse-chronological order.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.beaconUser().listHistory(
    BeaconUserHistoryListRequest
        .builder()
        .beaconUserId("becusr_42cF1MNo42r9Xj")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**beaconUserId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**cursor:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.beaconUser.getAccountInsights(request) -> BeaconUserAccountInsightsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Get Account Insights for all Accounts linked to this Beacon User. The insights for each account are computed based on the information that was last retrieved from the financial institution.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.beaconUser().getAccountInsights(
    BeaconUserAccountInsightsGetRequest
        .builder()
        .beaconUserId("becusr_42cF1MNo42r9Xj")
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**beaconUserId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## BeaconReport
<details><summary><code>client.beaconReport.create(request) -> BeaconReportCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Create a fraud report for a given Beacon User.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.beaconReport().create(
    BeaconReportCreateRequest
        .builder()
        .beaconUserId("becusr_42cF1MNo42r9Xj")
        .type(BeaconReportCreateType.FIRST_PARTY)
        .fraudDate(LocalDate.parse("1990-05-29"))
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**beaconUserId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**type:** `BeaconReportCreateType` 
    
</dd>
</dl>

<dl>
<dd>

**fraudDate:** `LocalDate` 
    
</dd>
</dl>

<dl>
<dd>

**fraudAmount:** `Optional<FraudAmount>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.beaconReport.list(request) -> SyncPagingIterable&amp;lt;BeaconReport&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/beacon/report/list` endpoint to view all Beacon Reports you created for a specific Beacon User. The reports returned by this endpoint are exclusively reports you created for a specific user. A Beacon User can only have one active report at a time, but a new report can be created if a previous report has been deleted. The results from this endpoint are paginated; the `next_cursor` field will be populated if there is another page of results that can be retrieved. To fetch the next page, pass the `next_cursor` value as the `cursor` parameter in the next request.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.beaconReport().list(
    BeaconReportListRequest
        .builder()
        .beaconUserId("becusr_42cF1MNo42r9Xj")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**beaconUserId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**cursor:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.beaconReport.get(request) -> BeaconReportGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Returns a Beacon Report for a given Beacon Report ID.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.beaconReport().get(
    BeaconReportGetRequest
        .builder()
        .beaconReportId("becrpt_11111111111111")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**beaconReportId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## BeaconDuplicate
<details><summary><code>client.beaconDuplicate.get(request) -> BeaconDuplicateGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Returns a Beacon Duplicate for a given Beacon Duplicate id.

A Beacon Duplicate represents a pair of similar Beacon Users within your organization.

Two Beacon User revisions are returned for each Duplicate record in either the `beacon_user1` or `beacon_user2` response fields.

The `analysis` field in the response indicates which fields matched between `beacon_user1` and `beacon_user2`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.beaconDuplicate().get(
    BeaconDuplicateGetRequest
        .builder()
        .beaconDuplicateId("becdup_11111111111111")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**beaconDuplicateId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Protect
<details><summary><code>client.protect.getUserInsights(request) -> ProtectUserInsightsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use this endpoint to get basic information about a user as it relates to their fraud profile with Protect.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.protect().getUserInsights(
    ProtectUserInsightsGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `Optional<String>` — The Plaid User ID. Either `user_id` or `client_user_id` must be provided.
    
</dd>
</dl>

<dl>
<dd>

**clientUserId:** `Optional<String>` — A unique ID representing the end user. Either `user_id` or `client_user_id` must be provided.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.protect.createReport(request) -> ProtectReportCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use this endpoint to create a Protect report to document fraud incidents, investigation outcomes, or other risk events. This endpoint allows you to report various types of incidents including account takeovers, identity fraud, unauthorized transactions, and other security events. The reported data helps improve fraud detection models and provides valuable feedback to enhance the overall security of the Plaid network.

Reports can be created for confirmed incidents that have been fully investigated, or for suspected incidents that require further review. You can associate reports with specific users, sessions, or transactions to provide comprehensive context about the incident. Each report must include `user_id`, `client_user_id`, or an `incident_event` with at least one supported identifier: `link_session_id`, `idv_session_id`, `protect_event_id`, `signal_client_transaction_id`, or `access_token`. Context fields such as `internal_reference`, `time`, `amount`, and `bank_account` do not satisfy this identifier requirement.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.protect().createReport(
    ProtectReportCreateRequest
        .builder()
        .reportConfidence(ProtectReportConfidence.CONFIRMED)
        .reportType(ProtectReportType.USER_ACCOUNT_TAKEOVER)
        .reportSource(ProtectReportSource.INTERNAL_REVIEW)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `Optional<String>` — The Plaid User ID associated with the report. This or `client_user_id` can be provided, not both.
    
</dd>
</dl>

<dl>
<dd>

**clientUserId:** `Optional<String>` — A unique ID representing the end user. Maximum of 128 characters. Typically this will be a user ID number from your application. Personally identifiable information, such as an email address or phone number, should not be used in the `client_user_id`. This or `user_id` can be provided, not both. If a Plaid User does not already exist for this `client_user_id` within your client account, one will be created.
    
</dd>
</dl>

<dl>
<dd>

**incidentEvent:** `Optional<ProtectIncidentEvent>` 
    
</dd>
</dl>

<dl>
<dd>

**reportConfidence:** `ProtectReportConfidence` 
    
</dd>
</dl>

<dl>
<dd>

**reportType:** `ProtectReportType` 
    
</dd>
</dl>

<dl>
<dd>

**reportSource:** `ProtectReportSource` 
    
</dd>
</dl>

<dl>
<dd>

**bankAccount:** `Optional<ProtectBankAccount>` 
    
</dd>
</dl>

<dl>
<dd>

**achReturnCode:** `Optional<String>` — Must be a valid ACH return code (e.g. `R01`), required if `report_type` is `ACH_RETURN`.
    
</dd>
</dl>

<dl>
<dd>

**notes:** `Optional<String>` — Additional context or details about the report.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.protect.createCashAdvanceDecision(request) -> ProtectCashAdvanceDecisionCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use this endpoint to record a cash-advance decision as feedback. A decision is a determination of whether to approve a user's requested advance and on what terms.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.protect().createCashAdvanceDecision(
    ProtectCashAdvanceDecisionCreateRequest
        .builder()
        .user(
            ProtectUser
                .builder()
                .build()
        )
        .decisionTime(OffsetDateTime.parse("2024-01-15T09:30:00Z"))
        .decision(CashAdvanceDecisionOutcome.APPROVED)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**user:** `ProtectUser` 
    
</dd>
</dl>

<dl>
<dd>

**clientAdvanceId:** `Optional<String>` — Your unique identifier for a cash-advance. Required when `is_taken` is `true`. This should be the same identifier provided when recording a repayment.
    
</dd>
</dl>

<dl>
<dd>

**advanceType:** `Optional<CashAdvanceType>` 
    
</dd>
</dl>

<dl>
<dd>

**previousAdvanceCount:** `Optional<Integer>` — The number of cash-advances a user has previously taken.
    
</dd>
</dl>

<dl>
<dd>

**decisionTime:** `OffsetDateTime` — The time the decision was made, in ISO 8601 / RFC 3339 format (`YYYY-MM-DDTHH:mm:ssZ`).
    
</dd>
</dl>

<dl>
<dd>

**decision:** `CashAdvanceDecisionOutcome` 
    
</dd>
</dl>

<dl>
<dd>

**isTaken:** `Optional<Boolean>` — Whether the end user took the cash-advance. Required when `decision` is APPROVED. When `true`, `client_advance_id` and `cash_advance` are required.
    
</dd>
</dl>

<dl>
<dd>

**cashAdvance:** `Optional<CashAdvanceInfo>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.protect.createCashAdvanceRepayment(request) -> ProtectCashAdvanceRepaymentCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use this endpoint to record a cash-advance repayment as feedback. A repayment is a record paying back all or some of a previously-taken cash-advance.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.protect().createCashAdvanceRepayment(
    ProtectCashAdvanceRepaymentCreateRequest
        .builder()
        .user(
            ProtectUser
                .builder()
                .build()
        )
        .clientAdvanceId("client_advance_id")
        .status(CashAdvanceRepaymentStatus.REPAID)
        .repayment(
            CashAdvanceRepayment
                .builder()
                .amountDue(
                    Amount
                        .builder()
                        .value(1.1)
                        .build()
                )
                .dueDate(LocalDate.parse("2023-01-15"))
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**user:** `ProtectUser` 
    
</dd>
</dl>

<dl>
<dd>

**clientAdvanceId:** `String` — The client's unique identifier for the cash-advance.
    
</dd>
</dl>

<dl>
<dd>

**status:** `CashAdvanceRepaymentStatus` 
    
</dd>
</dl>

<dl>
<dd>

**repaymentTime:** `Optional<OffsetDateTime>` — The time the repayment occurred. Required when `status` is `REPAID` or `PARTIAL_PAYMENT`. In ISO 8601 / RFC 3339 format (`YYYY-MM-DDTHH:mm:ssZ`).
    
</dd>
</dl>

<dl>
<dd>

**repayment:** `CashAdvanceRepayment` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.protect.uploadCashAdvanceFeedback(request) -> ProtectCashAdvanceFeedbackUploadResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Upload a CSV file of cash advance decision or repayment feedback. Each row is equivalent to one call to `/protect/cash_advance/decision/create` or `/protect/cash_advance/repayment/create`. Send the request as `multipart/form-data` with `client_id` and `secret` in the `PLAID-CLIENT-ID` and `PLAID-SECRET` headers. The file is accepted for asynchronous processing; the response contains a `request_id` and an `upload_id` that identifies the upload.

The file must pass all of the following validations:

- The header row has exactly the columns for the file's `feedback_type`.
- Every row has the same number of columns as the header row.
- At least half of the rows pass validation.
- At least one user in the first 50 valid rows has a linked Item.

A file that fails any of these validations is rejected with an `INVALID_REQUEST` error. In an accepted file, any rows that fail validation are skipped. For the CSV columns, see [Report advance outcomes](https://plaid.com/docs/protect/cash-advance-index/#report-advance-outcomes).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.protect().uploadCashAdvanceFeedback(
    ProtectCashAdvanceFeedbackUploadRequest
        .builder()
        .feedbackType(CashAdvanceFeedbackType.DECISION)
        .file("file")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**feedbackType:** `CashAdvanceFeedbackType` 
    
</dd>
</dl>

<dl>
<dd>

**file:** `String` — A CSV file of feedback rows. Maximum 20 MB.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.protect.compute(request) -> ProtectComputeResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Compute a Protect Trust Index score for a user. The model selected determines what is scored and what additional fields the response contains. For example, `ti-link-session-3-<client>` scores a completed Link session for fraud risk; `cash-advance-ongoing-<client>-1.0` scores repayment risk for a cash advance, additionally populating per-amount-bucket subscores. Cash-advance models require that the user have a Plaid Item with Transactions enabled, or an Assets Report, before scoring.

For Trust Index Link session models, wait for the `PROTECT_USER_EVENT` webhook with `event_type` set to `PROTECT_RUN_FINISH`, then pass its `link_session_id` as `model_inputs.link.link_session_id`.

If the request returns [`SESSION_NOT_READY`](https://plaid.com/docs/errors/invalid-request/#session_not_ready), even after `PROTECT_RUN_FINISH`, retry with exponential backoff until you get a result or need to make your decision. If it returns [`SESSION_INELIGIBLE`](https://plaid.com/docs/errors/invalid-request/#session_ineligible), the session can't be scored, so don't retry.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.protect().compute(
    ProtectComputeRequest
        .builder()
        .model("model")
        .user(
            ProtectUser
                .builder()
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**model:** `String` — The name of the Trust Index model to use for scoring. Examples: `ti-link-session-3` or `ti-link-session-3.0` (link-session fraud), `ti-identity-2.0-<client>` (identity fraud), and `cash-advance-ongoing-<client>-1.0` (cash advances). Identity and cash-advance models are client-scoped; use the model name issued for your client. The model specified may require certain fields within `model_inputs`; for example, `ti-link-session-2` requires the `link` field. Cash-advance models do not use `model_inputs`.
    
</dd>
</dl>

<dl>
<dd>

**user:** `ProtectUser` 
    
</dd>
</dl>

<dl>
<dd>

**modelInputs:** `Optional<ProtectModelInputs>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.protect.sendEvent(request) -> ProtectEventSendResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Send a new event to enrich user data and optionally get a Trust Index score for the event.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.protect().sendEvent(
    ProtectEventSendRequest
        .builder()
        .event(
            Nullable.ofNull()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**timestamp:** `Optional<OffsetDateTime>` — Timestamp of the event. Might be the current moment or a time in the past. In [ISO 8601](https://wikipedia.org/wiki/ISO_8601) format, e.g. `"2017-09-14T14:42:19.350Z"`
    
</dd>
</dl>

<dl>
<dd>

**event:** `Optional<ProtectEvent>` 
    
</dd>
</dl>

<dl>
<dd>

**deviceSessionId:** `Optional<String>` — Device Session ID should be provided for any event correlated with a frontend user session started via the Protect SDK.
    
</dd>
</dl>

<dl>
<dd>

**requestTrustIndex:** `Optional<Boolean>` — Whether this event should be scored with Trust Index. The default is false.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.protect.getEvent(request) -> ProtectEventGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Get information about a user event including Trust Index score and fraud attributes.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.protect().getEvent(
    ProtectEventGetRequest
        .builder()
        .eventId("event_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**eventId:** `String` — The event ID to retrieve information for.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## BusinessVerification
<details><summary><code>client.businessVerification.get(request) -> BusinessVerificationGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Retrieve the current status and results of a business verification. After receiving a `BUSINESS_VERIFICATION` webhook with `webhook_code: STATUS_UPDATED`, pass the payload's `business_verification_id` and call this endpoint in the Plaid environment specified in the payload.

If you haven't received a webhook with a final status, poll this endpoint in the same environment as `/business_verification/create`, using the `id` from that response as `business_verification_id`. Stop polling when the top-level `status` is `success` or `failed`. A verification in `pending_review` stays there until your team reviews its screening hits in the Plaid Dashboard, so it can remain in that state much longer than automated checks take.

Result objects can be `null` while checks are processing or when no result is available. Read the overall `status` and individual check results to determine the outcome.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.businessVerification().get(
    BusinessVerificationGetRequest
        .builder()
        .businessVerificationId("busver_52xR9LKo77r1Np")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**businessVerificationId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.businessVerification.create(request) -> BusinessVerificationCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Create a business verification to check a business's identity and risk profile. Provide a published `template_id`, `client_user_id`, business name, and complete US business address. Plaid applies the active published version of the template in the requested environment. The template configures the checks, including optional website analysis and industry classification. The response identifies the applied template and version and includes `requested_checks` for the selected optional checks.

Verification processing is asynchronous. A newly created verification initially has `status: active`. Save the returned `id` to look up the verification. If you subscribe to the Business Verification status event, Plaid sends a `BUSINESS_VERIFICATION` webhook with `webhook_code: STATUS_UPDATED` whenever the verification's status changes, including when it moves to `pending_review` and when it reaches `success` or `failed`. Call `/business_verification/get` to retrieve the current status and results.

A duplicate create for the same client, `client_user_id`, and logical `template_id` returns HTTP 400 by default, regardless of template version. Set `is_idempotent` to `true` to return the existing verification and its originally applied template version. Schema-valid input differences are ignored; inputs are not updated and checks are not rerun. If the existing verification was started through a hosted Business Verification flow and hasn't been submitted yet, the request returns HTTP 400 even when `is_idempotent` is `true`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.businessVerification().create(
    BusinessVerificationCreateRequest
        .builder()
        .templateId("busvtmp_4FrXJvfQU3zGUR")
        .clientUserId("your-db-id-3b24110")
        .business(
            BusinessVerificationCreateRequestBusiness
                .builder()
                .name("Acme Corporation")
                .address(
                    RequestBusinessAddress
                        .builder()
                        .street("123 Main St.")
                        .city("Pawnee")
                        .country("US")
                        .build()
                )
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**templateId:** `String` — Logical ID of the Business Verification template to apply. The server selects its active published version in this environment. Do not supply a template version.
    
</dd>
</dl>

<dl>
<dd>

**clientUserId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**business:** `BusinessVerificationCreateRequestBusiness` 
    
</dd>
</dl>

<dl>
<dd>

**isIdempotent:** `Optional<Boolean>` 

An optional flag specifying how to handle attempts to create a Business Verification when one already exists for this client, `client_user_id`, and logical `template_id`, regardless of template version. Applies only to `/business_verification/create`.
If true, return the existing Business Verification with HTTP 200, including its current results and originally applied template version. Schema-valid input differences are ignored; inputs are not updated and checks are not rerun. If the existing verification was started through a hosted Business Verification flow and hasn't been submitted yet, the request returns HTTP 400 even when `is_idempotent` is `true`.
If omitted, null, or false, reject a duplicate create with HTTP 400. Setting this flag to false does not start a new verification attempt.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Processor
<details><summary><code>client.processor.getAuth(request) -> ProcessorAuthGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/processor/auth/get` endpoint returns the bank account and bank identification number (such as the routing number, for US accounts), for an Auth-eligible account (by default, a checking, savings, or cash management account; see [Enabling additional account types for Auth](https://plaid.com/docs/auth/#enabling-additional-account-types-for-auth)) that''s associated with a given `processor_token`. The endpoint also returns high-level account data and balances when available.

Versioning note: API versions 2019-05-29 and earlier use a different schema for the `numbers` object returned by this endpoint. For details, see [Plaid API versioning](https://plaid.com/docs/api/versioning/#version-2020-09-14).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.processor().getAuth(
    ProcessorAuthGetRequest
        .builder()
        .processorToken("processor_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**processorToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.processor.getAccount(request) -> ProcessorAccountGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

This endpoint returns the account associated with a given processor token.

This endpoint retrieves cached information, rather than extracting fresh information from the institution. As a result, the account balance returned may not be up-to-date; for real-time balance information, use `/processor/balance/get` instead. Note that some information is nullable.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.processor().getAccount(
    ProcessorAccountGetRequest
        .builder()
        .processorToken("processor_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**processorToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.processor.getInvestmentHoldings(request) -> ProcessorInvestmentsHoldingsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

This endpoint returns the stock position data of the account associated with a given processor token.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.processor().getInvestmentHoldings(
    ProcessorInvestmentsHoldingsGetRequest
        .builder()
        .processorToken("processor_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**processorToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.processor.getInvestmentAuth(request) -> ProcessorInvestmentsAuthGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/processor/investments/auth/get` endpoint allows you to retrieve information about the account
authorized by a processor token, including account numbers, account owners, holdings, and data provenance information.

To receive Investments Auth webhooks for a processor token, set its webhook URL via the [`/processor/token/webhook/update`](https://plaid.com/docs/api/processor-partners/#processortokenwebhookupdate) endpoint.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.processor().getInvestmentAuth(
    ProcessorInvestmentsAuthGetRequest
        .builder()
        .processorToken("processor_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**processorToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.processor.getInvestmentTransactions(request) -> SyncPagingIterable&amp;lt;InvestmentTransaction&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/processor/investments/transactions/get` endpoint allows developers to retrieve up to 24 months of user-authorized transaction data for the investment account associated with the processor token.

Transactions are returned in reverse-chronological order, and the sequence of transaction ordering is stable and will not shift.

Due to the potentially large number of investment transactions associated with the account, results are paginated. Manipulate the count and offset parameters in conjunction with the `total_investment_transactions` response body field to fetch all available investment transactions.

Note that Investments does not have a webhook to indicate when initial transaction data has loaded (unless you use the `async_update` option). Instead, if transactions data is not ready when `/processor/investments/transactions/get` is first called, Plaid will wait for the data. For this reason, calling `/processor/investments/transactions/get` immediately after Link may take up to one to two minutes to return.

Data returned by the asynchronous investments extraction flow (when `async_update` is set to true) may not be immediately available to `/processor/investments/transactions/get`. To be alerted when the data is ready to be fetched, listen for the `HISTORICAL_UPDATE` webhook. If no investments history is ready when `/processor/investments/transactions/get` is called, it will return a `PRODUCT_NOT_READY` error.

To receive Investments Transactions webhooks for a processor token, set its webhook URL via the [`/processor/token/webhook/update`](https://plaid.com/docs/api/processor-partners/#processortokenwebhookupdate) endpoint.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.processor().getInvestmentTransactions(
    ProcessorInvestmentsTransactionsGetRequest
        .builder()
        .processorToken("processor_token")
        .startDate(LocalDate.parse("2023-01-15"))
        .endDate(LocalDate.parse("2023-01-15"))
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**options:** `Optional<InvestmentsTransactionsGetRequestOptions>` 
    
</dd>
</dl>

<dl>
<dd>

**processorToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**startDate:** `LocalDate` — The earliest date for which data should be returned. Dates should be formatted as YYYY-MM-DD. Plaid returns all investment transaction history stored for the Item (up to 2 years prior to the initial linking of the Item).
    
</dd>
</dl>

<dl>
<dd>

**endDate:** `LocalDate` — The latest date for which data should be returned. Dates should be formatted as YYYY-MM-DD.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.processor.getTransactions(request) -> SyncPagingIterable&amp;lt;Transaction&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/processor/transactions/get` endpoint allows developers to receive user-authorized transaction data for credit, depository, and loan-type accounts (coverage may be limited). Transaction data is standardized across financial institutions, and in many cases transactions are linked to a clean name, entity type, location, and category. Similarly, account data is standardized and returned with a clean name, number, balance, and other meta information where available.

Transactions are returned in reverse-chronological order, and the sequence of transaction ordering is stable and will not shift.  Transactions are not immutable and can also be removed altogether by the institution; a removed transaction will no longer appear in `/processor/transactions/get`.  For more details, see [Pending and posted transactions](https://plaid.com/docs/transactions/transactions-data/#pending-and-posted-transactions).

Due to the potentially large number of transactions associated with a processor token, results are paginated. Manipulate the `count` and `offset` parameters in conjunction with the `total_transactions` response body field to fetch all available transactions.

Data returned by `/processor/transactions/get` will be the data available for the processor token as of the most recent successful check for new transactions. Plaid typically checks for new data multiple times a day, but these checks may occur less frequently, such as once a day, depending on the institution. To force Plaid to check for new transactions, you can use the `/processor/transactions/refresh` endpoint.

Note that data may not be immediately available to `/processor/transactions/get`. Plaid will begin to prepare transactions data upon Item link, if Link was initialized with `transactions`, or upon the first call to `/processor/transactions/get`, if it wasn't. If no transaction history is ready when `/processor/transactions/get` is called, it will return a `PRODUCT_NOT_READY` error.

To receive Transactions webhooks for a processor token, set its webhook URL via the [`/processor/token/webhook/update`](https://plaid.com/docs/api/processor-partners/#processortokenwebhookupdate) endpoint.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.processor().getTransactions(
    ProcessorTransactionsGetRequest
        .builder()
        .processorToken("processor_token")
        .startDate(LocalDate.parse("2023-01-15"))
        .endDate(LocalDate.parse("2023-01-15"))
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**options:** `Optional<ProcessorTransactionsGetRequestOptions>` 
    
</dd>
</dl>

<dl>
<dd>

**processorToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**startDate:** `LocalDate` — The earliest date for which data should be returned. Dates should be formatted as YYYY-MM-DD. Plaid returns all transaction history stored for the Item (up to 2 years prior to the initial linking of the Item).
    
</dd>
</dl>

<dl>
<dd>

**endDate:** `LocalDate` — The latest date for which data should be returned. Dates should be formatted as YYYY-MM-DD.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.processor.syncTransactions(request) -> ProcessorTransactionsSyncResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>


The `/processor/transactions/sync` endpoint retrieves transactions associated with an Item and can fetch updates using a cursor to track which updates have already been seen.

For important instructions on integrating with `/processor/transactions/sync`, see the [Transactions integration overview](https://plaid.com/docs/transactions/#integration-overview). If you are migrating from an existing integration using `/processor/transactions/get`, see the [Transactions Sync migration guide](https://plaid.com/docs/transactions/sync-migration/).

This endpoint supports `credit`, `depository`, and `loan`-type accounts. For `investments` accounts, use `/processor/investments/transactions/get` instead.

When retrieving paginated updates, track both the `next_cursor` from the latest response and the original cursor from the first call in which `has_more` was `true`; if a call to `/processor/transactions/sync` fails when retrieving a paginated update (e.g. due to the [`TRANSACTIONS_SYNC_MUTATION_DURING_PAGINATION`](https://plaid.com/docs/errors/transactions/#transactions_sync_mutation_during_pagination) error), the entire pagination request loop must be restarted beginning with the cursor for the first page of the update, rather than retrying only the single request that failed.

If transactions data is not yet available for the Item, which can happen if the Item was not initialized with transactions during the `/link/token/create` call or if `/processor/transactions/sync` was called within a few seconds of Item creation, `/processor/transactions/sync` will return empty transactions arrays.

Plaid typically checks for new transactions data between one and four times per day, depending on the institution. To find out when transactions were last updated for an Item, use the [Item Debugger](https://plaid.com/docs/account/activity/#troubleshooting-with-item-debugger) or call `/item/get`; the `item.status.transactions.last_successful_update` field will show the timestamp of the most recent successful update. To force Plaid to check for new transactions, use the `/processor/transactions/refresh` endpoint.

To be alerted when new transactions are available, listen for the [`SYNC_UPDATES_AVAILABLE`](https://plaid.com/docs/api/products/transactions/#sync_updates_available) webhook.

To receive Transactions webhooks for a processor token, set its webhook URL via the [`/processor/token/webhook/update`](https://plaid.com/docs/api/processor-partners/#processortokenwebhookupdate) endpoint.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.processor().syncTransactions(
    ProcessorTransactionsSyncRequest
        .builder()
        .processorToken("processor_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**processorToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**cursor:** `Optional<String>` 

The cursor value represents the last update requested. Providing it will cause the response to only return changes after this update.
If omitted, the entire history of updates will be returned, starting with the first-added transactions on the Item.
Note: The upper-bound length of this cursor is 256 characters of base64.
    
</dd>
</dl>

<dl>
<dd>

**count:** `Optional<Integer>` — The number of transaction updates to fetch.
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<TransactionsSyncRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.processor.refreshTransactions(request) -> ProcessorTransactionsRefreshResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/processor/transactions/refresh` is an optional endpoint for users of the Transactions product. It initiates an on-demand extraction to fetch the newest transactions for a processor token. This on-demand extraction takes place in addition to the periodic extractions that automatically occur one or more times per day for any Transactions-enabled processor token. If changes to transactions are discovered after calling `/processor/transactions/refresh`, Plaid will fire a webhook: for `/processor/transactions/sync` users, [`SYNC_UPDATES_AVAILABLE`](https://plaid.com/docs/api/products/transactions/#sync_updates_available) will be fired if there are any transactions updated, added, or removed. For users of both `/processor/transactions/sync` and `/processor/transactions/get`, [`TRANSACTIONS_REMOVED`](https://plaid.com/docs/api/products/transactions/#transactions_removed) will be fired if any removed transactions are detected, and [`DEFAULT_UPDATE`](https://plaid.com/docs/api/products/transactions/#default_update) will be fired if any new transactions are detected. New transactions can be fetched by calling `/processor/transactions/get` or `/processor/transactions/sync`. Note that `/processor/transactions/refresh` returns a `PRODUCTS_NOT_SUPPORTED` error for a Capital One (`ins_128026`) Item that contains only non-depository accounts, if the Item was created before May 18, 2026 and hasn't been through update mode since.

As this endpoint triggers a synchronous request for fresh data, latency may be higher than for other Plaid endpoints (typically less than 10 seconds, but occasionally up to 30 seconds or more); if you encounter errors, you may find it necessary to adjust your timeout period when making requests.

`/processor/transactions/refresh` is offered as an add-on to Transactions and has a separate [fee model](https://plaid.com/docs/account/billing/#per-request-flat-fee). To request access to this endpoint, submit a [product access request](https://dashboard.plaid.com/team/products) or contact your Plaid account manager.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.processor().refreshTransactions(
    ProcessorTransactionsRefreshRequest
        .builder()
        .processorToken("processor_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**processorToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.processor.getRecurringTransactions(request) -> ProcessorTransactionsRecurringGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/processor/transactions/recurring/get` endpoint allows developers to receive a summary of the recurring outflow and inflow streams (expenses and deposits) from a user's checking, savings or credit card accounts. Additionally, Plaid provides key insights about each recurring stream including the category, merchant, last amount, and more. Developers can use these insights to build tools and experiences that help their users better manage cash flow, monitor subscriptions, reduce spend, and stay on track with bill payments.

This endpoint is offered as an add-on to Transactions. To request access to this endpoint, submit a [product access request](https://dashboard.plaid.com/team/products) or contact your Plaid account manager.

This endpoint can only be called on a processor token that has already been initialized with Transactions (either during Link, by specifying it in `/link/token/create`; or after Link, by calling `/processor/transactions/get` or `/processor/transactions/sync`). Once all historical transactions have been fetched, call `/processor/transactions/recurring/get` to receive the Recurring Transactions streams and subscribe to the [`RECURRING_TRANSACTIONS_UPDATE`](https://plaid.com/docs/api/products/transactions/#recurring_transactions_update) webhook. To know when historical transactions have been fetched, if you are using `/processor/transactions/sync` listen for the [`SYNC_UPDATES_AVAILABLE`](https://plaid.com/docs/api/products/transactions/#SyncUpdatesAvailableWebhook-historical-update-complete) webhook and check that the `historical_update_complete` field in the payload is `true`. If using `/processor/transactions/get`, listen for the [`HISTORICAL_UPDATE`](https://plaid.com/docs/api/products/transactions/#historical_update) webhook.

After the initial call, you can call the `/processor/transactions/recurring/get` endpoint at any point in the future to retrieve the latest summary of recurring streams. Listen to the [`RECURRING_TRANSACTIONS_UPDATE`](https://plaid.com/docs/api/products/transactions/#recurring_transactions_update) webhook to be notified when new updates are available.

To receive Transactions webhooks for a processor token, set its webhook URL via the [`/processor/token/webhook/update`](https://plaid.com/docs/api/processor-partners/#processortokenwebhookupdate) endpoint.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.processor().getRecurringTransactions(
    ProcessorTransactionsRecurringGetRequest
        .builder()
        .processorToken("processor_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**processorToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<TransactionsRecurringGetRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.processor.createBankTransfer(request) -> ProcessorBankTransferCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/processor/bank_transfer/create` endpoint to initiate a new bank transfer as a processor
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.processor().createBankTransfer(
    ProcessorBankTransferCreateRequest
        .builder()
        .idempotencyKey("idempotency_key")
        .processorToken("processor_token")
        .type(BankTransferType.DEBIT)
        .network(BankTransferNetwork.ACH)
        .amount("amount")
        .isoCurrencyCode("iso_currency_code")
        .description("description")
        .user(
            BankTransferUser
                .builder()
                .legalName("legal_name")
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**idempotencyKey:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**processorToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**type:** `BankTransferType` 
    
</dd>
</dl>

<dl>
<dd>

**network:** `BankTransferNetwork` 
    
</dd>
</dl>

<dl>
<dd>

**amount:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**isoCurrencyCode:** `String` — The currency of the transfer amount - should be set to "USD".
    
</dd>
</dl>

<dl>
<dd>

**description:** `String` — The transfer description. Maximum of 10 characters.
    
</dd>
</dl>

<dl>
<dd>

**achClass:** `Optional<AchClass>` 
    
</dd>
</dl>

<dl>
<dd>

**user:** `BankTransferUser` 
    
</dd>
</dl>

<dl>
<dd>

**customTag:** `Optional<String>` — An arbitrary string provided by the client for storage with the bank transfer. May be up to 100 characters.
    
</dd>
</dl>

<dl>
<dd>

**metadata:** `Optional<Map<String, Optional<String>>>` 
    
</dd>
</dl>

<dl>
<dd>

**originationAccountId:** `Optional<String>` — Plaid's unique identifier for the origination account for this transfer. If you have more than one origination account, this value must be specified.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.processor.getLiabilities(request) -> ProcessorLiabilitiesGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/processor/liabilities/get` endpoint returns various details about a loan or credit account. Liabilities data is available primarily for US financial institutions, with some limited coverage of Canadian institutions. Supported account types are account type `credit` with account subtype `credit card` or `paypal`; and account type `loan` with account subtype `auto`, `commercial`, `commercial line of credit`, `consumer`, `home equity`, `home equity loan`, `line of credit`, `loan`, `mortgage`, or `student`.

The types of information returned by Liabilities can include balances and due dates, loan terms, and account details such as original loan amount and guarantor. Data is refreshed approximately once per day; the latest data can be retrieved by calling `/processor/liabilities/get`.

Note: This request may take some time to complete if `liabilities` was not specified as an initial product when creating the processor token. This is because Plaid must communicate directly with the institution to retrieve the additional data.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.processor().getLiabilities(
    ProcessorLiabilitiesGetRequest
        .builder()
        .processorToken("processor_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**processorToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.processor.getIdentity(request) -> ProcessorIdentityGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/processor/identity/get` endpoint allows you to retrieve various account holder information on file with the financial institution, including names, emails, phone numbers, and addresses.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.processor().getIdentity(
    ProcessorIdentityGetRequest
        .builder()
        .processorToken("processor_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**processorToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.processor.matchIdentity(request) -> ProcessorIdentityMatchResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/processor/identity/match` endpoint generates a match score, which indicates how well the provided identity data matches the identity information on file with the account holder's financial institution.

Fields within the `balances` object will always be null when retrieved by `/processor/identity/match`. Instead, use the `/processor/balance/get` endpoint to retrieve balance data.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.processor().matchIdentity(
    ProcessorIdentityMatchRequest
        .builder()
        .processorToken("processor_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**processorToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**user:** `Optional<IdentityMatchUser>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.processor.getBalance(request) -> ProcessorBalanceGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/processor/balance/get` endpoint returns the real-time balance for the account associated with the processor token. While other endpoints may return a balance object, only `/processor/balance/get` forces the available and current balance fields to be refreshed rather than cached. 
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.processor().getBalance(
    ProcessorBalanceGetRequest
        .builder()
        .processorToken("processor_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**processorToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<ProcessorBalanceGetRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.processor.createToken(request) -> ProcessorTokenCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Used to create a token suitable for sending to one of Plaid's partners to enable integrations. If using multiple processors, multiple different processor tokens can be created for a single access token. Once created, a processor token for a given Item can be modified by calling `/processor/token/permissions/set`. To revoke the processor's access, the entire Item must be deleted by calling `/item/remove`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.processor().createToken(
    ProcessorTokenCreateRequest
        .builder()
        .accessToken("access_token")
        .accountId("account_id")
        .processor(ProcessorTokenCreateRequestProcessor.DWOLLA)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**accountId:** `String` — The `account_id` value obtained from the `onSuccess` callback in Link
    
</dd>
</dl>

<dl>
<dd>

**processor:** `ProcessorTokenCreateRequestProcessor` — The processor you are integrating with.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.processor.setTokenPermissions(request) -> ProcessorTokenPermissionsSetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Used to control a processor's access to products on the given processor token. By default, a processor will have access to all available products on the corresponding item. To restrict access to a particular set of products, call this endpoint with the desired products. To restore access to all available products, call this endpoint with an empty list. This endpoint can be called multiple times as your needs and your processor's needs change.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.processor().setTokenPermissions(
    ProcessorTokenPermissionsSetRequest
        .builder()
        .processorToken("processor_token")
        .products(
            Arrays.asList(Products.ASSETS)
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**processorToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**products:** `List<Products>` — A list of products the processor token should have access to. An empty list will grant access to all products.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.processor.getTokenPermissions(request) -> ProcessorTokenPermissionsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Used to get a processor token's product permissions. The `products` field will be an empty list if the processor can access all available products.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.processor().getTokenPermissions(
    ProcessorTokenPermissionsGetRequest
        .builder()
        .processorToken("processor_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**processorToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.processor.updateTokenWebhook(request) -> ProcessorTokenWebhookUpdateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

This endpoint allows you, the processor, to update the webhook URL associated with a processor token. This request triggers a `WEBHOOK_UPDATE_ACKNOWLEDGED` webhook to the newly specified webhook URL.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.processor().updateTokenWebhook(
    ProcessorTokenWebhookUpdateRequest
        .builder()
        .processorToken("processor_token")
        .webhook(
            Nullable.ofNull()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**processorToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**webhook:** `Optional<String>` — The new webhook URL to associate with the processor token. To remove a webhook from a processor token, set to `null`.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.processor.createStripeBankAccountToken(request) -> ProcessorStripeBankAccountTokenCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>


This endpoint is deprecated. New Stripe integrations should call `/processor/token/create` with `processor` set to `stripe`, and existing integrations must migrate by July 12, 2027. For details, see [Add Stripe to your app](https://plaid.com/docs/auth/partnerships/stripe/).

Used to create a token suitable for sending to Stripe to enable Plaid-Stripe integrations.

Note that the Stripe bank account token is a one-time use token. To store bank account information for later use, you can use a Stripe customer object and create an associated bank account from the token, or you can use a Stripe Custom account and create an associated external bank account from the token. This bank account information should work indefinitely, unless the user's bank account information changes or they revoke Plaid's permissions to access their account. Stripe bank account information cannot be modified once the bank account token has been created. If you ever need to change the bank account details used by Stripe for a specific customer, have the user go through Link again and create a new bank account token from the new `access_token`.

To revoke a bank account token, the entire underlying access token must be revoked using `/item/remove`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.processor().createStripeBankAccountToken(
    ProcessorStripeBankAccountTokenCreateRequest
        .builder()
        .accessToken("access_token")
        .accountId("account_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**accountId:** `String` — The `account_id` value obtained from the `onSuccess` callback in Link
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.processor.createApexProcessorToken(request) -> ProcessorTokenCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Used to create a token suitable for sending to Apex to enable Plaid-Apex integrations.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.processor().createApexProcessorToken(
    ProcessorApexProcessorTokenCreateRequest
        .builder()
        .accessToken("access_token")
        .accountId("account_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**accountId:** `String` — The `account_id` value obtained from the `onSuccess` callback in Link
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## WebhookEvents
<details><summary><code>client.webhookEvents.list(request) -> BetaWebhookEventsListResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/beta/webhook_events/list` returns the webhooks Plaid sent to your account in the last 7 days, including webhooks that weren't delivered. Use it to recover webhooks your endpoint missed. Events are returned oldest first.

`TRANSACTIONS` webhooks are not included. To recover Transactions updates, use [`/transactions/sync`](https://plaid.com/docs/api/products/transactions/#transactionssync).

To page through events, omit `cursor` on your first request, then pass the previous response's `next_cursor` on each later request. Store `next_cursor` even when `has_more` is `false`, so your next poll returns only newer events.

Filters are optional. An event matches a filter if it matches any of the filter's values, and must match every filter you provide. A request can include up to 100 `item_ids`, and up to 10 values each in `webhook_types` and `webhook_codes`.

Events older than 7 days are not retained. If your cursor or `start_time` is older than that, the request fails with `WEBHOOK_EVENTS_CURSOR_EXPIRED` or `WEBHOOK_EVENTS_START_TIME_OUT_OF_RANGE`.

If a request takes too long, it fails with `REQUEST_TIMEOUT` (HTTP 504). Retry the request. If it keeps timing out, add `item_ids`, or remove `webhook_types`, `webhook_codes`, and `delivery_statuses` and filter the returned events yourself. You can keep using the same `cursor` when you change filters.

This endpoint is in beta and may change in backwards-incompatible ways. Send feedback to building@plaid.com.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.webhookEvents().list(
    BetaWebhookEventsListRequest
        .builder()
        .count(100)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**cursor:** `Optional<String>` — The `next_cursor` from a previous `/beta/webhook_events/list` response. Omit on your first request. If provided, `start_time` is ignored.
    
</dd>
</dl>

<dl>
<dd>

**startTime:** `Optional<OffsetDateTime>` — Return events sent at or after this time, in ISO 8601 format. Must be within the last 7 days. Ignored if `cursor` is provided. If you omit both `cursor` and `start_time`, results start with the oldest retained event.
    
</dd>
</dl>

<dl>
<dd>

**count:** `Optional<Integer>` — The maximum number of webhook events to return. Fewer events may be returned even when more are available; use `has_more` to determine whether to request another page.
    
</dd>
</dl>

<dl>
<dd>

**webhookTypes:** `Optional<List<String>>` — Return only events with these webhook types, for example `ITEM`. Case-sensitive. Up to 10 values.
    
</dd>
</dl>

<dl>
<dd>

**webhookCodes:** `Optional<List<String>>` — Return only events with these webhook codes, for example `ERROR`. Case-sensitive. Up to 10 values.
    
</dd>
</dl>

<dl>
<dd>

**itemIds:** `Optional<List<String>>` — Return only events for these Items. Up to 100 Item IDs.
    
</dd>
</dl>

<dl>
<dd>

**deliveryStatuses:** `Optional<List<WebhookEventDeliveryStatus>>` — Return only events with these delivery statuses.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Webhook
<details><summary><code>client.webhook.getVerificationKey(request) -> WebhookVerificationKeyGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Plaid signs all outgoing webhooks and provides JSON Web Tokens (JWTs) so that you can verify the authenticity of any incoming webhooks to your application. A message signature is included in the `Plaid-Verification` header.

The `/webhook_verification_key/get` endpoint provides a JSON Web Key (JWK) that can be used to verify a JWT.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.webhook().getVerificationKey(
    WebhookVerificationKeyGetRequest
        .builder()
        .keyId("key_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**keyId:** `String` — The key ID ( `kid` ) from the JWT header.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Liabilities
<details><summary><code>client.liabilities.get(request) -> LiabilitiesGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/liabilities/get` endpoint returns various details about an Item with loan or credit accounts. Liabilities data is available primarily for US financial institutions, with some limited coverage of Canadian institutions. Supported account types are account type `credit` with account subtype `credit card` or `paypal`; and account type `loan` with account subtype `auto`, `commercial`, `commercial line of credit`, `consumer`, `home equity`, `home equity loan`, `line of credit`, `loan`, `mortgage`, or `student`. To limit accounts listed in Link to types and subtypes supported by Liabilities, you can use the `account_filters` parameter when [creating a Link token](https://plaid.com/docs/api/link/#linktokencreate).

To receive the expanded loan subtype values, use plaid-go 10.1.0 or later, plaid-java 44.0.0 or later, plaid-python 8.3.0 or later, or plaid-ruby 14.4.0 or later. Earlier client library versions may receive `loan` instead of `home equity loan` and `line of credit` instead of `commercial line of credit`.

The types of information returned by Liabilities can include balances and due dates, loan terms, and account details such as original loan amount and guarantor. Data is refreshed approximately once per day; the latest data can be retrieved by calling `/liabilities/get`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.liabilities().get(
    LiabilitiesGetRequest
        .builder()
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<LiabilitiesGetRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## PaymentInitiation
<details><summary><code>client.paymentInitiation.createRecipient(request) -> PaymentInitiationRecipientCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Create a payment recipient for payment initiation.  The recipient must be in Europe, within a country that is a member of the Single Euro Payments Area (SEPA) or a non-Eurozone country [supported](https://support.plaid.com/hc/en-us/articles/27895826947735-What-Plaid-products-are-supported-in-each-country-and-region) by Plaid. For a standing order (recurring) payment, the recipient must be in the UK.

It is recommended to use `bacs` in the UK and `iban` in EU.

The endpoint is idempotent: if a developer has already made a request with the same payment details, Plaid will return the same `recipient_id`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.paymentInitiation().createRecipient(
    PaymentInitiationRecipientCreateRequest
        .builder()
        .name("name")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**name:** `String` — The name of the recipient. We recommend using strings of length 18 or less and avoid special characters to ensure compatibility with all institutions.
    
</dd>
</dl>

<dl>
<dd>

**iban:** `Optional<String>` — The International Bank Account Number (IBAN) for the recipient. If Bacs data is not provided, an IBAN is required.
    
</dd>
</dl>

<dl>
<dd>

**bacs:** `Optional<RecipientBacsNullable>` 
    
</dd>
</dl>

<dl>
<dd>

**address:** `Optional<PaymentInitiationAddress>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.paymentInitiation.reversePayment(request) -> PaymentInitiationPaymentReverseResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Reverse a settled payment from a Plaid virtual account.

The original payment must be in a settled state to be refunded.
To refund partially, specify the amount as part of the request.
If the amount is not specified, the refund amount will be equal to all
of the remaining payment amount that has not been refunded yet.

The refund will go back to the source account that initiated the payment.
The original payment must have been initiated to a Plaid virtual account
so that this account can be used to initiate the refund.

Providing counterparty information such as date of birth and address increases
the likelihood of refund being successful without human intervention.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.paymentInitiation().reversePayment(
    PaymentInitiationPaymentReverseRequest
        .builder()
        .paymentId("payment_id")
        .idempotencyKey("idempotency_key")
        .reference("reference")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**paymentId:** `String` — The ID of the payment to reverse
    
</dd>
</dl>

<dl>
<dd>

**idempotencyKey:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**reference:** `String` — A reference for the refund. This must be a string of 6 to 18 characters containing only letters, numbers, and spaces. The characters must not all be the same.
    
</dd>
</dl>

<dl>
<dd>

**amount:** `Optional<PaymentAmountToRefund>` 
    
</dd>
</dl>

<dl>
<dd>

**counterpartyDateOfBirth:** `Optional<LocalDate>` — The counterparty's birthdate, in [ISO 8601](https://wikipedia.org/wiki/ISO_8601) (YYYY-MM-DD) format.
    
</dd>
</dl>

<dl>
<dd>

**counterpartyAddress:** `Optional<PaymentInitiationAddress>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.paymentInitiation.getRecipient(request) -> PaymentInitiationRecipientGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Get details about a payment recipient you have previously created.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.paymentInitiation().getRecipient(
    PaymentInitiationRecipientGetRequest
        .builder()
        .recipientId("recipient_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**recipientId:** `String` — The ID of the recipient
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.paymentInitiation.listRecipients(request) -> SyncPagingIterable&amp;lt;PaymentInitiationRecipient&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/payment_initiation/recipient/list` endpoint lists the payment recipients that you have previously created.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.paymentInitiation().listRecipients(
    PaymentInitiationRecipientListRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**count:** `Optional<Integer>` — The maximum number of recipients to return. If `count` is not specified, a maximum of 100 recipients will be returned, beginning with the recipient at the cursor (if specified).
    
</dd>
</dl>

<dl>
<dd>

**cursor:** `Optional<String>` — A value representing the latest recipient to be included in the response. Set this from `next_cursor` received from the previous `/payment_initiation/recipient/list` request. If provided, the response will only contain that recipient and recipients created before it. If omitted, the response will contain recipients starting from the most recent, and in descending order by the `created_at` time.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.paymentInitiation.createPayment(request) -> PaymentInitiationPaymentCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

After creating a payment recipient, you can use the `/payment_initiation/payment/create` endpoint to create a payment to that recipient.  Payments can be one-time or standing order (recurring) and can be denominated in EUR, GBP, or another chosen [currency](https://plaid.com/docs/api/products/payment-initiation/#payment_initiation-payment-create-request-amount-currency).  If making domestic GBP-denominated payments, your recipient must have been created with Bacs numbers. In general, EUR-denominated payments will be sent via SEPA Credit Transfer, GBP-denominated payments will be sent via the Faster Payments network and for non-Eurozone markets typically via the local payment scheme, but the payment network used will be determined by the institution. Payments sent via Faster Payments will typically arrive immediately, while payments sent via SEPA Credit Transfer or other local payment schemes will typically arrive in one business day.

Standing orders (recurring payments) must be denominated in GBP and can only be sent to recipients in the UK. Once created, standing order payments cannot be modified or canceled via the API. An end user can cancel or modify a standing order directly on their banking application or website, or by contacting the bank. Standing orders will follow the payment rules of the underlying rails (Faster Payments in UK). Payments can be sent Monday to Friday, excluding bank holidays. If the pre-arranged date falls on a weekend or bank holiday, the payment is made on the next working day. It is not possible to guarantee the exact time the payment will reach the recipient's account, although at least 90% of standing order payments are sent by 6am.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.paymentInitiation().createPayment(
    PaymentInitiationPaymentCreateRequest
        .builder()
        .recipientId("recipient_id")
        .reference("reference")
        .amount(
            PaymentAmount
                .builder()
                .currency(PaymentAmountCurrency.GBP)
                .value(1.1)
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**recipientId:** `String` — The ID of the recipient the payment is for.
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` — The `user_id` of the end user the payment is initiated for, as returned by [`/user/create`](https://plaid.com/docs/api/users/#usercreate). The user must have a `name` and either an email address or a phone number. Required for new integrations.
    
</dd>
</dl>

<dl>
<dd>

**reference:** `String` 

A reference for the payment. This must be a string of at most 18 characters containing only letters, numbers, and spaces (since not all institutions support them).
In order to track settlement via Payment Confirmation, each payment must have a unique reference. If the reference provided through the API is not unique, Plaid will adjust it.
Some institutions may limit the reference to less than 18 characters. If necessary, Plaid will adjust the reference by truncating it to fit the institution's requirements.
Both the originally provided and automatically adjusted references (if any) can be found in the `reference` and `adjusted_reference` fields, respectively.
    
</dd>
</dl>

<dl>
<dd>

**amount:** `PaymentAmount` 
    
</dd>
</dl>

<dl>
<dd>

**schedule:** `Optional<ExternalPaymentScheduleRequest>` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<ExternalPaymentOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.paymentInitiation.createPaymentToken(request) -> PaymentInitiationPaymentTokenCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/payment_initiation/payment/token/create` endpoint has been deprecated. New Plaid customers will be unable to use this endpoint, and existing customers are encouraged to migrate to the newer, `link_token`-based flow. The recommended flow is to provide the `payment_id` to `/link/token/create`, which returns a `link_token` used to initialize Link.

The `/payment_initiation/payment/token/create` endpoint is used to create a `payment_token`, which can then be used in Link initialization to enter a payment initiation flow. You can only use a `payment_token` once. If this attempt fails, the end user aborts the flow, or the token expires, you will need to create a new payment token. Creating a new payment token does not require end user input.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.paymentInitiation().createPaymentToken(
    PaymentInitiationPaymentTokenCreateRequest
        .builder()
        .paymentId("payment_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**paymentId:** `String` — The `payment_id` returned from `/payment_initiation/payment/create`.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.paymentInitiation.createConsent(request) -> PaymentInitiationConsentCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/payment_initiation/consent/create` endpoint is used to create a payment consent, which can be used to initiate payments on behalf of the user. Payment consents are created with `UNAUTHORISED` status by default and must be authorised by the user before payments can be initiated.

Consents can be limited in time and scope, and have constraints that describe limitations for payments.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.paymentInitiation().createConsent(
    PaymentInitiationConsentCreateRequest
        .builder()
        .recipientId("recipient_id")
        .reference("reference")
        .constraints(
            PaymentInitiationConsentConstraints
                .builder()
                .maxPaymentAmount(
                    PaymentAmount
                        .builder()
                        .currency(PaymentAmountCurrency.GBP)
                        .value(1.1)
                        .build()
                )
                .periodicAmounts(
                    Arrays.asList(
                        PaymentConsentPeriodicAmount
                            .builder()
                            .amount(
                                PaymentAmount
                                    .builder()
                                    .currency(PaymentAmountCurrency.GBP)
                                    .value(1.1)
                                    .build()
                            )
                            .interval(PaymentConsentPeriodicInterval.DAY)
                            .alignment(PaymentConsentPeriodicAlignment.CALENDAR)
                            .build()
                    )
                )
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**recipientId:** `String` — The ID of the recipient the payment consent is for. The created consent can be used to transfer funds to this recipient only.
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` — The `user_id` of the end user the payment consent is for, as returned by [`/user/create`](https://plaid.com/docs/api/users/#usercreate). The user must have a `name` and either an email address or a phone number. Payments created from this consent inherit this `user_id`. Required for new integrations.
    
</dd>
</dl>

<dl>
<dd>

**reference:** `String` — A reference for the payment consent. This must be a string of at most 18 characters containing only letters, numbers, and spaces.
    
</dd>
</dl>

<dl>
<dd>

**scopes:** `Optional<List<PaymentInitiationConsentScope>>` — An array of payment consent scopes.
    
</dd>
</dl>

<dl>
<dd>

**type:** `Optional<PaymentInitiationConsentType>` 
    
</dd>
</dl>

<dl>
<dd>

**constraints:** `PaymentInitiationConsentConstraints` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<ExternalPaymentInitiationConsentOptions>` 
    
</dd>
</dl>

<dl>
<dd>

**payerDetails:** `Optional<PaymentInitiationConsentPayerDetails>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.paymentInitiation.getConsent(request) -> PaymentInitiationConsentGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/payment_initiation/consent/get` endpoint can be used to check the status of a payment consent, as well as to receive basic information such as recipient and constraints.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.paymentInitiation().getConsent(
    PaymentInitiationConsentGetRequest
        .builder()
        .consentId("consent_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**consentId:** `String` — The `consent_id` returned from `/payment_initiation/consent/create`.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.paymentInitiation.revokeConsent(request) -> PaymentInitiationConsentRevokeResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/payment_initiation/consent/revoke` endpoint can be used to revoke the payment consent. Once the consent is revoked, it is not possible to initiate payments using it.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.paymentInitiation().revokeConsent(
    PaymentInitiationConsentRevokeRequest
        .builder()
        .consentId("consent_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**consentId:** `String` — The consent ID.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.paymentInitiation.executeConsentPayment(request) -> PaymentInitiationConsentPaymentExecuteResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/payment_initiation/consent/payment/execute` endpoint can be used to execute payments using payment consent.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.paymentInitiation().executeConsentPayment(
    PaymentInitiationConsentPaymentExecuteRequest
        .builder()
        .consentId("consent_id")
        .amount(
            PaymentAmount
                .builder()
                .currency(PaymentAmountCurrency.GBP)
                .value(1.1)
                .build()
        )
        .idempotencyKey("idempotency_key")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**consentId:** `String` — The consent ID.
    
</dd>
</dl>

<dl>
<dd>

**amount:** `PaymentAmount` 
    
</dd>
</dl>

<dl>
<dd>

**idempotencyKey:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**reference:** `Optional<String>` 

A reference for the payment. This must be a string of at most 18 characters containing only letters, numbers, and spaces (since not all institutions support them). Some UK banks accept only the consent's `reference` on payments made under the consent. At those banks, Plaid replaces this value with the consent's `reference` and returns the value it sent as `adjusted_reference` in `/payment_initiation/payment/get` and the `PAYMENT_STATUS_UPDATE` webhook.
If not provided, Plaid will automatically fall back to the reference from consent. In order to track settlement via Payment Confirmation, each payment must have a unique reference. If the reference provided through the API is not unique, Plaid will adjust it.
Some institutions may limit the reference to less than 18 characters. If necessary, Plaid will adjust the reference by truncating it to fit the institution's requirements.
Both the originally provided and automatically adjusted references (if any) can be found in the `reference` and `adjusted_reference` fields, respectively.
    
</dd>
</dl>

<dl>
<dd>

**scope:** `Optional<PaymentInitiationConsentPaymentExecuteRequestScope>` 

Deprecated, payments will be executed within the type of the consent.

A scope of the payment. Must be one of the scopes mentioned in the consent.
Optional if the appropriate consent has only one scope defined, required otherwise.
    
</dd>
</dl>

<dl>
<dd>

**processingMode:** `Optional<PaymentInitiationConsentProcessingMode>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.paymentInitiation.getPayment(request) -> PaymentInitiationPaymentGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/payment_initiation/payment/get` endpoint can be used to check the status of a payment, as well as to receive basic information such as recipient and payment amount. In the case of standing orders, the `/payment_initiation/payment/get` endpoint will provide information about the status of the overall standing order itself; the API cannot be used to retrieve payment status for individual payments within a standing order.

Polling for status updates in Production is highly discouraged. Repeatedly calling `/payment_initiation/payment/get` to check a payment's status is unreliable and may trigger API rate limits. Only the `PAYMENT_STATUS_UPDATE` webhook should be used to receive real-time status updates in Production.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.paymentInitiation().getPayment(
    PaymentInitiationPaymentGetRequest
        .builder()
        .paymentId("payment_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**paymentId:** `String` — The `payment_id` returned from `/payment_initiation/payment/create`.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.paymentInitiation.listPayments(request) -> SyncPagingIterable&amp;lt;PaymentInitiationPayment&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/payment_initiation/payment/list` endpoint can be used to retrieve all created payments. By default, the 10 most recent payments are returned. You can request more payments and paginate through the results using the optional `count` and `cursor` parameters.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.paymentInitiation().listPayments(
    PaymentInitiationPaymentListRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**count:** `Optional<Integer>` — The maximum number of payments to return. If `count` is not specified, a maximum of 10 payments will be returned, beginning with the most recent payment before the cursor (if specified).
    
</dd>
</dl>

<dl>
<dd>

**cursor:** `Optional<OffsetDateTime>` — A string in RFC 3339 format (i.e. "2019-12-06T22:35:49Z"). Only payments created before the cursor will be returned.
    
</dd>
</dl>

<dl>
<dd>

**consentId:** `Optional<String>` — The consent ID. If specified, only payments, executed using this consent, will be returned.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Investments
<details><summary><code>client.investments.getHoldings(request) -> InvestmentsHoldingsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/investments/holdings/get` endpoint allows developers to receive user-authorized stock position data for `investment`-type accounts.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.investments().getHoldings(
    InvestmentsHoldingsGetRequest
        .builder()
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<InvestmentHoldingsGetRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.investments.getTransactions(request) -> SyncPagingIterable&amp;lt;InvestmentTransaction&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/investments/transactions/get` endpoint allows developers to retrieve up to 24 months of user-authorized transaction data for investment accounts.

Transactions are returned in reverse-chronological order, and the sequence of transaction ordering is stable and will not shift.

Due to the potentially large number of investment transactions associated with an Item, results are paginated. Manipulate the count and offset parameters in conjunction with the `total_investment_transactions` response body field to fetch all available investment transactions.

What `/investments/transactions/get` returns right after Investments is added depends on how it was added:

- If Investments was in `required_if_supported_products`, or in `products` with `investments.async_update` set to `true`, Plaid fetches the history in the background. Until the `INVESTMENTS_TRANSACTIONS: HISTORICAL_UPDATE` webhook fires, the endpoint returns only a short recent history (typically up to 30 days). `investments.async_update` is always `true` for Plaid teams created on or after November 18, 2026.
- If Investments was in `optional_products`, Plaid fetches the history only after Link. For Plaid teams created on or after November 18, 2026, the endpoint returns a `PRODUCT_NOT_READY` error until the `HISTORICAL_UPDATE` webhook fires. For older teams, Plaid waits for the data.
- If Investments was in `products` and `investments.async_update` was `false` or omitted, Plaid fetched the full history during Link, so it's available right away.
- If Investments was added after Link and `options.async_update` is false, Plaid waits for the data, so the first call may take one to two minutes to return.
- If Investments was added after Link and `options.async_update` is true, the endpoint returns a `PRODUCT_NOT_READY` error until the `HISTORICAL_UPDATE` webhook fires. `options.async_update` is always true for Plaid teams created on or after November 18, 2026.

For details, see [Investments transactions initialization behavior](https://plaid.com/docs/investments/#investments-transactions-initialization-behavior).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.investments().getTransactions(
    InvestmentsTransactionsGetRequest
        .builder()
        .accessToken("access_token")
        .startDate(LocalDate.parse("2023-01-15"))
        .endDate(LocalDate.parse("2023-01-15"))
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**startDate:** `LocalDate` — The earliest date for which to fetch transaction history. Dates should be formatted as YYYY-MM-DD. Plaid returns all investment transaction history stored for the Item (up to 2 years prior to the initial linking of the Item).
    
</dd>
</dl>

<dl>
<dd>

**endDate:** `LocalDate` — The most recent date for which to fetch transaction history. Dates should be formatted as YYYY-MM-DD.
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<InvestmentsTransactionsGetRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.investments.refresh(request) -> InvestmentsRefreshResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/investments/refresh` is an optional endpoint for users of the Investments product. It initiates an on-demand extraction to fetch the newest investment holdings and transactions for an Item. This on-demand extraction takes place in addition to the periodic extractions that automatically occur one or more times per day for any Investments-enabled Item. If changes to investments are discovered after calling `/investments/refresh`, Plaid will fire webhooks: [`HOLDINGS: DEFAULT_UPDATE`](https://plaid.com/docs/api/products/investments/#holdings-default_update) if any new holdings are detected, and [`INVESTMENTS_TRANSACTIONS: DEFAULT_UPDATE`](https://plaid.com/docs/api/products/investments/#investments_transactions-default_update) if any new investment transactions are detected. This webhook will typically not fire in the Sandbox environment, due to the lack of dynamic investment transactions and holdings data. To test this webhook in Sandbox, call `/sandbox/item/fire_webhook`. Updated holdings and investment transactions can be fetched by calling `/investments/holdings/get` and `/investments/transactions/get`. Note that the `/investments/refresh` endpoint is not supported by all institutions. If called on an Item from an institution that does not support this functionality, it will return a `PRODUCTS_NOT_SUPPORTED` error.

As this endpoint triggers a synchronous request for fresh data, latency may be higher than for other Plaid endpoints (typically less than 10 seconds, but occasionally up to 30 seconds or more); if you encounter errors, you may find it necessary to adjust your timeout period when making requests.

`/investments/refresh` is offered as an add-on to Investments and has a separate [fee model](https://plaid.com/docs/account/billing/#per-request-flat-fee). To request access to this endpoint, submit a [product access request](https://dashboard.plaid.com/team/products) or contact your Plaid account manager.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.investments().refresh(
    InvestmentsRefreshRequest
        .builder()
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.investments.getAuth(request) -> InvestmentsAuthGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/investments/auth/get` endpoint allows developers to receive user-authorized data to facilitate the transfer of holdings
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.investments().getAuth(
    InvestmentsAuthGetRequest
        .builder()
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<InvestmentsAuthGetRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Link
<details><summary><code>client.link.createToken(request) -> LinkTokenCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/link/token/create` endpoint creates a `link_token`, which is required as a parameter when initializing Link. Once Link has been initialized, it returns a `public_token`. For most Plaid products, the `public_token` is saved and exchanged for an `access_token` via `/item/public_token/exchange` as part of the main Link flow. For more details, see the [Link flow overview](https://plaid.com/docs/link/#link-flow-overview).

A `link_token` generated by `/link/token/create` is also used to initialize other Link flows, such as the [update mode](https://plaid.com/docs/link/update-mode) flow for tokens with expired credentials, or the Identity Verification flow.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.link().createToken(
    LinkTokenCreateRequest
        .builder()
        .clientName("client_name")
        .language("language")
        .countryCodes(
            Arrays.asList(CountryCode.US)
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**clientName:** `String` — The name of your application, as it should be displayed in Link. Maximum length of 30 characters. If a value longer than 30 characters is provided, Link will display "This Application" instead.
    
</dd>
</dl>

<dl>
<dd>

**language:** `String` 

The language that Link should be displayed in. When initializing with Identity Verification, this field is not used; for more details, see [Identity Verification supported languages](https://plaid.com/docs/identity-verification/#supported-languages).

Supported languages are:
- Danish (`'da'`)
- Dutch (`'nl'`)
- English (`'en'`)
- Estonian (`'et'`)
- French (`'fr'`)
- German (`'de'`)
- Haitian Creole (`'ht'`)
- Hindi (`'hi'`)
- Italian (`'it'`)
- Latvian (`'lv'`)
- Lithuanian (`'lt'`)
- Norwegian Bokmål (`'nb'`)
- Polish (`'pl'`)
- Portuguese (`'pt'`)
- Romanian (`'ro'`)
- Spanish (`'es'`)
- Swedish (`'sv'`)
- Vietnamese (`'vi'`)

When using a Link customization, the language configured here must match the setting in the customization, or the customization will not be applied.
    
</dd>
</dl>

<dl>
<dd>

**countryCodes:** `List<CountryCode>` 

Specify an array of Plaid-supported country codes using the ISO-3166-1 alpha-2 country code standard. Institutions from all listed countries will be shown. For a complete mapping of supported products by country, see [What Plaid products are supported in each country and region?](https://support.plaid.com/hc/en-us/articles/27895826947735-What-Plaid-products-are-supported-in-each-country-and-region). For access to additional countries beyond what you have been approved for, [contact sales](https://plaid.com/contact/), your account manager, or support.

If using Identity Verification, `country_codes` should be set to the country where your company is based, not the country where your user is located. For all other products, `country_codes` represents the location of your user's financial institution.

If Link is launched with multiple country codes, every product you specify, in any product array, must be enabled for your account in all of the listed countries; otherwise, the request fails with an `INVALID_PRODUCT` error. While all countries are enabled by default in Sandbox, in Production only the countries you have requested access for are shown. To request access to additional countries, [file a product access Support ticket](https://dashboard.plaid.com/support/new/product-and-development/product-troubleshooting/request-product-access) via the Plaid dashboard.

If using a Link customization, make sure the country codes in the customization match those specified in `country_codes`, or the customization may not be applied.

If using the Auth features Instant Match, Instant Micro-deposits, Same-Day Micro-deposits, or Automated Micro-deposits, `country_codes` must be set to `['US']`. If using Database Auth, `country_codes` must be set to `['US']` or `['CA']`.
    
</dd>
</dl>

<dl>
<dd>

**user:** `Optional<LinkTokenCreateRequestUser>` 
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` — A `user_id` generated using `/user/create`. Required for integrations that began using Plaid Protect, Multi-Item Link, or Plaid Check Consumer Report after December 10, 2025. Required for new integrations that use Payment Initiation, Variable Recurring Payments, or Virtual Accounts. For more details, see [New User APIs](https://plaid.com/docs/api/users/user-apis). One of either the `user_id` or the `user` field is required.
    
</dd>
</dl>

<dl>
<dd>

**products:** `Optional<List<Products>>` 

List of Plaid product(s) that the linked Item must support. If launching Link in update mode, should be omitted (unless you are using update mode to add a credit product, such as Assets, Statements, Income, or Plaid Check Consumer Report, to an existing Item); at least one `product` is required otherwise.

To maximize the number of institutions and accounts available, initialize Link with the minimal product set required for your use case, as the products specified will limit which institutions and account types will be available to your users in Link. Only institutions that support *all* requested products can be selected; if a user attempts to select an institution that does not support a listed product, a "Connectivity not supported" error message will appear in Link. For each specified product, the Item connected by the user must contain at least one compatible account. For details on compatible product / account type combinations, see [the account type/product support matrix](https://plaid.com/docs/api/accounts/#account-type--product-support-matrix).

To add products without limiting the institution list or account types, use the [`optional_products`](https://plaid.com/docs/api/link/#link-token-create-request-optional-products) or  [`required_if_supported_products`](https://plaid.com/docs/api/link/#link-token-create-request-required-if-supported-products) fields. Products can also be added to an Item by calling the product endpoint after obtaining an access token; this may require the product to be listed in the [`additional_consented_products`](https://plaid.com/docs/api/link/#link-token-create-request-additional-consented-products) array. For details, see [Choosing when to initialize products](https://plaid.com/docs/link/initializing-products/).

`balance` is *not* a valid value, the Balance product does not require explicit initialization and will automatically be initialized when any other product is initialized.

Note that, unless you have opted to disable Instant Match support, institutions that support Instant Match will also be shown in Link if `auth` is specified as a product, even though these institutions do not contain `auth` in their product array.

In Production, you will be billed for each product that you specify when initializing Link. Note that a product cannot be removed from an Item once the Item has been initialized with that product. To stop billing on an Item for subscription-based products, such as Liabilities, Investments, and Transactions, remove the Item via `/item/remove`.
    
</dd>
</dl>

<dl>
<dd>

**requiredIfSupportedProducts:** `Optional<List<Products>>` 

List of Plaid product(s) you wish to use only if the institution and account(s) selected by the user support the product. Institutions that do not support these products will still be shown in Link. The products will only be extracted and billed if the user selects an institution and account type that supports them.

There should be no overlap between this array and the `products`, `optional_products`, or `additional_consented_products` arrays. The `products` array must have at least one product.

For more details on using this feature, see [Required if Supported Products](https://plaid.com/docs/link/initializing-products/#required-if-supported-products).
    
</dd>
</dl>

<dl>
<dd>

**optionalProducts:** `Optional<List<Products>>` 

List of Plaid product(s) that will enhance the consumer's use case, but that your app can function without. Plaid will attempt to fetch data for these products on a best-effort basis, and failure to support these products will not affect Item creation.

There should be no overlap between this array and the `products`, `required_if_supported_products`, or `additional_consented_products` arrays. The `products` array must have at least one product.

For more details on using this feature, see [Optional Products](https://plaid.com/docs/link/initializing-products/#optional-products).
    
</dd>
</dl>

<dl>
<dd>

**additionalConsentedProducts:** `Optional<List<Products>>` 

List of additional Plaid product(s) you wish to collect consent for to support your use case. These products will not be billed until you start using them by calling the relevant endpoints.

`balance` is *not* a valid value, the Balance product does not require explicit initialization and will automatically have consent collected.

Institutions that do not support these products will still be shown in Link.

There should be no overlap between this array and the `products`, `required_if_supported_products`, or `optional_products` arrays.

If you include `signal` in `additional_consented_products`, you will need to call [`/signal/prepare`](https://plaid.com/docs/api/products/signal/#signalprepare) before calling `/signal/evaluate` for the first time on an Item in order to get the most accurate results. For more details, see [`/signal/prepare`](https://plaid.com/docs/api/products/signal/#signalprepare).
    
</dd>
</dl>

<dl>
<dd>

**webhook:** `Optional<String>` — The destination URL to which any webhooks should be sent. Note that webhooks for Payment Initiation (e-wallet transactions only), Transfer, Bank Transfer (including Auth micro-deposit notification webhooks), Monitor, and Identity Verification are configured via the Dashboard instead. In update mode, this field will not have an effect; to update the webhook receiver endpoint for an existing Item, use `/item/webhook/update` instead.
    
</dd>
</dl>

<dl>
<dd>

**accessToken:** `Optional<String>` — The `access_token` associated with the Item to update or reference, used when updating, modifying, or accessing an existing `access_token`. Used when launching Link in update mode, when completing the Same-Day Micro-deposit (manual) flow, or (optionally) when initializing Link for a returning user as part of the Transfer UI flow.
    
</dd>
</dl>

<dl>
<dd>

**accessTokens:** `Optional<List<String>>` — A list of access tokens associated with the items to update in Link update mode for the Assets product. Using this instead of the `access_token` field allows the updating of multiple items at once. This feature is in closed beta, please contact your account manager for more info.
    
</dd>
</dl>

<dl>
<dd>

**linkCustomizationName:** `Optional<String>` — The name of the Link customization from the Plaid Dashboard to be applied to Link. If not specified, the `default` customization will be used. When using a Link customization, the language in the customization must match the language selected via the `language` parameter, and the countries in the customization should match the country codes selected via `country_codes`.
    
</dd>
</dl>

<dl>
<dd>

**appearanceMode:** `Optional<LinkTokenCreateRequestAppearanceMode>` 
    
</dd>
</dl>

<dl>
<dd>

**redirectUri:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**androidPackageName:** `Optional<String>` — The name of your app's Android package. Required if using the `link_token` to initialize Link on Android. Any package name specified here must also be added to the Allowed Android package names setting on the [developer dashboard](https://dashboard.plaid.com/team/api). When creating a `link_token` for initializing Link on other platforms, `android_package_name` must be left blank and `redirect_uri` should be used instead.
    
</dd>
</dl>

<dl>
<dd>

**institutionData:** `Optional<LinkTokenCreateInstitutionData>` 
    
</dd>
</dl>

<dl>
<dd>

**cardSwitch:** `Optional<LinkTokenCreateCardSwitch>` 
    
</dd>
</dl>

<dl>
<dd>

**accountFilters:** `Optional<LinkTokenAccountFilters>` 
    
</dd>
</dl>

<dl>
<dd>

**euConfig:** `Optional<LinkTokenEuConfig>` 
    
</dd>
</dl>

<dl>
<dd>

**institutionId:** `Optional<String>` — Used for certain legacy use cases
    
</dd>
</dl>

<dl>
<dd>

**paymentConfiguration:** `Optional<LinkTokenCreateRequestPaymentConfiguration>` 
    
</dd>
</dl>

<dl>
<dd>

**paymentInitiation:** `Optional<LinkTokenCreateRequestPaymentInitiation>` 
    
</dd>
</dl>

<dl>
<dd>

**employment:** `Optional<LinkTokenCreateRequestEmployment>` 
    
</dd>
</dl>

<dl>
<dd>

**incomeVerification:** `Optional<LinkTokenCreateRequestIncomeVerification>` 
    
</dd>
</dl>

<dl>
<dd>

**baseReport:** `Optional<LinkTokenCreateRequestBaseReport>` 
    
</dd>
</dl>

<dl>
<dd>

**creditPartnerInsights:** `Optional<LinkTokenCreateRequestCreditPartnerInsights>` 
    
</dd>
</dl>

<dl>
<dd>

**craOptions:** `Optional<LinkTokenCreateRequestCraOptions>` 
    
</dd>
</dl>

<dl>
<dd>

**craReportParameter:** `Optional<LinkTokenCreateRequestCraReportParameter>` 
    
</dd>
</dl>

<dl>
<dd>

**consumerReportPermissiblePurpose:** `Optional<ConsumerReportPermissiblePurpose>` 
    
</dd>
</dl>

<dl>
<dd>

**auth:** `Optional<LinkTokenCreateRequestAuth>` 
    
</dd>
</dl>

<dl>
<dd>

**transfer:** `Optional<LinkTokenCreateRequestTransfer>` 
    
</dd>
</dl>

<dl>
<dd>

**update:** `Optional<LinkTokenCreateRequestUpdate>` 
    
</dd>
</dl>

<dl>
<dd>

**identityVerification:** `Optional<LinkTokenCreateRequestIdentityVerification>` 
    
</dd>
</dl>

<dl>
<dd>

**statements:** `Optional<LinkTokenCreateRequestStatements>` 
    
</dd>
</dl>

<dl>
<dd>

**thirdPartyUserToken:** `Optional<String>` — A third party user token associated with the current user.
    
</dd>
</dl>

<dl>
<dd>

**investments:** `Optional<LinkTokenInvestments>` 
    
</dd>
</dl>

<dl>
<dd>

**investmentsAuth:** `Optional<LinkTokenInvestmentsAuth>` 
    
</dd>
</dl>

<dl>
<dd>

**hostedLink:** `Optional<LinkTokenCreateHostedLink>` 
    
</dd>
</dl>

<dl>
<dd>

**transactions:** `Optional<LinkTokenTransactions>` 
    
</dd>
</dl>

<dl>
<dd>

**cashflowReport:** `Optional<LinkTokenCashflowReport>` 
    
</dd>
</dl>

<dl>
<dd>

**craEnabled:** `Optional<Boolean>` — If `true`, request a CRA connection. Defaults to `false`.
    
</dd>
</dl>

<dl>
<dd>

**identity:** `Optional<LinkTokenCreateIdentity>` 
    
</dd>
</dl>

<dl>
<dd>

**financekitSupported:** `Optional<Boolean>` — If `true`, indicates that client supports linking FinanceKit / AppleCard items. Defaults to `false`.
    
</dd>
</dl>

<dl>
<dd>

**nativePasskeySupported:** `Optional<Boolean>` — Whether the app build opening this Link token may use native passkey sign-in and creation. On iOS, set `true` only for builds whose Associated Domains entitlement includes `webcredentials:plaid.com`; omitted or `null` means `false`. On Android, omitted or `null` means native passkeys are on for apps whose package and signing certificate are registered with Plaid; set `false` to turn them off.
    
</dd>
</dl>

<dl>
<dd>

**enableMultiItemLink:** `Optional<Boolean>` — If `true`, enable linking multiple items in the same Link session. Defaults to `false`.
    
</dd>
</dl>

<dl>
<dd>

**userToken:** `Optional<String>` — A user token generated using `/user/create`. Any Item created during the Link session will be associated with the user. Integrations that began using Plaid Protect, Multi-Item Link, or Plaid Check Consumer Report before December 10, 2025 use this field instead of the `user_id`.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.link.getToken(request) -> LinkTokenGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/link/token/get` endpoint gets information about a Link session, including all callbacks fired during the session along with their metadata, including the public token. This endpoint is used with Link flows that don't provide a public token via frontend callbacks, such as the [Hosted Link flow](https://plaid.com/docs/link/hosted-link/) and the [Multi-Item Link flow](https://plaid.com/docs/link/multi-item-link/). It also can be useful for debugging purposes.

By default, this endpoint will only return complete event data for Hosted Link sessions. To use `/link/token/get` to retrieve event data for non-Hosted-Link sessions, contact your account manager to request that your account be enabled for Link events. If you do not have an account manager, you can submit this request via a support ticket. Enablement for Link events will also cause you to receive additional webhooks related to Link events, such as the `SESSION_FINISHED` and `EVENTS` webhook.

When called with a delegated OAuth access token, this endpoint returns a reduced view of the session for the delegate. Only `link_token`, `created_at`, `expiration`, and each session's `link_session_id`, `started_at`, `finished_at`, and `results.item_add_results[].public_token` are populated; `public_token` holds the delegate's own `delegated-public-` token, never the customer's public token. All other fields are withheld and carry no information about the session: arrays such as `metadata.initial_products` and `item_add_results[].accounts` are empty, fields such as `metadata.webhook` and `item_add_results[].institution` are `null`, and `user_id`, `events`, `on_success`, `on_exit`, and `exit` are omitted. A delegated public token can be retrieved for 30 minutes after it is created. Item adds whose delegated public token is no longer available are omitted from `item_add_results`, and if none remain the request fails with `INVALID_LINK_TOKEN`; start a new Link session to continue.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.link().getToken(
    LinkTokenGetRequest
        .builder()
        .linkToken("link_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**linkToken:** `String` — A `link_token` from a previous invocation of `/link/token/create`
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.link.exchangeOauthCorrelationId(request) -> LinkOAuthCorrelationIdExchangeResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Exchange an OAuth `link_correlation_id` for the corresponding `link_token`. The `link_correlation_id` is only available for `payment_initiation` products and is provided to the client via the OAuth `redirect_uri` as a query parameter.
The `link_correlation_id` is ephemeral and expires in a brief period, after which it can no longer be exchanged for the `link_token`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.link().exchangeOauthCorrelationId(
    LinkOAuthCorrelationIdExchangeRequest
        .builder()
        .linkCorrelationId("link_correlation_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**linkCorrelationId:** `String` — A `link_correlation_id` from a received OAuth redirect URI callback
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Session
<details><summary><code>client.session.createToken(request) -> SessionTokenCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/session/token/create` is used to create a Link token for Layer. The returned Link token is used as a parameter when initializing the Link SDK. For more details, see the [Link flow overview](https://plaid.com/docs/link/#link-flow-overview).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.session().createToken(
    SessionTokenCreateRequest
        .builder()
        .templateId("template_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**templateId:** `String` — The id of a template defined in Plaid Dashboard
    
</dd>
</dl>

<dl>
<dd>

**user:** `Optional<SessionTokenCreateRequestUser>` 
    
</dd>
</dl>

<dl>
<dd>

**redirectUri:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**androidPackageName:** `Optional<String>` — The name of your app's Android package. Required if using the session token to initialize Layer on Android. Any package name specified here must also be added to the Allowed Android package names setting on the [developer dashboard](https://dashboard.plaid.com/team/api). When creating a session token for initializing Layer on other platforms, `android_package_name` must be left blank and `redirect_uri` should be used instead.
    
</dd>
</dl>

<dl>
<dd>

**webhook:** `Optional<String>` — The destination URL to which any webhooks should be sent. If you use the same webhook listener for all Sandbox or all Production activity, set this value in the Layer template editor in the Dashboard instead. Only provide a value in this field if you need to use multiple webhook URLs per environment (an uncommon use case). If provided, a value in this field will take priority over webhook values set in the Layer template editor.
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Transfer
<details><summary><code>client.transfer.get(request) -> TransferGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/transfer/get` endpoint fetches information about the transfer corresponding to the given `transfer_id` or `authorization_id`. One of `transfer_id` or `authorization_id` must be populated but not both.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().get(
    TransferGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**transferId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**authorizationId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**originatorClientId:** `Optional<String>` — The Plaid client ID of the transfer originator. Should only be present if `client_id` is a third-party sender (TPS).
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.create(request) -> TransferCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/create` endpoint to initiate a new transfer. This endpoint is retryable and idempotent; if a transfer with the provided `authorization_id` has already been created, it will return the transfer details without creating a new transfer. A transfer may still be created if a 500 error is returned; to detect this scenario, use [Transfer events](https://plaid.com/docs/transfer/reconciling-transfers/).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().create(
    TransferCreateRequest
        .builder()
        .accessToken("access_token")
        .accountId("account_id")
        .authorizationId("authorization_id")
        .description("description")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**idempotencyKey:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**accountId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**authorizationId:** `String` — Plaid's unique identifier for a transfer authorization. This parameter also serves the purpose of acting as an idempotency identifier.
    
</dd>
</dl>

<dl>
<dd>

**type:** `Optional<TransferType>` 
    
</dd>
</dl>

<dl>
<dd>

**network:** `Optional<TransferNetwork>` 
    
</dd>
</dl>

<dl>
<dd>

**amount:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**description:** `String` 

The transfer description, maximum of 15 characters. Should represent why the money is moving, not your company name. For recommendations on setting the `description` field to avoid ACH returns, see [Description field recommendations](https://www.plaid.com/docs/transfer/creating-transfers/#description-field-recommendations).

If reprocessing a returned transfer, the `description` field must be `"Retry 1"` or `"Retry 2"`. You may retry a transfer up to 2 times, within 180 days of creating the original transfer. Only transfers that were returned with code `R01` or `R09` may be retried.
    
</dd>
</dl>

<dl>
<dd>

**achClass:** `Optional<AchClass>` 
    
</dd>
</dl>

<dl>
<dd>

**user:** `Optional<TransferUserInRequestDeprecated>` 
    
</dd>
</dl>

<dl>
<dd>

**metadata:** `Optional<Map<String, Optional<String>>>` 
    
</dd>
</dl>

<dl>
<dd>

**originationAccountId:** `Optional<String>` — Plaid's unique identifier for the origination account for this transfer. If you have more than one origination account, this value must be specified. Otherwise, this field should be left blank.
    
</dd>
</dl>

<dl>
<dd>

**isoCurrencyCode:** `Optional<String>` — The currency of the transfer amount. The default value is "USD".
    
</dd>
</dl>

<dl>
<dd>

**testClockId:** `Optional<String>` — Plaid's unique identifier for a test clock. This field may only be used when using `sandbox` environment. If provided, the `transfer` is created at the `virtual_time` on the provided `test_clock`.
    
</dd>
</dl>

<dl>
<dd>

**facilitatorFee:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.list(request) -> SyncPagingIterable&amp;lt;Transfer&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/list` endpoint to see a list of all your transfers and their statuses. Results are paginated; use the `count` and `offset` query parameters to retrieve the desired transfers.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().list(
    TransferListRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**startDate:** `Optional<OffsetDateTime>` — The start `created` datetime of transfers to list. This should be in RFC 3339 format (i.e. `2019-12-06T22:35:49Z`)
    
</dd>
</dl>

<dl>
<dd>

**endDate:** `Optional<OffsetDateTime>` — The end `created` datetime of transfers to list. This should be in RFC 3339 format (i.e. `2019-12-06T22:35:49Z`)
    
</dd>
</dl>

<dl>
<dd>

**count:** `Optional<Integer>` — The maximum number of transfers to return.
    
</dd>
</dl>

<dl>
<dd>

**offset:** `Optional<Integer>` — The number of transfers to skip before returning results.
    
</dd>
</dl>

<dl>
<dd>

**originationAccountId:** `Optional<String>` — Filter transfers to only those originated through the specified origination account.
    
</dd>
</dl>

<dl>
<dd>

**originatorClientId:** `Optional<String>` — Filter transfers to only those with the specified originator client.
    
</dd>
</dl>

<dl>
<dd>

**fundingAccountId:** `Optional<String>` — Filter transfers to only those with the specified `funding_account_id`.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.cancel(request) -> TransferCancelResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/cancel` endpoint to cancel a transfer.  A transfer is eligible for cancellation if the `cancellable` property returned by `/transfer/get` is `true`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().cancel(
    TransferCancelRequest
        .builder()
        .transferId("transfer_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**transferId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**originatorClientId:** `Optional<String>` — The Plaid client ID of the transfer originator. Should only be present if `client_id` is a third-party sender (TPS).
    
</dd>
</dl>

<dl>
<dd>

**reasonCode:** `Optional<ReasonCode>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.migrateAccount(request) -> TransferMigrateAccountResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

As an alternative to adding Items via Link, you can also use the `/transfer/migrate_account` endpoint to migrate previously-verified account and routing numbers to Plaid Items. This endpoint is also required when adding an Item for use with wire transfers; if you intend to create wire transfers on this account, you must provide `wire_routing_number`. Note that Items created in this way are not compatible with endpoints for other products, such as `/accounts/balance/get`, and can only be used with Transfer endpoints.  If you require access to other endpoints, create the Item through Link instead.  Access to `/transfer/migrate_account` is not enabled by default; to obtain access, contact your Plaid account manager or [support](https://dashboard.plaid.com/support).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().migrateAccount(
    TransferMigrateAccountRequest
        .builder()
        .accountNumber("account_number")
        .routingNumber("routing_number")
        .accountType("account_type")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accountNumber:** `String` — The user's account number.
    
</dd>
</dl>

<dl>
<dd>

**routingNumber:** `String` — The user's routing number.
    
</dd>
</dl>

<dl>
<dd>

**wireRoutingNumber:** `Optional<String>` — The user's wire transfer routing number. This is the ABA number; for some institutions, this may differ from the ACH number used in `routing_number`. This field must be set for the created item to be eligible for wire transfers.
    
</dd>
</dl>

<dl>
<dd>

**accountType:** `String` — The type of the bank account (`checking` or `savings`).
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.recoverReturn(request) -> TransferReturnRecoverResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/return/recover` endpoint to notify Plaid that you have recovered some or all of the loss on a returned guaranteed transfer.

Recovery can be reported in full or in parts. Plaid debits your Ledger for at most the guaranteed amount of the original transfer. If a call would bring the total recovered past the guaranteed amount, only the remaining amount will be debited. If earlier calls already add up to the guaranteed amount, the call succeeds without a debit or a `client_return_recovered` event.

This endpoint is available only if joint return recovery is enabled for your client. To enable it, contact your account manager.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().recoverReturn(
    TransferReturnRecoverRequest
        .builder()
        .transferId("transfer_id")
        .amount("amount")
        .idempotencyKey("idempotency_key")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**transferId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**amount:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**idempotencyKey:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## BankTransfer
<details><summary><code>client.bankTransfer.get(request) -> BankTransferGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/bank_transfer/get` fetches information about the bank transfer corresponding to the given `bank_transfer_id`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.bankTransfer().get(
    BankTransferGetRequest
        .builder()
        .bankTransferId("bank_transfer_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**bankTransferId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.bankTransfer.create(request) -> BankTransferCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/bank_transfer/create` endpoint to initiate a new bank transfer.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.bankTransfer().create(
    BankTransferCreateRequest
        .builder()
        .idempotencyKey("idempotency_key")
        .accessToken("access_token")
        .accountId("account_id")
        .type(BankTransferType.DEBIT)
        .network(BankTransferNetwork.ACH)
        .amount("amount")
        .isoCurrencyCode("iso_currency_code")
        .description("description")
        .user(
            BankTransferUser
                .builder()
                .legalName("legal_name")
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**idempotencyKey:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**accountId:** `String` — The Plaid `account_id` for the account that will be debited or credited.
    
</dd>
</dl>

<dl>
<dd>

**type:** `BankTransferType` 
    
</dd>
</dl>

<dl>
<dd>

**network:** `BankTransferNetwork` 
    
</dd>
</dl>

<dl>
<dd>

**amount:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**isoCurrencyCode:** `String` — The currency of the transfer amount - should be set to "USD".
    
</dd>
</dl>

<dl>
<dd>

**description:** `String` — The transfer description. Maximum of 10 characters.
    
</dd>
</dl>

<dl>
<dd>

**achClass:** `Optional<AchClass>` 
    
</dd>
</dl>

<dl>
<dd>

**user:** `BankTransferUser` 
    
</dd>
</dl>

<dl>
<dd>

**customTag:** `Optional<String>` — An arbitrary string provided by the client for storage with the bank transfer. May be up to 100 characters.
    
</dd>
</dl>

<dl>
<dd>

**metadata:** `Optional<Map<String, Optional<String>>>` 
    
</dd>
</dl>

<dl>
<dd>

**originationAccountId:** `Optional<String>` — Plaid's unique identifier for the origination account for this transfer. If you have more than one origination account, this value must be specified. Otherwise, this field should be left blank.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.bankTransfer.list(request) -> SyncPagingIterable&amp;lt;BankTransfer&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/bank_transfer/list` endpoint to see a list of all your bank transfers and their statuses. Results are paginated; use the `count` and `offset` query parameters to retrieve the desired bank transfers.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.bankTransfer().list(
    BankTransferListRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**startDate:** `Optional<OffsetDateTime>` — The start datetime of bank transfers to list. This should be in RFC 3339 format (i.e. `2019-12-06T22:35:49Z`)
    
</dd>
</dl>

<dl>
<dd>

**endDate:** `Optional<OffsetDateTime>` — The end datetime of bank transfers to list. This should be in RFC 3339 format (i.e. `2019-12-06T22:35:49Z`)
    
</dd>
</dl>

<dl>
<dd>

**count:** `Optional<Integer>` — The maximum number of bank transfers to return.
    
</dd>
</dl>

<dl>
<dd>

**offset:** `Optional<Integer>` — The number of bank transfers to skip before returning results.
    
</dd>
</dl>

<dl>
<dd>

**originationAccountId:** `Optional<String>` — Filter bank transfers to only those originated through the specified origination account.
    
</dd>
</dl>

<dl>
<dd>

**direction:** `Optional<BankTransferDirection>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.bankTransfer.cancel(request) -> BankTransferCancelResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/bank_transfer/cancel` endpoint to cancel a bank transfer.  A transfer is eligible for cancelation if the `cancellable` property returned by `/bank_transfer/get` is `true`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.bankTransfer().cancel(
    BankTransferCancelRequest
        .builder()
        .bankTransferId("bank_transfer_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**bankTransferId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.bankTransfer.migrateAccount(request) -> BankTransferMigrateAccountResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

As an alternative to adding Items via Link, you can also use the `/bank_transfer/migrate_account` endpoint to migrate known account and routing numbers to Plaid Items.  Note that Items created in this way are not compatible with endpoints for other products, such as `/accounts/balance/get`, and can only be used with Bank Transfer endpoints.  If you require access to other endpoints, create the Item through Link instead.  Access to `/bank_transfer/migrate_account` is not enabled by default; to obtain access, contact your Plaid account manager.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.bankTransfer().migrateAccount(
    BankTransferMigrateAccountRequest
        .builder()
        .accountNumber("account_number")
        .routingNumber("routing_number")
        .accountType("account_type")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accountNumber:** `String` — The user's account number.
    
</dd>
</dl>

<dl>
<dd>

**routingNumber:** `String` — The user's routing number.
    
</dd>
</dl>

<dl>
<dd>

**wireRoutingNumber:** `Optional<String>` — The user's wire transfer routing number. This is the ABA number; for some institutions, this may differ from the ACH number used in `routing_number`.
    
</dd>
</dl>

<dl>
<dd>

**accountType:** `String` — The type of the bank account (`checking` or `savings`).
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Employers
<details><summary><code>client.employers.search(request) -> EmployersSearchResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/employers/search` allows you the ability to search Plaid's database of known employers, for use with Deposit Switch. You can use this endpoint to look up a user's employer in order to confirm that they are supported. Users with non-supported employers can then be routed out of the Deposit Switch flow.

The data in the employer database is currently limited. As the Deposit Switch and Income products progress through their respective beta periods, more employers are being regularly added. Because the employer database is frequently updated, we recommend that you do not cache or store data from this endpoint for more than a day.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.employers().search(
    EmployersSearchRequest
        .builder()
        .query("query")
        .products(
            Arrays.asList("products")
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**query:** `String` — The employer name to be searched for.
    
</dd>
</dl>

<dl>
<dd>

**products:** `List<String>` — The Plaid products the returned employers should support. Currently, this field must be set to `"deposit_switch"`.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## IncomeVerification
<details><summary><code>client.incomeVerification.create(request) -> IncomeVerificationCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/income/verification/create` begins the income verification process by returning an `income_verification_id`. You can then provide the `income_verification_id` to `/link/token/create` under the `income_verification` parameter in order to create a Link instance that will prompt the user to go through the income verification flow. Plaid will fire an `INCOME` webhook once the user completes the Payroll Income flow, or when the uploaded documents in the Document Income flow have finished processing. 
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.incomeVerification().create(
    IncomeVerificationCreateRequest
        .builder()
        .webhook("webhook")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**webhook:** `String` — The URL endpoint to which Plaid should send webhooks related to the progress of the income verification process.
    
</dd>
</dl>

<dl>
<dd>

**precheckId:** `Optional<String>` — The ID of a precheck created with `/income/verification/precheck`. Will be used to improve conversion of the income verification flow.
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<IncomeVerificationCreateRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.incomeVerification.getPaystubs(request) -> IncomeVerificationPaystubsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/income/verification/paystubs/get` returns the information collected from the paystubs that were used to verify an end user's income. It can be called once the status of the verification has been set to `VERIFICATION_STATUS_PROCESSING_COMPLETE`, as reported by the `INCOME: verification_status` webhook. Attempting to call the endpoint before verification has been completed will result in an error.

This endpoint has been deprecated; new integrations should use `/credit/payroll_income/get` instead.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.incomeVerification().getPaystubs(
    IncomeVerificationPaystubsGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**incomeVerificationId:** `Optional<String>` — The ID of the verification for which to get paystub information.
    
</dd>
</dl>

<dl>
<dd>

**accessToken:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.incomeVerification.downloadDocuments(request) -> InputStream</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/income/verification/documents/download` provides the ability to download the source documents associated with the verification.

If Document Income was used, the documents will be those the user provided in Link. For Payroll Income, the most recent files available for download from the payroll provider will be available from this endpoint.

The response to `/income/verification/documents/download` is a ZIP file in binary data. If a `document_id` is passed, a single document will be contained in this file.
If not, the response will contain all documents associated with the verification.

The `request_id` is returned in the `Plaid-Request-ID` header.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.incomeVerification().downloadDocuments(
    IncomeVerificationDocumentsDownloadRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**incomeVerificationId:** `Optional<String>` — The ID of the verification.
    
</dd>
</dl>

<dl>
<dd>

**accessToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**documentId:** `Optional<String>` — The document ID to download. If passed, a single document will be returned in the resulting zip file, rather than all document
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.incomeVerification.getTaxforms(request) -> IncomeVerificationTaxformsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/income/verification/taxforms/get` returns the information collected from forms that were used to verify an end user''s income. It can be called once the status of the verification has been set to `VERIFICATION_STATUS_PROCESSING_COMPLETE`, as reported by the `INCOME: verification_status` webhook. Attempting to call the endpoint before verification has been completed will result in an error.

This endpoint has been deprecated; new integrations should use `/credit/payroll_income/get` instead.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.incomeVerification().getTaxforms(
    IncomeVerificationTaxformsGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**incomeVerificationId:** `Optional<String>` — The ID of the verification.
    
</dd>
</dl>

<dl>
<dd>

**accessToken:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.incomeVerification.precheck(request) -> IncomeVerificationPrecheckResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/income/verification/precheck` is an optional endpoint that can be called before initializing a Link session for income verification. It evaluates whether a given user is supportable by digital income verification and returns a `precheck_id` that can be provided to `/link/token/create`. If the user is eligible for digital verification, providing the `precheck_id` in this way will generate a Link UI optimized for the end user and their specific employer. If the user cannot be confirmed as eligible, the `precheck_id` can still be provided to `/link/token/create` and the user can still use the income verification flow, but they may be required to manually upload a paystub to verify their income.

While all request fields are optional, providing either `employer` or `transactions_access_tokens` data will increase the chance of receiving a useful result.

This endpoint has been deprecated; new integrations should use `/credit/payroll_income/precheck` instead.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.incomeVerification().precheck(
    IncomeVerificationPrecheckRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**user:** `Optional<IncomeVerificationPrecheckUser>` 
    
</dd>
</dl>

<dl>
<dd>

**employer:** `Optional<IncomeVerificationPrecheckEmployer>` 
    
</dd>
</dl>

<dl>
<dd>

**payrollInstitution:** `Optional<IncomeVerificationPrecheckPayrollInstitution>` 
    
</dd>
</dl>

<dl>
<dd>

**transactionsAccessToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**transactionsAccessTokens:** `Optional<List<String>>` — An array of access tokens corresponding to Items belonging to the user whose eligibility is being checked. Note that if the Items specified here are not already initialized with `transactions`, providing them in this field will cause these Items to be initialized with (and billed for) the Transactions product.
    
</dd>
</dl>

<dl>
<dd>

**usMilitaryInfo:** `Optional<IncomeVerificationPrecheckMilitaryInfo>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## EmploymentVerification
<details><summary><code>client.employmentVerification.get(request) -> EmploymentVerificationGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/employment/verification/get` returns a list of employments through a user payroll that was verified by an end user.

This endpoint has been deprecated; new integrations should use `/credit/employment/get` instead.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.employmentVerification().get(
    EmploymentVerificationGetRequest
        .builder()
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Signal
<details><summary><code>client.signal.evaluate(request) -> SignalEvaluateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use `/signal/evaluate` to evaluate a planned ACH transaction to get a return risk assessment and additional risk signals.

Before using `/signal/evaluate`, you must first [create a ruleset](https://plaid.com/docs/signal/signal-rules/) in the Dashboard under [**Signal->Rules**](https://dashboard.plaid.com/signal/risk-profiles).

`/signal/evaluate` can be used with either Signal Transaction Scores or the Balance product. Which product is used will be determined by the `ruleset_key` that you provide. For more details, see [Signal Rules](https://plaid.com/docs/signal/signal-rules/).

Note: This request may have higher latency when using a Balance-only ruleset. This is because Plaid must communicate directly with the institution to request data. Balance-only rulesets may have latency of up to 30 seconds or more; if you encounter errors, you may find it necessary to adjust your timeout period when making requests.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.signal().evaluate(
    SignalEvaluateRequest
        .builder()
        .accessToken("access_token")
        .accountId("account_id")
        .clientTransactionId("client_transaction_id")
        .amount(1.1)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**accountId:** `String` 

The Plaid `account_id` of the account that is the funding source for the proposed transaction. The `account_id` is returned in the `/accounts/get` endpoint as well as the [`onSuccess`](https://plaid.com/docs/link/ios/#link-ios-onsuccess-linkSuccess-metadata-accounts-id) callback metadata.

This will return an [`INVALID_ACCOUNT_ID`](https://plaid.com/docs/errors/invalid-input/#invalid_account_id) error if the account has been removed at the bank or if the `account_id` is no longer valid.
    
</dd>
</dl>

<dl>
<dd>

**clientTransactionId:** `String` — The unique ID that you would like to use to refer to this evaluation attempt - for example, a payment attempt ID. You will use this later to debug this evaluation, and/or report an ACH return, etc. The max length for this field is 36 characters. The `client_transaction_id` also functions as an idempotency key; calling `/signal/evaluate` with a previously used `client_transaction_id` will return the results of the previous evaluation rather than triggering a fresh evaluation.
    
</dd>
</dl>

<dl>
<dd>

**amount:** `Double` — The transaction amount, in USD (e.g. `102.05`)
    
</dd>
</dl>

<dl>
<dd>

**userPresent:** `Optional<Boolean>` — `true` if the end user is present while initiating the ACH transfer and the endpoint is being called; `false` otherwise (for example, when the ACH transfer is scheduled and the end user is not present, or you call this endpoint after the ACH transfer but before submitting the Nacha file for ACH processing). When using a Balance-only ruleset, this field is ignored. This field is not currently used as part of Signal Transaction Score evaluations, but may be used in the future.
    
</dd>
</dl>

<dl>
<dd>

**clientUserId:** `Optional<String>` — A unique ID that identifies the end user in your system. This ID is used to correlate requests by a user with multiple Items. Personally identifiable information, such as an email address or phone number, should not be used in the `client_user_id`.
    
</dd>
</dl>

<dl>
<dd>

**isRecurring:** `Optional<Boolean>` — Use `true` if the ACH transaction is a part of recurring schedule (for example, a monthly repayment); `false` otherwise. When using a Balance-only ruleset, this field is ignored.
    
</dd>
</dl>

<dl>
<dd>

**defaultPaymentMethod:** `Optional<String>` 

The default ACH payment method to complete the transaction. When using a Balance-only ruleset, this field is ignored.

`SAME_DAY_ACH`: Same Day ACH by Nacha. The debit transaction is processed and settled on the same day.

`STANDARD_ACH`: Standard ACH by Nacha.

`MULTIPLE_PAYMENT_METHODS`: If there is no default debit rail or there are multiple payment methods.

Possible values:  `SAME_DAY_ACH`, `STANDARD_ACH`, `MULTIPLE_PAYMENT_METHODS`
    
</dd>
</dl>

<dl>
<dd>

**user:** `Optional<SignalUser>` 
    
</dd>
</dl>

<dl>
<dd>

**device:** `Optional<SignalDevice>` 
    
</dd>
</dl>

<dl>
<dd>

**riskProfileKey:** `Optional<String>` — Specifying `risk_profile_key` is deprecated. Please provide `ruleset` instead.
    
</dd>
</dl>

<dl>
<dd>

**rulesetKey:** `Optional<String>` — The key of the ruleset to use for evaluating this transaction. You can create a ruleset using the Plaid Dashboard, under [Signal->Rules](https://dashboard.plaid.com/signal/risk-profiles). If not provided, for all new customers as of October 15, 2025, the `default` ruleset will be used. For existing Signal Transaction Scores customers as of October 15, 2025, by default, no ruleset will be used if the `ruleset_key` is not provided. For more information, or to opt out of using rulesets, see [Signal Rules](https://plaid.com/docs/signal/signal-rules/).
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.signal.schedule(request) -> SignalScheduleResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use `/signal/schedule` to schedule a planned ACH transaction.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.signal().schedule(
    SignalScheduleRequest
        .builder()
        .accessToken("access_token")
        .accountId("account_id")
        .clientTransactionId("client_transaction_id")
        .amount(1.1)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**accountId:** `String` 

The Plaid `account_id` of the account that is the funding source for the proposed transaction. The `account_id` is returned in the `/accounts/get` endpoint as well as the [`onSuccess`](https://plaid.com/docs/link/ios/#link-ios-onsuccess-linkSuccess-metadata-accounts-id) callback metadata.

This will return an [`INVALID_ACCOUNT_ID`](https://plaid.com/docs/errors/invalid-input/#invalid_account_id) error if the account has been removed at the bank or if the `account_id` is no longer valid.
    
</dd>
</dl>

<dl>
<dd>

**clientTransactionId:** `String` — The unique ID that you would like to use to refer to this transaction. For your convenience mapping your internal data, you could use your internal ID/identifier for this transaction. The max length for this field is 36 characters.
    
</dd>
</dl>

<dl>
<dd>

**amount:** `Double` — The transaction amount, in USD (e.g. `102.05`)
    
</dd>
</dl>

<dl>
<dd>

**defaultPaymentMethod:** `Optional<SignalScheduleDefaultPaymentMethod>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.signal.reportDecision(request) -> SignalDecisionReportResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

After you call `/signal/evaluate`, Plaid will normally infer the outcome from your Signal Rules. However, if you are not using Signal Rules, if the Signal Rules outcome was `REVIEW`, or if you take a different action than the one determined by the Signal Rules, you will need to call `/signal/decision/report`. This helps improve Signal Transaction Score accuracy for your account and is necessary for proper functioning of the rule performance and rule tuning capabilities in the Dashboard. If your effective decision changes after calling `/signal/decision/report` (for example, you indicated that you accepted a transaction, but later on, your payment processor rejected it, so it was never initiated), call `/signal/decision/report` again for the transaction to correct Plaid's records.

If you are using Plaid Transfer as your payment processor, you also do not need to call `/signal/decision/report`, as Plaid can infer outcomes from your Transfer activity.

If using a Balance-only ruleset, this endpoint will not impact scores (Balance does not use scores), but is necessary to view accurate transaction outcomes and tune rule logic in the Dashboard.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.signal().reportDecision(
    SignalDecisionReportRequest
        .builder()
        .clientTransactionId("client_transaction_id")
        .initiated(true)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**clientTransactionId:** `String` — Must be the same as the `client_transaction_id` supplied when calling `/signal/evaluate`
    
</dd>
</dl>

<dl>
<dd>

**initiated:** `Boolean` 

`true` if the ACH transaction was initiated, `false` otherwise.

This field must be returned as a boolean. If formatted incorrectly, this will result in an [`INVALID_FIELD`](https://plaid.com/docs/errors/invalid-request/#invalid_field) error.
    
</dd>
</dl>

<dl>
<dd>

**daysFundsOnHold:** `Optional<Integer>` 

The actual number of days (hold time) since the ACH debit transaction that you wait before making funds available to your customers. The holding time could affect the ACH return rate.

For example, use 0 if you make funds available to your customers instantly or the same day following the debit transaction, or 1 if you make funds available the next day following the debit initialization.
    
</dd>
</dl>

<dl>
<dd>

**decisionOutcome:** `Optional<SignalDecisionOutcome>` 
    
</dd>
</dl>

<dl>
<dd>

**paymentMethod:** `Optional<SignalPaymentMethod>` 
    
</dd>
</dl>

<dl>
<dd>

**amountInstantlyAvailable:** `Optional<Double>` — The amount (in USD) made available to your customers instantly following the debit transaction. It could be a partial amount of the requested transaction (example: 102.05).
    
</dd>
</dl>

<dl>
<dd>

**submittedAt:** `Optional<OffsetDateTime>` — The date the ACH debit was submitted to the bank for processing (in ISO 8601 format: `YYYY-MM-DDTHH:mm:ssZ`). This field should correspond to the attempt initiated after the `/signal/schedule` call.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.signal.reportReturn(request) -> SignalReturnReportResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Call the `/signal/return/report` endpoint to report a returned transaction that was previously sent to the `/signal/evaluate` endpoint. Your feedback will be used by the model to incorporate the latest risk trends into your scores and tune rule logic. If using a Balance-only ruleset, this endpoint will not impact scores (as Balance does not use scores), but is necessary to view accurate transaction outcomes and tune rule logic in the Dashboard.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.signal().reportReturn(
    SignalReturnReportRequest
        .builder()
        .clientTransactionId("client_transaction_id")
        .returnCode("return_code")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**clientTransactionId:** `String` — Must be the same as the `client_transaction_id` supplied when calling `/signal/evaluate`.
    
</dd>
</dl>

<dl>
<dd>

**returnCode:** `String` 

Must be a valid ACH return code (e.g. "R01")

If formatted incorrectly, this will result in an [`INVALID_FIELD`](https://plaid.com/docs/errors/invalid-request/#invalid_field) error.
    
</dd>
</dl>

<dl>
<dd>

**returnedAt:** `Optional<OffsetDateTime>` — Date and time when you receive the returns from your payment processors, in ISO 8601 format (`YYYY-MM-DDTHH:mm:ssZ`).
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.signal.prepare(request) -> SignalPrepareResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

When an Item is not initialized with `signal`, call `/signal/prepare` to opt-in that Item to the data collection process used to develop a Signal Transaction Score. This should be done on Items where `signal` was added in the `additional_consented_products` array but not in the `products`, `optional_products`, or `required_if_supported_products` array. If `/signal/prepare` is skipped on an Item that is not initialized with `signal`, the initial call to `/signal/evaluate` on that Item will be less accurate, because Plaid will have access to less data for computing the Signal Transaction Score.

If your integration is purely Balance-only, this endpoint will have no effect, as Balance-only rulesets do not calculate a Signal Transaction Score.

If run on an Item that is already initialized with `signal`, this endpoint will return a 200 response and will not modify the Item.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.signal().prepare(
    SignalPrepareRequest
        .builder()
        .accessToken("access_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Wallet
<details><summary><code>client.wallet.create(request) -> WalletCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Create an e-wallet. The response is the newly created e-wallet object.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.wallet().create(
    WalletCreateRequest
        .builder()
        .isoCurrencyCode(WalletIsoCurrencyCode.GBP)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**isoCurrencyCode:** `WalletIsoCurrencyCode` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.wallet.get(request) -> WalletGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Fetch an e-wallet. The response includes the current balance.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.wallet().get(
    WalletGetRequest
        .builder()
        .walletId("wallet_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**walletId:** `String` — The ID of the e-wallet
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.wallet.list(request) -> SyncPagingIterable&amp;lt;Wallet&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

This endpoint lists all e-wallets in descending order of creation.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.wallet().list(
    WalletListRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**isoCurrencyCode:** `Optional<WalletIsoCurrencyCode>` 
    
</dd>
</dl>

<dl>
<dd>

**cursor:** `Optional<String>` — A base64 value representing the latest e-wallet that has already been requested. Set this to `next_cursor` received from the previous `/wallet/list` request. If provided, the response will only contain e-wallets created before that e-wallet. If omitted, the response will contain e-wallets starting from the most recent, and in descending order.
    
</dd>
</dl>

<dl>
<dd>

**count:** `Optional<Integer>` — The number of e-wallets to fetch
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.wallet.executeTransaction(request) -> WalletTransactionExecuteResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Execute a transaction using the specified e-wallet.
Specify the e-wallet to debit from, the counterparty to credit to, the idempotency key to prevent duplicate transactions, the amount and reference for the transaction.
Transactions will settle in seconds to several days, depending on the underlying payment rail.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.wallet().executeTransaction(
    WalletTransactionExecuteRequest
        .builder()
        .idempotencyKey("idempotency_key")
        .walletId("wallet_id")
        .counterparty(
            WalletTransactionCounterparty
                .builder()
                .name("name")
                .numbers(
                    WalletTransactionCounterpartyNumbers
                        .builder()
                        .build()
                )
                .build()
        )
        .amount(
            WalletTransactionAmount
                .builder()
                .isoCurrencyCode(WalletIsoCurrencyCode.GBP)
                .value(1.1)
                .build()
        )
        .reference("reference")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**idempotencyKey:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**walletId:** `String` — The ID of the e-wallet to debit from
    
</dd>
</dl>

<dl>
<dd>

**counterparty:** `WalletTransactionCounterparty` 
    
</dd>
</dl>

<dl>
<dd>

**amount:** `WalletTransactionAmount` 
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` — The `user_id` of the end user the transaction is for, as returned by [`/user/create`](https://plaid.com/docs/api/users/#usercreate). The user must have a `name` and either an email address or a phone number. Required for new integrations.
    
</dd>
</dl>

<dl>
<dd>

**reference:** `String` 

A reference for the transaction. This must be a string of 6 to 18 characters containing only letters, numbers, and spaces. The characters must not all be the same.
Ensure that the `reference` field is unique for each transaction.
    
</dd>
</dl>

<dl>
<dd>

**originatingFundSource:** `Optional<OriginatingFundSource>` 
    
</dd>
</dl>

<dl>
<dd>

**payeeVerificationId:** `Optional<String>` — The ID of a payee verification from `/wallet/payee/verification/create`. The payout uses that check's result and does not run another check. Plaid rejects the request if the check is for a different wallet or a different payee account, or if the check's status is `ERROR`.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.wallet.getTransaction(request) -> WalletTransactionGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Fetch a specific e-wallet transaction
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.wallet().getTransaction(
    WalletTransactionGetRequest
        .builder()
        .transactionId("transaction_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**transactionId:** `String` — The ID of the transaction to fetch
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.wallet.listTransactions(request) -> SyncPagingIterable&amp;lt;WalletTransaction&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

This endpoint lists the latest transactions of the specified e-wallet. Transactions are returned in descending order by the `created_at` time.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.wallet().listTransactions(
    WalletTransactionListRequest
        .builder()
        .walletId("wallet_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**walletId:** `String` — The ID of the e-wallet to fetch transactions from
    
</dd>
</dl>

<dl>
<dd>

**cursor:** `Optional<String>` — A value representing the latest transaction to be included in the response. Set this from `next_cursor` received in the previous `/wallet/transaction/list` request. If provided, the response will only contain that transaction and transactions created before it. If omitted, the response will contain transactions starting from the most recent, and in descending order by the `created_at` time.
    
</dd>
</dl>

<dl>
<dd>

**count:** `Optional<Integer>` — The number of transactions to fetch
    
</dd>
</dl>

<dl>
<dd>

**options:** `Optional<WalletTransactionListRequestOptions>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.wallet.createPayeeVerification(request) -> WalletPayeeVerificationCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Check whether the name you have for a payee matches the account holder name at the payee's bank, before you send a payout. Provide the payee's name and either UK account details (account number and sort code) or an IBAN. Plaid runs the check that applies to the account: Confirmation of Payee for UK accounts and Verification of Payee for IBANs.

The check does not create a payout or move any funds. To use the result for a later payout, pass the returned `payee_verification_id` to `/wallet/transaction/execute`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.wallet().createPayeeVerification(
    WalletPayeeVerificationCreateRequest
        .builder()
        .idempotencyKey("idempotency_key")
        .walletId("wallet_id")
        .counterparty(
            WalletPayeeVerificationCreateCounterparty
                .builder()
                .name("name")
                .numbers(
                    WalletTransactionCounterpartyNumbers
                        .builder()
                        .build()
                )
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**idempotencyKey:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**walletId:** `String` — The ID of the e-wallet the payout would be sent from
    
</dd>
</dl>

<dl>
<dd>

**counterparty:** `WalletPayeeVerificationCreateCounterparty` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.wallet.getPayeeVerification(request) -> WalletPayeeVerificationGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Fetch a payee verification that was created with `/wallet/payee/verification/create`. This returns the stored check and does not run a new one.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.wallet().getPayeeVerification(
    WalletPayeeVerificationGetRequest
        .builder()
        .payeeVerificationId("payee_verification_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**payeeVerificationId:** `String` — The ID of the payee verification, as returned by `/wallet/payee/verification/create`
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## EwaReport
<details><summary><code>client.ewaReport.get(request) -> BetaEwaReportV1GetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/beta/ewa_report/v1/get` endpoint provides an Earned Wage Access (EWA) score that quantifies the delinquency risk associated with a given item. The score is derived from a combination of cashflow patterns and network-based behavioral features.

The response returns a list of EWA scores, where each score corresponds to a potential advance amount range. These scores estimate the likelihood of repayment for advances within that range.

Score range: 1-99

Interpretation: Higher scores indicate a greater likelihood of repayment.

This endpoint enables clients to assess repayment risk and make data-driven decisions when determining eligibility or limits for earned wage advances.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.ewaReport().get(
    BetaEwaReportV1GetRequest
        .builder()
        .accessToken("access-sandbox-71e02f71-0960-4a27-abd2-5631e04f2175")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## CashAdvance
<details><summary><code>client.cashAdvance.getIncomeInsights(request) -> BetaCashAdvanceIncomeInsightsV1GetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/beta/cash_advance/income_insights/v1/get` endpoint returns a user's top income streams across the user's 10 most recently added active Items, ranked by historical net monthly income and capped at three, along with the next payment date and amount of the highest-ranked stream. Only income streams in USD are included.

Only USD income streams are returned. If some, but not all, of the user's Items could not be evaluated, the response is based on the remaining Items.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.cashAdvance().getIncomeInsights(
    BetaCashAdvanceIncomeInsightsV1GetRequest
        .builder()
        .userId("usr_9nSp2KuZ2x4JDw")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Issues
<details><summary><code>client.issues.getV1(request) -> BetaIssuesV1GetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Retrieve the latest public details for a specific institution issue.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.issues().getV1(
    BetaIssuesV1GetRequest
        .builder()
        .issueId("issue_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**issueId:** `String` — The KI-prefixed identifier of the known issue to retrieve.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.issues.listV1(request) -> BetaIssuesV1ListResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Retrieve high-severity issues for an institution.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.issues().listV1(
    BetaIssuesV1ListRequest
        .builder()
        .institutionId("institution_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**institutionId:** `String` — The identifier of the institution whose issues should be returned.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.issues.getIncidentsV1(request) -> BetaIncidentsV1GetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Retrieve a customer-visible institution incident by its public identifier. Returns `INVALID_REQUEST` with error code `NOT_FOUND` if the incident does not exist or is not customer-visible.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.issues().getIncidentsV1(
    BetaIncidentsV1GetRequest
        .builder()
        .incidentId("incident_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**incidentId:** `String` — The stable public identifier of the incident to retrieve.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.issues.matchV1(request) -> BetaIssuesV1MatchResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Match a Plaid identifier to institution issues, incidents, announcements, and planned maintenance that affect it.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.issues().matchV1(
    BetaIssuesV1MatchRequest
        .builder()
        .identifierType(BetaIssuesV1MatchIdentifierType.ITEM_ID)
        .identifier("identifier")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**identifierType:** `BetaIssuesV1MatchIdentifierType` 
    
</dd>
</dl>

<dl>
<dd>

**identifier:** `String` — The Item, request, Link session, or Account identifier to match.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.issues.subscribeV1(request) -> BetaIssuesV1SubscribeResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Subscribe a webhook URL to resolution notifications for an institution issue. A client has a single subscription per issue, so subscribing again for the same issue overwrites the previously registered webhook URL.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.issues().subscribeV1(
    BetaIssuesV1SubscribeRequest
        .builder()
        .issueId("issue_id")
        .webhook("webhook")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**issueId:** `String` — The KI-prefixed identifier of the known issue to subscribe to. Subscriptions to incidents are not currently supported.
    
</dd>
</dl>

<dl>
<dd>

**webhook:** `String` — The URL that will receive issue resolution webhooks.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.issues.unsubscribeV1(request) -> BetaIssuesV1UnsubscribeResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Remove the client's subscription to resolution notifications for an institution issue. This removes the client's single subscription for that issue, identified by the issue alone.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.issues().unsubscribeV1(
    BetaIssuesV1UnsubscribeRequest
        .builder()
        .issueId("issue_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**issueId:** `String` — The customer-visible KI-prefixed identifier of the known issue to unsubscribe from. Subscriptions to incidents are not currently supported.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.issues.search(request) -> IssuesSearchResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Search for an issue associated with one of the following identifiers:  `item_id`, `link_session_id` or Link session `request_id`. This endpoint returns a list containing at most one issue. If no issues are associated with the provided identifier, `issues` is omitted. At least one of the identifiers must be provided to perform the search.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.issues().search(
    IssuesSearchRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**itemId:** `Optional<String>` — A unique identifier for the Plaid Item.
    
</dd>
</dl>

<dl>
<dd>

**linkSessionId:** `Optional<String>` — A unique identifier for the Link session.
    
</dd>
</dl>

<dl>
<dd>

**linkSessionRequestId:** `Optional<String>` — The `request_id` for the Link session that might have had an institution connection issue.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.issues.get(request) -> IssuesGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Retrieve detailed information about a specific `Issue`. This endpoint returns a single `Issue` object.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.issues().get(
    IssuesGetRequest
        .builder()
        .issueId("issue_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**issueId:** `String` — The unique identifier of the issue to retrieve.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.issues.subscribe(request) -> IssuesSubscribeResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Allows a user to subscribe to updates on a specific `Issue` using a POST method. Subscribers will receive webhook notifications when the issue status changes, particularly when resolved.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.issues().subscribe(
    IssuesSubscribeRequest
        .builder()
        .issueId("issue_id")
        .webhook("webhook")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**issueId:** `String` — The unique identifier of the issue to subscribe to.
    
</dd>
</dl>

<dl>
<dd>

**webhook:** `String` — The webhook URL where notifications should be sent when the issue status changes.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## PaymentProfile
<details><summary><code>client.paymentProfile.create(request) -> PaymentProfileCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use `/payment_profile/create` endpoint to create a new payment profile.
To initiate the account linking experience, call `/link/token/create` and provide the `payment_profile_token` in the `transfer.payment_profile_token` field.
You can then use the `payment_profile_token` when creating transfers using `/transfer/authorization/create` and `/transfer/create`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.paymentProfile().create(
    PaymentProfileCreateRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.paymentProfile.get(request) -> PaymentProfileGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use `/payment_profile/get` endpoint to get the status of a given Payment Profile.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.paymentProfile().get(
    PaymentProfileGetRequest
        .builder()
        .paymentProfileToken("payment_profile_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**paymentProfileToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.paymentProfile.remove(request) -> PaymentProfileRemoveResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/payment_profile/remove` endpoint to remove a given Payment Profile. Once it's removed, it can no longer be used to create transfers.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.paymentProfile().remove(
    PaymentProfileRemoveRequest
        .builder()
        .paymentProfileToken("payment_profile_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**paymentProfileToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Partner
<details><summary><code>client.partner.createCustomer(request) -> PartnerCustomerCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/partner/customer/create` endpoint is used by reseller partners to create end customers. To create end customers, it should be called in the Production environment only, even when creating Sandbox API keys. If called in the Sandbox environment, it will return a sample response, but no customer will be created and the API keys will not be valid.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.partner().createCustomer(
    PartnerCustomerCreateRequest
        .builder()
        .companyName("Plaid")
        .isDiligenceAttested(true)
        .legalEntityName("Plaid")
        .website("plaid.com")
        .applicationName("Plaid")
        .address(
            PartnerEndCustomerAddress
                .builder()
                .city("New York")
                .street("123 Main St")
                .region("NY")
                .postalCode("12345")
                .countryCode("US")
                .build()
        )
        .isBankAddendumCompleted(true)
        .products(
            Optional.of(
                Arrays.asList(Products.AUTH, Products.IDENTITY)
            )
        )
        .createLinkCustomization(true)
        .technicalContact(
            PartnerEndCustomerTechnicalContact
                .builder()
                .givenName("Alice")
                .familyName("Smith")
                .email("alice.smith@example.com")
                .build()
        )
        .billingContact(
            PartnerEndCustomerBillingContact
                .builder()
                .givenName("Bob")
                .familyName("Jones")
                .email("bob.jones@example.com")
                .build()
        )
        .customerSupportInfo(
            PartnerEndCustomerCustomerSupportInfo
                .builder()
                .email("support@example.com")
                .phoneNumber("1234567890")
                .contactUrl("example.com/contact")
                .linkUpdateUrl("example.com/update")
                .build()
        )
        .redirectUris(
            Optional.of(
                Arrays.asList("http://localhost/oauth.html", "https://www.example.com/oauth.html")
            )
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**companyName:** `String` — The company name of the end customer being created. This will be used to display the end customer in the Plaid Dashboard. It will not be shown to end users.
    
</dd>
</dl>

<dl>
<dd>

**isDiligenceAttested:** `Boolean` — Must be `true`. Confirms that the partner has completed diligence on the end customer to be created.
    
</dd>
</dl>

<dl>
<dd>

**products:** `Optional<List<Products>>` — The products to be enabled for the end customer. If empty or `null`, defaults to the products enabled for the reseller in the end customer's country, excluding Transfer.
    
</dd>
</dl>

<dl>
<dd>

**createLinkCustomization:** `Optional<Boolean>` 

If `true`, the end customer's default Link customization will be set to match the partner's. You can always change the end customer's Link customization in the Plaid Dashboard. See the [Link Customization docs](https://plaid.com/docs/link/customization/) for more information. If you require the ability to programmatically create end customers using multiple different Link customization profiles, contact your Plaid account manager for assistance.

Important: Data Transparency Messaging (DTM) use cases will not be copied to the end customer's Link customization unless the **Publish changes** button is clicked after the use cases are applied. Link will not work in Production unless the end customer's DTM use cases are configured. For more details, see [Data Transparency Messaging](https://plaid.com/docs/link/data-transparency-messaging-migration-guide/).
    
</dd>
</dl>

<dl>
<dd>

**logo:** `Optional<String>` — Base64-encoded representation of the end customer's logo. Must be a PNG of size 1024x1024 under 4MB. The logo will be shared with financial institutions and shown to the end user during Link flows. A logo is required if `create_link_customization` is `true`. If `create_link_customization` is `false` and the logo is omitted, the partner's logo will be used if one exists, otherwise a stock logo will be used.
    
</dd>
</dl>

<dl>
<dd>

**legalEntityName:** `String` — The end customer's legal name. This will be shared with financial institutions as part of the OAuth registration process. It will not be shown to end users.
    
</dd>
</dl>

<dl>
<dd>

**website:** `String` — The end customer's website.
    
</dd>
</dl>

<dl>
<dd>

**applicationName:** `String` — The name of the end customer's application. This will be shown to end users when they go through the Plaid Link flow. The application name must be unique and cannot match the name of another application already registered with Plaid.
    
</dd>
</dl>

<dl>
<dd>

**technicalContact:** `Optional<PartnerEndCustomerTechnicalContact>` 
    
</dd>
</dl>

<dl>
<dd>

**billingContact:** `Optional<PartnerEndCustomerBillingContact>` 
    
</dd>
</dl>

<dl>
<dd>

**customerSupportInfo:** `Optional<PartnerEndCustomerCustomerSupportInfo>` 
    
</dd>
</dl>

<dl>
<dd>

**address:** `PartnerEndCustomerAddress` 
    
</dd>
</dl>

<dl>
<dd>

**isBankAddendumCompleted:** `Boolean` — Must be `true`. Confirms that the partner has forwarded the Plaid bank addendum to the end customer.
    
</dd>
</dl>

<dl>
<dd>

**assetsUnderManagement:** `Optional<PartnerEndCustomerAssetsUnderManagement>` 
    
</dd>
</dl>

<dl>
<dd>

**redirectUris:** `Optional<List<String>>` — A list of URIs indicating the destination(s) where a user can be forwarded after completing the Link flow; used to support OAuth authentication flows when launching Link in the browser or another app. URIs should not contain any query parameters. When used in Production, URIs must use https. To modify redirect URIs for an end customer after creating them, go to the end customer's [API page](https://dashboard.plaid.com/team/api) in the Dashboard.
    
</dd>
</dl>

<dl>
<dd>

**registrationNumber:** `Optional<String>` — The unique identifier assigned to a financial institution by regulatory authorities, if applicable. For banks, this is the FDIC Certificate Number. For credit unions, this is the Credit Union Charter Number.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.partner.getCustomer(request) -> PartnerCustomerGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/partner/customer/get` endpoint is used by reseller partners to retrieve data about a single end customer.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.partner().getCustomer(
    PartnerCustomerGetRequest
        .builder()
        .endCustomerClientId("7f57eb3d2a9j6480121fx361")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**endCustomerClientId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.partner.enableCustomer(request) -> PartnerCustomerEnableResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/partner/customer/enable` endpoint is used by reseller partners to enable an end customer in the full Production environment.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.partner().enableCustomer(
    PartnerCustomerEnableRequest
        .builder()
        .endCustomerClientId("7f57eb3d2a9j6480121fx361")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**endCustomerClientId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.partner.removeCustomer(request) -> PartnerCustomerRemoveResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/partner/customer/remove` endpoint is used by reseller partners to remove an end customer. Removing an end customer will remove it from view in the Plaid Dashboard and deactivate its API keys. This endpoint can only be used to remove an end customer that has not yet been enabled in full Production.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.partner().removeCustomer(
    PartnerCustomerRemoveRequest
        .builder()
        .endCustomerClientId("7f57eb3d2a9j6480121fx361")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**endCustomerClientId:** `String` — The `client_id` of the end customer to be removed.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.partner.getCustomerOauthInstitutions(request) -> PartnerCustomerOAuthInstitutionsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/partner/customer/oauth_institutions/get` endpoint is used by reseller partners to retrieve OAuth-institution registration information about a single end customer. To learn how to set up a webhook to listen to status update events, visit the [reseller documentation](https://plaid.com/docs/account/resellers/#enabling-end-customers).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.partner().getCustomerOauthInstitutions(
    PartnerCustomerOAuthInstitutionsGetRequest
        .builder()
        .endCustomerClientId("7f57eb3d2a9j6480121fx361")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**endCustomerClientId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.partner.createCustomerV1(request) -> BetaPartnerCustomerV1CreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/beta/partner/customer/v1/create` endpoint creates a new end customer record. You can provide as much information as you have available. If any required information is missing for the products you intend to use, it will be listed in the `requirements_due` field of the response.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.partner().createCustomerV1(
    BetaPartnerCustomerV1CreateRequest
        .builder()
        .companyName("Plaid")
        .website("plaid.com")
        .applicationName("Plaid")
        .customerSupportInfo(
            PartnerEndCustomerCustomerSupportInfo
                .builder()
                .email("support@example.com")
                .phoneNumber("1234567890")
                .contactUrl("example.com/contact")
                .linkUpdateUrl("example.com/update")
                .build()
        )
        .address(
            PartnerEndCustomerAddress
                .builder()
                .city("New York")
                .street("123 Main St")
                .region("NY")
                .postalCode("12345")
                .countryCode("US")
                .build()
        )
        .products(
            Optional.of(
                Arrays.asList(Products.AUTH, Products.IDENTITY)
            )
        )
        .createLinkCustomization(true)
        .legalEntityName("Plaid")
        .technicalContact(
            PartnerEndCustomerTechnicalContact
                .builder()
                .givenName("Alice")
                .familyName("Smith")
                .email("alice.smith@example.com")
                .build()
        )
        .billingContact(
            PartnerEndCustomerBillingContact
                .builder()
                .givenName("Bob")
                .familyName("Jones")
                .email("bob.jones@example.com")
                .build()
        )
        .redirectUris(
            Optional.of(
                Arrays.asList("http://localhost/oauth.html", "https://www.example.com/oauth.html")
            )
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**companyName:** `String` — The company name of the end customer being created. This will be used to display the end customer in the Plaid Dashboard. It will not be shown to end users.
    
</dd>
</dl>

<dl>
<dd>

**isDiligenceAttested:** `Optional<Boolean>` — Denotes whether or not the partner has completed attestation of diligence for the end customer to be created.
    
</dd>
</dl>

<dl>
<dd>

**products:** `Optional<List<Products>>` — The products to be enabled for the end customer. If empty or `null`, this field will default to the products enabled for the reseller at the time this endpoint is called.
    
</dd>
</dl>

<dl>
<dd>

**createLinkCustomization:** `Optional<Boolean>` 

If `true`, the end customer's default Link customization will be set to match the partner's. You can always change the end customer's Link customization in the Plaid Dashboard. See the [Link Customization docs](https://plaid.com/docs/link/customization/) for more information. If you require the ability to programmatically create end customers using multiple different Link customization profiles, contact your Plaid account manager for assistance.

Important: Data Transparency Messaging (DTM) use cases will not be copied to the end customer's Link customization unless the **Publish changes** button is clicked after the use cases are applied. Link will not work in Production unless the end customer's DTM use cases are configured. For more details, see [Data Transparency Messaging](https://plaid.com/docs/link/data-transparency-messaging-migration-guide/).
    
</dd>
</dl>

<dl>
<dd>

**logo:** `Optional<String>` — Base64-encoded representation of the end customer's logo. Must be a PNG of size 1024x1024 under 4MB. The logo will be shared with financial institutions and shown to the end user during Link flows. A logo is required if `create_link_customization` is `true`. If `create_link_customization` is `false` and the logo is omitted, the partner's logo will be used if one exists, otherwise a stock logo will be used.
    
</dd>
</dl>

<dl>
<dd>

**legalEntityName:** `Optional<String>` — The end customer's legal name. This will be shared with financial institutions as part of the OAuth registration process. It will not be shown to end users.
    
</dd>
</dl>

<dl>
<dd>

**website:** `String` — The end customer's website.
    
</dd>
</dl>

<dl>
<dd>

**applicationName:** `String` — The name of the end customer's application. This will be shown to end users when they go through the Plaid Link flow. The application name must be unique and cannot match the name of another application already registered with Plaid.
    
</dd>
</dl>

<dl>
<dd>

**technicalContact:** `Optional<PartnerEndCustomerTechnicalContact>` 
    
</dd>
</dl>

<dl>
<dd>

**billingContact:** `Optional<PartnerEndCustomerBillingContact>` 
    
</dd>
</dl>

<dl>
<dd>

**customerSupportInfo:** `PartnerEndCustomerCustomerSupportInfo` 
    
</dd>
</dl>

<dl>
<dd>

**address:** `PartnerEndCustomerAddress` 
    
</dd>
</dl>

<dl>
<dd>

**redirectUris:** `Optional<List<String>>` — A list of URIs indicating the destination(s) where a user can be forwarded after completing the Link flow; used to support OAuth authentication flows when launching Link in the browser or another app. URIs should not contain any query parameters. When used in Production, URIs must use https. To modify redirect URIs for an end customer after creating them, go to the end customer's [API page](https://dashboard.plaid.com/team/api) in the Dashboard.
    
</dd>
</dl>

<dl>
<dd>

**bankAddendumAcceptance:** `Optional<PartnerEndCustomerBankAddendumAcceptance>` 
    
</dd>
</dl>

<dl>
<dd>

**questionnaires:** `Optional<PartnerEndCustomerQuestionnaires>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.partner.getCustomerV1(request) -> BetaPartnerCustomerV1GetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/beta/partner/customer/v1/get` endpoint is used by reseller partners to retrieve data about a single end customer.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.partner().getCustomerV1(
    BetaPartnerCustomerV1GetRequest
        .builder()
        .endCustomerClientId("634758733ebb4f00134b85ea")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**endCustomerClientId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.partner.updateCustomerV1(request) -> BetaPartnerCustomerV1UpdateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/beta/partner/customer/v1/update` endpoint updates an existing end customer record.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.partner().updateCustomerV1(
    BetaPartnerCustomerV1UpdateRequest
        .builder()
        .endCustomerClientId("634758733ebb4f00134b85ea")
        .bankAddendumAcceptance(
            PartnerEndCustomerBankAddendumAcceptance
                .builder()
                .customerAccepted(true)
                .customerIpAddress("127.0.0.1")
                .customerAgreementTimestamp(OffsetDateTime.parse("2025-01-01T01:00:00Z"))
                .build()
        )
        .questionnaires(
            PartnerEndCustomerQuestionnaires
                .builder()
                .cra(
                    PartnerEndCustomerCraQuestionnaire
                        .builder()
                        .purposes(
                            PartnerEndCustomerCraPurposes
                                .builder()
                                .writtenInstruction(
                                    PartnerEndCustomerCraUseCases
                                        .builder()
                                        .useCases(
                                            Optional.of(
                                                Arrays.asList(PartnerEndCustomerCraUseCase.CREDIT_UNDERWRITING, PartnerEndCustomerCraUseCase.TENANT_SCREENING)
                                            )
                                        )
                                        .build()
                                )
                                .build()
                        )
                        .isThirdPartyInvolved(true)
                        .isTechnicalServiceProviderInvolved(true)
                        .build()
                )
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**endCustomerClientId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**legalEntityName:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**redirectUris:** `Optional<List<String>>` 
    
</dd>
</dl>

<dl>
<dd>

**bankAddendumAcceptance:** `Optional<PartnerEndCustomerBankAddendumAcceptance>` 
    
</dd>
</dl>

<dl>
<dd>

**questionnaires:** `Optional<PartnerEndCustomerQuestionnaires>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.partner.enableCustomerV1(request) -> BetaPartnerCustomerV1EnableResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/beta/partner/customer/v1/enable` endpoint is used by reseller partners to enable an end customer in the full Production environment.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.partner().enableCustomerV1(
    BetaPartnerCustomerV1EnableRequest
        .builder()
        .endCustomerClientId("634758733ebb4f00134b85ea")
        .products(
            Optional.of(
                Arrays.asList(Products.AUTH)
            )
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**endCustomerClientId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**products:** `Optional<List<Products>>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Fdx
<details><summary><code>client.fdx.notifications(request)</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

A generic webhook receiver endpoint for FDX Event Notifications
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.fdx().notifications(
    FdxNotification
        .builder()
        .notificationId("notificationId")
        .type(FdxNotificationType.ACCOUNT_TAKEOVER)
        .sentOn(OffsetDateTime.parse("2021-07-15T14:46:41Z"))
        .category(FdxNotificationCategory.SECURITY)
        .notificationPayload(
            FdxNotificationPayload
                .builder()
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**notificationId:** `String` — Id of notification
    
</dd>
</dl>

<dl>
<dd>

**type:** `FdxNotificationType` 
    
</dd>
</dl>

<dl>
<dd>

**subtype:** `Optional<String>` — An optional initiator-defined event subtype code or description if the event type needs to be further categorized or described.
    
</dd>
</dl>

<dl>
<dd>

**sentOn:** `OffsetDateTime` 
    
</dd>
</dl>

<dl>
<dd>

**category:** `FdxNotificationCategory` 
    
</dd>
</dl>

<dl>
<dd>

**severity:** `Optional<FdxNotificationSeverity>` 
    
</dd>
</dl>

<dl>
<dd>

**priority:** `Optional<FdxNotificationPriority>` 
    
</dd>
</dl>

<dl>
<dd>

**publisher:** `Optional<FdxParty>` 
    
</dd>
</dl>

<dl>
<dd>

**subscriber:** `Optional<FdxParty>` 
    
</dd>
</dl>

<dl>
<dd>

**notificationPayload:** `FdxNotificationPayload` 
    
</dd>
</dl>

<dl>
<dd>

**url:** `Optional<FdxHateoasLink>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.fdx.getRecipients() -> GetRecipientsResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Returns metadata for every recipient (application) your customers have connected to via Plaid's App Directory.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.fdx().getRecipients();
```
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.fdx.getConsents() -> GetConsentsResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Returns zero or more consent grants associated with the given data provider customer, optionally filtered by status.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.fdx().getConsents(
    GetConsentsFdxRequest
        .builder()
        .customerId("customerId")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**customerId:** `String` — Data provider customer identifier whose consent grants to return.
    
</dd>
</dl>

<dl>
<dd>

**status:** `Optional<FdxConsentGrantStatus>` — Optional filter restricting results to a single consent grant status. One of `ACTIVE`, `REVOKED`, `EXPIRED`.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.fdx.getConsentRevocation(consentId) -> FdxConsentRevocations</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Returns the revocation history of a consent grant.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.fdx().getConsentRevocation(
    GetConsentRevocationFdxRequest
        .builder()
        .consentId("consentId")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**consentId:** `String` — Unique identifier of the consent grant.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.fdx.revokeConsent(consentId, request)</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Revokes a consent grant, ending the data recipient's ongoing access to the customer's data.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.fdx().revokeConsent(
    FdxConsentRevocation
        .builder()
        .consentId("consentId")
        .initiator(FdxPartyType.DATA_ACCESS_PLATFORM)
        .reason(FdxUpdateReason.BUSINESS_RULE)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**consentId:** `String` — Unique identifier of the consent grant.
    
</dd>
</dl>

<dl>
<dd>

**initiator:** `FdxPartyType` 
    
</dd>
</dl>

<dl>
<dd>

**reason:** `FdxUpdateReason` 
    
</dd>
</dl>

<dl>
<dd>

**otherReason:** `Optional<String>` — Additional information or description of an `OTHER` reason
    
</dd>
</dl>

<dl>
<dd>

**updatedTime:** `Optional<OffsetDateTime>` — When the revocation was effected on the initiator's side
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.fdx.getConsent(consentId) -> FdxConsentGrant</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Returns a consent grant by its identifier.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.fdx().getConsent(
    GetConsentFdxRequest
        .builder()
        .consentId("consentId")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**consentId:** `String` — Unique identifier of the consent grant.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.fdx.getRecipient(recipientId) -> GetRecipientResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Returns metadata for a single recipient (application), identified by `recipientId`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.fdx().getRecipient(
    GetRecipientFdxRequest
        .builder()
        .recipientId("recipientId")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**recipientId:** `String` — The recipient's (application's) identifier (a UUID), as returned by `/fdx/recipients`.
    
</dd>
</dl>

<dl>
<dd>

**oauthStateId:** `Optional<String>` — Optional. If this lookup happens during an active OAuth flow, pass the value of the OAuth `state` parameter to help Plaid correlate this request in logs.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## BankTransfer Event
<details><summary><code>client.bankTransfer.event.list(request) -> SyncPagingIterable&amp;lt;BankTransferEvent&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/bank_transfer/event/list` endpoint to get a list of Plaid-initiated ACH or bank transfer events based on specified filter criteria. When using Auth with micro-deposit verification enabled, this endpoint can be used to fetch status updates on ACH micro-deposits. For more details, see [micro-deposit events](https://plaid.com/docs/auth/coverage/microdeposit-events/).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.bankTransfer().event().list(
    BankTransferEventListRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**startDate:** `Optional<OffsetDateTime>` — The start datetime of bank transfers to list. This should be in RFC 3339 format (i.e. `2019-12-06T22:35:49Z`)
    
</dd>
</dl>

<dl>
<dd>

**endDate:** `Optional<OffsetDateTime>` — The end datetime of bank transfers to list. This should be in RFC 3339 format (i.e. `2019-12-06T22:35:49Z`)
    
</dd>
</dl>

<dl>
<dd>

**bankTransferId:** `Optional<String>` — Plaid's unique identifier for a bank transfer.
    
</dd>
</dl>

<dl>
<dd>

**accountId:** `Optional<String>` — The account ID to get events for all transactions to/from an account.
    
</dd>
</dl>

<dl>
<dd>

**bankTransferType:** `Optional<BankTransferEventListBankTransferType>` 
    
</dd>
</dl>

<dl>
<dd>

**eventTypes:** `Optional<List<BankTransferEventType>>` — Filter events by event type.
    
</dd>
</dl>

<dl>
<dd>

**count:** `Optional<Integer>` — The maximum number of bank transfer events to return. If the number of events matching the above parameters is greater than `count`, the most recent events will be returned.
    
</dd>
</dl>

<dl>
<dd>

**offset:** `Optional<Integer>` — The offset into the list of bank transfer events. When `count`=25 and `offset`=0, the first 25 events will be returned. When `count`=25 and `offset`=25, the next 25 bank transfer events will be returned.
    
</dd>
</dl>

<dl>
<dd>

**originationAccountId:** `Optional<String>` — The origination account ID to get events for transfers from a specific origination account.
    
</dd>
</dl>

<dl>
<dd>

**direction:** `Optional<BankTransferEventListDirection>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.bankTransfer.event.sync(request) -> BankTransferEventSyncResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/bank_transfer/event/sync` allows you to request up to the next 25 Plaid-initiated bank transfer events that happened after a specific `event_id`. When using Auth with micro-deposit verification enabled, this endpoint can be used to fetch status updates on ACH micro-deposits. For more details, see [micro-deposit events](https://plaid.com/docs/auth/coverage/microdeposit-events/).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.bankTransfer().event().sync(
    BankTransferEventSyncRequest
        .builder()
        .afterId(1)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**afterId:** `Integer` — The latest (largest) `event_id` fetched via the sync endpoint, or 0 initially.
    
</dd>
</dl>

<dl>
<dd>

**count:** `Optional<Integer>` — The maximum number of bank transfer events to return.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## BankTransfer Sweep
<details><summary><code>client.bankTransfer.sweep.get(request) -> BankTransferSweepGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/bank_transfer/sweep/get` endpoint fetches information about the sweep corresponding to the given `sweep_id`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.bankTransfer().sweep().get(
    BankTransferSweepGetRequest
        .builder()
        .sweepId("sweep_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**sweepId:** `String` — Identifier of the sweep.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.bankTransfer.sweep.list(request) -> BankTransferSweepListResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/bank_transfer/sweep/list` endpoint fetches information about the sweeps matching the given filters.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.bankTransfer().sweep().list(
    BankTransferSweepListRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**originationAccountId:** `Optional<String>` — If multiple origination accounts are available, `origination_account_id` must be used to specify the account that the sweeps belong to.
    
</dd>
</dl>

<dl>
<dd>

**startTime:** `Optional<OffsetDateTime>` — The start `created` datetime of sweeps to return (RFC 3339 format).
    
</dd>
</dl>

<dl>
<dd>

**endTime:** `Optional<OffsetDateTime>` — The end `created` datetime of sweeps to return (RFC 3339 format).
    
</dd>
</dl>

<dl>
<dd>

**count:** `Optional<Integer>` — The maximum number of sweeps to return.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## BankTransfer Balance
<details><summary><code>client.bankTransfer.balance.get(request) -> BankTransferBalanceGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/bank_transfer/balance/get` endpoint to see the available balance in your bank transfer account. Debit transfers increase this balance once their status is posted. Credit transfers decrease this balance when they are created.

The transactable balance shows the amount in your account that you are able to use for transfers, and is essentially your available balance minus your minimum balance.

Note that this endpoint can only be used with FBO accounts, when using Bank Transfers in the Full Service configuration. It cannot be used on your own account when using Bank Transfers in the BTS Platform configuration.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.bankTransfer().balance().get(
    BankTransferBalanceGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**originationAccountId:** `Optional<String>` — If multiple origination accounts are available, `origination_account_id` must be used to specify the account for which balance will be returned.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## BeaconReport Syndication
<details><summary><code>client.beaconReport.syndication.list(request) -> SyncPagingIterable&amp;lt;BeaconReportSyndication&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/beacon/report_syndication/list` endpoint to view all Beacon Reports that have been syndicated to a specific Beacon User. This endpoint returns Beacon Report Syndications which are references to Beacon Reports created either by you, or another Beacon customer, that matched the specified Beacon User. A Beacon User can have multiple active Beacon Report Syndications at once. The results from this endpoint are paginated; the `next_cursor` field will be populated if there is another page of results that can be retrieved. To fetch the next page, pass the `next_cursor` value as the `cursor` parameter in the next request.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.beaconReport().syndication().list(
    BeaconReportSyndicationListRequest
        .builder()
        .beaconUserId("becusr_42cF1MNo42r9Xj")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**beaconUserId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**cursor:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.beaconReport.syndication.get(request) -> BeaconReportSyndicationGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Returns a Beacon Report Syndication for a given Beacon Report Syndication id.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.beaconReport().syndication().get(
    BeaconReportSyndicationGetRequest
        .builder()
        .beaconReportSyndicationId("becrsn_11111111111111")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**beaconReportSyndicationId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Credit Profile
<details><summary><code>client.credit.profile.getReport(request) -> CraCreditProfileReportGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/cra/credit_profile/report/get` retrieves a credit profile report for a user.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credit().profile().getReport(
    CraCreditProfileReportGetRequest
        .builder()
        .userId("user_id")
        .consumerReportPermissiblePurpose(ConsumerReportPermissiblePurpose.ACCOUNT_REVIEW_CREDIT)
        .clientReportId("client_report_id")
        .reportType(CraCreditProfileReportType.QUALIFY)
        .inquiryType(CraCreditProfileInquiryType.SOFT_INQUIRY)
        .version(CraCreditProfileReportVersion.V1)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**consumerReportPermissiblePurpose:** `ConsumerReportPermissiblePurpose` 
    
</dd>
</dl>

<dl>
<dd>

**clientReportId:** `String` — Client-generated identifier, which can be used by lenders to track loan applications.
    
</dd>
</dl>

<dl>
<dd>

**reportType:** `CraCreditProfileReportType` 
    
</dd>
</dl>

<dl>
<dd>

**inquiryType:** `CraCreditProfileInquiryType` 
    
</dd>
</dl>

<dl>
<dd>

**version:** `CraCreditProfileReportVersion` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Identity Verification
<details><summary><code>client.identity.verification.create(request) -> IdentityVerificationCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Create a new Identity Verification for the user specified by the `client_user_id` and/or `user_id` field. At least one of these two fields must be provided. The requirements and behavior of the verification are determined by the `template_id` provided. If `user_id` is provided, there must be an associated user; otherwise, an error will be returned.


If you don't know whether an active Identity Verification exists for a given `client_user_id` and/or `user_id`, you can specify `"is_idempotent": true` in the request body. With idempotency enabled, a new Identity Verification will only be created if one does not already exist for the associated `client_user_id` and/or `user_id`, and `template_id`. If an Identity Verification is found, it will be returned unmodified with a `200 OK` HTTP status code.


If `user_id` is not provided, you can also use this endpoint to supply information you already have collected about the user; if any of these fields are specified, the screens prompting the user to enter them will be skipped during the Link flow. If `user_id` is provided, user information can not be included in the request body. Please use the `/user/update` endpoint to update user data instead.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.identity().verification().create(
    IdentityVerificationCreateRequest
        .builder()
        .isShareable(true)
        .templateId("idvtmp_4FrXJvfQU3zGUR")
        .gaveConsent(true)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**clientUserId:** `Optional<String>` — A unique ID that identifies the end user in your system. Either a `user_id` or the `client_user_id` must be provided. This ID can also be used to associate user-specific data from other Plaid products. Financial Account Matching requires this field and the `/link/token/create` `client_user_id` to be consistent. Personally identifiable information, such as an email address or phone number, should not be used in the `client_user_id`.
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**isShareable:** `Boolean` — A flag specifying whether you would like Plaid to expose a shareable URL for the verification being created.
    
</dd>
</dl>

<dl>
<dd>

**templateId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**language:** `Optional<IdentityVerificationLanguage>` 
    
</dd>
</dl>

<dl>
<dd>

**gaveConsent:** `Boolean` 
    
</dd>
</dl>

<dl>
<dd>

**user:** `Optional<IdentityVerificationCreateRequestUser>` 
    
</dd>
</dl>

<dl>
<dd>

**isIdempotent:** `Optional<Boolean>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.identity.verification.get(request) -> IdentityVerificationGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Retrieve a previously created Identity Verification.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.identity().verification().get(
    IdentityVerificationGetRequest
        .builder()
        .identityVerificationId("idv_52xR9LKo77r1Np")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**identityVerificationId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.identity.verification.list(request) -> SyncPagingIterable&amp;lt;IdentityVerification&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Filter and list Identity Verifications created by your account
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.identity().verification().list(
    IdentityVerificationListRequest
        .builder()
        .templateId("idvtmp_4FrXJvfQU3zGUR")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**templateId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**clientUserId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` — A unique user identifier, created by calling `/user/create`. Either a `user_id` or the `client_user_id` must be provided. The `user_id` may only be used instead of the `client_user_id` if you were not a pre-existing user of `/user/create` as of December 10, 2025, or if you have since [migrated to the new User APIs](https://plaid.com/docs/api/users/migrate-to-new-user-apis); for more details, see [New User APIs](https://plaid.com/docs/api/users/user-apis). If both this field and the `client_user_id` are present in the request, the `user_id` must have been created from the provided `client_user_id`.
    
</dd>
</dl>

<dl>
<dd>

**cursor:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.identity.verification.retry(request) -> IdentityVerificationRetryResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Allow a customer to retry their Identity Verification
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.identity().verification().retry(
    IdentityVerificationRetryRequest
        .builder()
        .clientUserId("your-db-id-3b24110")
        .templateId("idvtmp_4FrXJvfQU3zGUR")
        .strategy(Strategy.RESET)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**clientUserId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**templateId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**strategy:** `Strategy` 
    
</dd>
</dl>

<dl>
<dd>

**user:** `Optional<IdentityVerificationRequestUser>` 
    
</dd>
</dl>

<dl>
<dd>

**steps:** `Optional<IdentityVerificationRetryRequestStepsObject>` 
    
</dd>
</dl>

<dl>
<dd>

**isShareable:** `Optional<Boolean>` — A flag specifying whether you would like Plaid to expose a shareable URL for the verification being retried. If a value for this flag is not specified, the `is_shareable` setting from the original verification attempt will be used.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.identity.verification.createAutofill(request) -> IdentityVerificationAutofillCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Try to autofill an Identity Verification based on the provided phone number, date of birth and country of residence.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.identity().verification().createAutofill(
    IdentityVerificationAutofillCreateRequest
        .builder()
        .identityVerificationId("flwses_42cF1MNo42r9Xj")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**identityVerificationId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Partner Insights
<details><summary><code>client.partner.insights.get(request) -> CraPartnerInsightsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/cra/partner_insights/get` returns cash flow insights for a specified user.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.partner().insights().get(
    CraPartnerInsightsGetRequest
        .builder()
        .userToken("user_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**userTier:** `Optional<CraUserTier>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Processor Signal
<details><summary><code>client.processor.signal.evaluate(request) -> ProcessorSignalEvaluateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use `/processor/signal/evaluate` to evaluate a planned ACH transaction to get a return risk assessment and additional risk signals.

`/processor/signal/evaluate` uses Rulesets that are configured on the end customer's Dashboard and can be used with either the Signal Transaction Scores product or the Balance product. Which product is used will be determined by the `ruleset_key` that you provide. Note that only customer-configured rulesets work with this endpoint; as a processor partner, you cannot create or configure your own rulesets. For more details, see [Signal Rules](https://plaid.com/docs/signal/signal-rules/).

Note: This request may have higher latency if Signal Transaction Scores is being added to an existing Item for the first time, or when using a Balance-only ruleset. This is because Plaid must communicate directly with the institution to request data.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.processor().signal().evaluate(
    ProcessorSignalEvaluateRequest
        .builder()
        .processorToken("processor_token")
        .clientTransactionId("client_transaction_id")
        .amount(1.1)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**processorToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**clientTransactionId:** `String` — The unique ID that you would like to use to refer to this transaction. For your convenience mapping your internal data, you could use your internal ID/identifier for this transaction. The max length for this field is 36 characters.
    
</dd>
</dl>

<dl>
<dd>

**amount:** `Double` — The transaction amount, in USD (e.g. `102.05`)
    
</dd>
</dl>

<dl>
<dd>

**userPresent:** `Optional<Boolean>` — `true` if the end user is present while initiating the ACH transfer and the endpoint is being called; `false` otherwise (for example, when the ACH transfer is scheduled and the end user is not present, or you call this endpoint after the ACH transfer but before submitting the Nacha file for ACH processing).
    
</dd>
</dl>

<dl>
<dd>

**clientUserId:** `Optional<String>` — A unique ID that identifies the end user in your system. This ID is used to correlate requests by a user with multiple Items. Personally identifiable information, such as an email address or phone number, should not be used in the `client_user_id`.
    
</dd>
</dl>

<dl>
<dd>

**isRecurring:** `Optional<Boolean>` — **true** if the ACH transaction is a recurring transaction; **false** otherwise.
    
</dd>
</dl>

<dl>
<dd>

**defaultPaymentMethod:** `Optional<String>` 

The default ACH payment method to complete the transaction.

`SAME_DAY_ACH`: Same Day ACH by Nacha. The debit transaction is processed and settled on the same day.

`STANDARD_ACH`: Standard ACH by Nacha.

`MULTIPLE_PAYMENT_METHODS`: If there is no default debit rail or there are multiple payment methods.

Possible values:  `SAME_DAY_ACH`, `STANDARD_ACH`, `MULTIPLE_PAYMENT_METHODS`
    
</dd>
</dl>

<dl>
<dd>

**user:** `Optional<SignalUser>` 
    
</dd>
</dl>

<dl>
<dd>

**device:** `Optional<SignalDevice>` 
    
</dd>
</dl>

<dl>
<dd>

**rulesetKey:** `Optional<String>` — The key of the ruleset to use for this transaction. You can configure a ruleset using the Plaid Dashboard, under [Signal->Rules](https://dashboard.plaid.com/signal/risk-profiles). If not provided, for customers who began using Signal Transaction Scores before October 15, 2025, by default, no ruleset will be used; for customers who began using Signal Transaction Scores after that date, or for Balance customers, the `default` ruleset will be used. For more details, or to opt out of using a ruleset, see [Signal Rules](https://plaid.com/docs/signal/signal-rules/).
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.processor.signal.reportDecision(request) -> ProcessorSignalDecisionReportResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

After you call `/processor/signal/evaluate`, Plaid will normally infer the outcome from your Signal Rules. However, if you are not using Signal Rules, if the Signal Rules outcome was `REVIEW`, or if you take a different action than the one determined by the Signal Rules, you will need to call `/processor/signal/decision/report`. This helps improve Signal Transaction Score accuracy for your account and is necessary for proper functioning of the rule performance and rule tuning capabilities in the Dashboard. If your effective decision changes after calling `/processor/signal/decision/report` (for example, you indicated that you accepted a transaction, but later on, your payment processor rejected it, so it was never initiated), call `/processor/signal/decision/report` again for the transaction to correct Plaid's records.

If you are using Plaid Transfer as your payment processor, you also do not need to call `/processor/signal/decision/report`, as Plaid can infer outcomes from your Transfer activity.

If using a Balance-only ruleset, this endpoint will not impact scores (Balance does not use scores), but is necessary to view accurate transaction outcomes and tune rule logic in the Dashboard.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.processor().signal().reportDecision(
    ProcessorSignalDecisionReportRequest
        .builder()
        .processorToken("processor_token")
        .clientTransactionId("client_transaction_id")
        .initiated(true)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**processorToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**clientTransactionId:** `String` — Must be the same as the `client_transaction_id` supplied when calling `/processor/signal/evaluate`
    
</dd>
</dl>

<dl>
<dd>

**initiated:** `Boolean` 

`true` if the ACH transaction was initiated, `false` otherwise.

This field must be returned as a boolean. If formatted incorrectly, this will result in an [`INVALID_FIELD`](https://plaid.com/docs/errors/invalid-request/#invalid_field) error.
    
</dd>
</dl>

<dl>
<dd>

**daysFundsOnHold:** `Optional<Integer>` 

The actual number of days (hold time) since the ACH debit transaction that you wait before making funds available to your customers. The holding time could affect the ACH return rate.

For example, use 0 if you make funds available to your customers instantly or the same day following the debit transaction, or 1 if you make funds available the next day following the debit initialization.
    
</dd>
</dl>

<dl>
<dd>

**decisionOutcome:** `Optional<SignalDecisionOutcome>` 
    
</dd>
</dl>

<dl>
<dd>

**paymentMethod:** `Optional<SignalPaymentMethod>` 
    
</dd>
</dl>

<dl>
<dd>

**amountInstantlyAvailable:** `Optional<Double>` — The amount (in USD) made available to your customers instantly following the debit transaction. It could be a partial amount of the requested transaction (example: 102.05).
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.processor.signal.reportReturn(request) -> ProcessorSignalReturnReportResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Call the `/processor/signal/return/report` endpoint to report a returned transaction that was previously sent to the `/processor/signal/evaluate` endpoint. Your feedback will be used by the model to incorporate the latest risk trend in your portfolio.

If you are using the [Plaid Transfer product](https://plaid.com/docs/transfer) to create transfers, it is not necessary to use this endpoint, as Plaid already knows whether the transfer was returned.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.processor().signal().reportReturn(
    ProcessorSignalReturnReportRequest
        .builder()
        .processorToken("processor_token")
        .clientTransactionId("client_transaction_id")
        .returnCode("return_code")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**processorToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**clientTransactionId:** `String` — Must be the same as the `client_transaction_id` supplied when calling `/processor/signal/evaluate`
    
</dd>
</dl>

<dl>
<dd>

**returnCode:** `String` 

Must be a valid ACH return code (e.g. "R01")

If formatted incorrectly, this will result in an [`INVALID_FIELD`](https://plaid.com/docs/errors/invalid-request/#invalid_field) error.
    
</dd>
</dl>

<dl>
<dd>

**returnedAt:** `Optional<OffsetDateTime>` — Date and time when you receive the returns from your payment processors, in ISO 8601 format (`YYYY-MM-DDTHH:mm:ssZ`).
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.processor.signal.prepare(request) -> ProcessorSignalPrepareResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

When a processor token is not initialized with `signal`, call `/processor/signal/prepare` to opt-in that processor token to the data collection process, which will improve the accuracy of the Signal Transaction Score.

If this endpoint is called with a processor token that is already initialized with `signal`, it will return a 200 response and will not modify the processor token.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.processor().signal().prepare(
    ProcessorSignalPrepareRequest
        .builder()
        .processorToken("processor_token")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**processorToken:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Servicing Subscription
<details><summary><code>client.servicing.subscription.create(request) -> CraServicingSubscriptionCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/cra/servicing/subscription/create` subscribes a user to CRA report-update webhooks for a given scope.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.servicing().subscription().create(
    CraServicingSubscriptionCreateRequest
        .builder()
        .userId("user_id")
        .scope(CraReportScope.PLAID_NETWORK)
        .products(
            Arrays.asList(
                CraReportProduct.craBaseReport(
                    CraReportCreateBaseReportProductConfig
                        .builder()
                        .version("version")
                        .build()
                )
            )
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**scope:** `CraReportScope` 
    
</dd>
</dl>

<dl>
<dd>

**cadence:** `Optional<CraSubscriptionCadence>` 
    
</dd>
</dl>

<dl>
<dd>

**webhook:** `Optional<String>` — The URL to which the webhook should be sent. If provided, this will override the URL set in the dashboard.
    
</dd>
</dl>

<dl>
<dd>

**products:** `List<CraReportProduct>` — The products included in this subscription. `options` are not supported for `cra_base_report` on servicing subscriptions.
    
</dd>
</dl>

<dl>
<dd>

**daysRequested:** `Optional<Integer>` — The number of days of history to include in each report the subscription generates. Defaults to 184. Maximum is 731. If a value lower than 180 is provided, a minimum of 180 days of history will be requested. Only supported for subscriptions with a `cadence`; must be null or omitted otherwise.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.servicing.subscription.delete(request) -> CraServicingSubscriptionDeleteResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/cra/servicing/subscription/delete` removes the CRA servicing subscription identified by `subscription_id`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.servicing().subscription().delete(
    CraServicingSubscriptionDeleteRequest
        .builder()
        .subscriptionId("subscription_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**subscriptionId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.servicing.subscription.get(request) -> CraServicingSubscriptionGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/cra/servicing/subscription/get` returns the CRA servicing subscription identified by `subscription_id`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.servicing().subscription().get(
    CraServicingSubscriptionGetRequest
        .builder()
        .subscriptionId("subscription_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**subscriptionId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.servicing.subscription.list(request) -> CraServicingSubscriptionListResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/cra/servicing/subscription/list` returns all CRA servicing subscriptions for a user, across scopes.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.servicing().subscription().list(
    CraServicingSubscriptionListRequest
        .builder()
        .userId("user_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**userId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.servicing.subscription.update(request) -> CraServicingSubscriptionUpdateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/cra/servicing/subscription/update` modifies an existing CRA servicing subscription. Fields left blank are unchanged; provided fields overwrite the current value. Use `reset_fields` to clear fields.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.servicing().subscription().update(
    CraServicingSubscriptionUpdateRequest
        .builder()
        .subscriptionId("subscription_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**subscriptionId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**webhook:** `Optional<String>` — The URL to which the webhook should be sent. If provided, this will override the URL set in the dashboard.
    
</dd>
</dl>

<dl>
<dd>

**products:** `Optional<List<CraReportProduct>>` — The products included in this subscription. If provided, this replaces the subscription's entire product list. `options` are not supported for `cra_base_report` on servicing subscriptions.
    
</dd>
</dl>

<dl>
<dd>

**daysRequested:** `Optional<Integer>` — The number of days of history to include in each report the subscription generates. Maximum is 731. If a value lower than 180 is provided, a minimum of 180 days of history will be requested. Resetting it restores the default of 184. Only supported for subscriptions with a `cadence`; must be null or omitted otherwise.
    
</dd>
</dl>

<dl>
<dd>

**resetFields:** `Optional<List<CraServicingSubscriptionUpdateRequestResettableField>>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Transfer Recurring
<details><summary><code>client.transfer.recurring.get(request) -> TransferRecurringGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/transfer/recurring/get` fetches information about the recurring transfer corresponding to the given `recurring_transfer_id`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().recurring().get(
    TransferRecurringGetRequest
        .builder()
        .recurringTransferId("recurring_transfer_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**recurringTransferId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.recurring.create(request) -> TransferRecurringCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/recurring/create` endpoint to initiate a new recurring transfer. This capability is not currently supported for Transfer UI or Transfer for Platforms (beta) customers.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().recurring().create(
    TransferRecurringCreateRequest
        .builder()
        .accessToken("access_token")
        .idempotencyKey("idempotency_key")
        .accountId("account_id")
        .type(TransferType.DEBIT)
        .network(TransferRecurringNetwork.ACH)
        .amount("amount")
        .description("description")
        .schedule(
            TransferRecurringSchedule
                .builder()
                .intervalUnit(TransferScheduleIntervalUnit.WEEK)
                .intervalCount(1)
                .intervalExecutionDay(1)
                .startDate(LocalDate.parse("2023-01-15"))
                .build()
        )
        .user(
            TransferUserInRequest
                .builder()
                .legalName("legal_name")
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**idempotencyKey:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**accountId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**fundingAccountId:** `Optional<String>` — Specify the account used to fund the transfer. Customers can find a list of `funding_account_id`s in the Accounts page of your Plaid Dashboard, under the "Account ID" column. If this field is left blank, it will default to the default `funding_account_id` specified during onboarding.
    
</dd>
</dl>

<dl>
<dd>

**type:** `TransferType` 
    
</dd>
</dl>

<dl>
<dd>

**network:** `TransferRecurringNetwork` 
    
</dd>
</dl>

<dl>
<dd>

**achClass:** `Optional<AchClass>` 
    
</dd>
</dl>

<dl>
<dd>

**amount:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**userPresent:** `Optional<Boolean>` — If the end user is initiating the specific transfer themselves via an interactive UI, this should be `true`; for automatic recurring payments where the end user is not actually initiating each individual transfer, it should be `false`.
    
</dd>
</dl>

<dl>
<dd>

**isoCurrencyCode:** `Optional<String>` — The currency of the transfer amount. The default value is "USD".
    
</dd>
</dl>

<dl>
<dd>

**description:** `String` — The description of the recurring transfer. Maximum of 15 characters.
    
</dd>
</dl>

<dl>
<dd>

**testClockId:** `Optional<String>` — Plaid's unique identifier for a test clock. This field may only be used when using the `sandbox` environment. If provided, the created `recurring_transfer` is associated with the `test_clock`. New originations are automatically generated when the associated `test_clock` advances. For more details, see [Simulating recurring transfers](https://plaid.com/docs/transfer/sandbox/#simulating-recurring-transfers).
    
</dd>
</dl>

<dl>
<dd>

**schedule:** `TransferRecurringSchedule` 
    
</dd>
</dl>

<dl>
<dd>

**user:** `TransferUserInRequest` 
    
</dd>
</dl>

<dl>
<dd>

**device:** `Optional<TransferDevice>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.recurring.list(request) -> SyncPagingIterable&amp;lt;RecurringTransfer&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/recurring/list` endpoint to see a list of all your recurring transfers and their statuses. Results are paginated; use the `count` and `offset` query parameters to retrieve the desired recurring transfers.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().recurring().list(
    TransferRecurringListRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**startTime:** `Optional<OffsetDateTime>` — The start `created` datetime of recurring transfers to list. This should be in RFC 3339 format (i.e. `2019-12-06T22:35:49Z`)
    
</dd>
</dl>

<dl>
<dd>

**endTime:** `Optional<OffsetDateTime>` — The end `created` datetime of recurring transfers to list. This should be in RFC 3339 format (i.e. `2019-12-06T22:35:49Z`)
    
</dd>
</dl>

<dl>
<dd>

**count:** `Optional<Integer>` — The maximum number of recurring transfers to return.
    
</dd>
</dl>

<dl>
<dd>

**offset:** `Optional<Integer>` — The number of recurring transfers to skip before returning results.
    
</dd>
</dl>

<dl>
<dd>

**fundingAccountId:** `Optional<String>` — Filter recurring transfers to only those with the specified `funding_account_id`.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.recurring.cancel(request) -> TransferRecurringCancelResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/recurring/cancel` endpoint to cancel a recurring transfer.  A scheduled transfer that hasn't been submitted to the bank will be cancelled.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().recurring().cancel(
    TransferRecurringCancelRequest
        .builder()
        .recurringTransferId("recurring_transfer_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**recurringTransferId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Transfer Authorization
<details><summary><code>client.transfer.authorization.create(request) -> TransferAuthorizationCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/authorization/create` endpoint to authorize a transfer. This endpoint must be called prior to calling `/transfer/create`. The transfer authorization will expire if not used after one hour. (You can contact your account manager to change the default authorization lifetime.)

There are four possible outcomes to calling this endpoint:

  - If the `authorization.decision` in the response is `declined`, the proposed transfer has failed the risk check and you cannot proceed with the transfer.

  - If the `authorization.decision` is `user_action_required`, additional user input is needed, usually to fix a broken bank connection, before Plaid can properly assess the risk. You need to launch Link in update mode to complete the required user action. When calling `/link/token/create` to get a new Link token, instead of providing `access_token` in the request, you should set [`transfer.authorization_id`](https://plaid.com/docs/api/link/#link-token-create-request-transfer-authorization-id) as the `authorization.id`. After the Link flow is completed, you may re-attempt the authorization.

  - If the `authorization.decision` is `approved`, and the `authorization.decision_rationale.code` is `null`, the transfer has passed the risk check and you can proceed to call `/transfer/create`.

  - If the `authorization.decision` is `approved` and the `authorization.decision_rationale.code` is non-`null`, the risk check could not be run: you may proceed with the transfer, but should perform your own risk evaluation. For more details, see the response schema.

In Plaid's Sandbox environment the decisions will be returned as follows:

  - To approve a transfer with `null` rationale code, make an authorization request with an `amount` less than the available balance in the account.

  - To approve a transfer with the rationale code `MANUALLY_VERIFIED_ITEM`, create an Item in Link through the [Same-Day Micro-deposits flow](https://plaid.com/docs/auth/coverage/testing/#testing-same-day-micro-deposits).

  - To get an authorization decision of `user_action_required`, [reset the login for an Item](https://plaid.com/docs/sandbox/#item_login_required).

  - To decline a transfer with the rationale code `NSF`, the available balance on the account must be less than the authorization `amount`. See [Create Sandbox test data](https://plaid.com/docs/sandbox/user-custom/) for details on how to customize data in Sandbox.

  - To decline a transfer with the rationale code `RISK`, the available balance on the account must be exactly $0. See [Create Sandbox test data](https://plaid.com/docs/sandbox/user-custom/) for details on how to customize data in Sandbox.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().authorization().create(
    TransferAuthorizationCreateRequest
        .builder()
        .accessToken("access_token")
        .accountId("account_id")
        .type(TransferType.DEBIT)
        .network(TransferNetwork.ACH)
        .amount("amount")
        .user(
            TransferAuthorizationUserInRequest
                .builder()
                .legalName("legal_name")
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**accountId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**fundingAccountId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**ledgerId:** `Optional<String>` — Specify which ledger balance should be used to fund the transfer. You can find a list of `ledger_id`s in the Accounts page of your Plaid Dashboard. If this field is left blank, this will default to the id of the default ledger balance.
    
</dd>
</dl>

<dl>
<dd>

**paymentProfileToken:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**type:** `TransferType` 
    
</dd>
</dl>

<dl>
<dd>

**network:** `TransferNetwork` 
    
</dd>
</dl>

<dl>
<dd>

**amount:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**achClass:** `Optional<AchClass>` 
    
</dd>
</dl>

<dl>
<dd>

**wireDetails:** `Optional<TransferWireDetails>` 
    
</dd>
</dl>

<dl>
<dd>

**user:** `TransferAuthorizationUserInRequest` 
    
</dd>
</dl>

<dl>
<dd>

**userId:** `Optional<String>` — The Plaid-generated user ID returned by `/user/create` for the end user associated with this transfer's Item. This identifier is separate from the account-holder details in `user`. Omit or set to `null` if unavailable; otherwise, provide a non-empty string. This field does not currently affect authorization decisions.
    
</dd>
</dl>

<dl>
<dd>

**device:** `Optional<TransferAuthorizationDevice>` 
    
</dd>
</dl>

<dl>
<dd>

**originationAccountId:** `Optional<String>` — Plaid's unique identifier for the origination account for this authorization. If not specified, the default account will be used.
    
</dd>
</dl>

<dl>
<dd>

**isoCurrencyCode:** `Optional<String>` — The currency of the transfer amount. The default value is "USD".
    
</dd>
</dl>

<dl>
<dd>

**idempotencyKey:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**userPresent:** `Optional<Boolean>` — If the end user is initiating the specific transfer themselves via an interactive UI, this should be `true`; for automatic recurring payments where the end user is not actually initiating each individual transfer, it should be `false`. This field is not currently used and is present to support planned future functionality.
    
</dd>
</dl>

<dl>
<dd>

**withGuarantee:** `Optional<Boolean>` — If set to `false`, Plaid will not offer a `guarantee_decision` for this request (Guarantee customers only). This field is deprecated in favor of `guarantee`.
    
</dd>
</dl>

<dl>
<dd>

**requestGuarantee:** `Optional<Boolean>` — Indicates whether the transfer should be evaluated for guarantee coverage. When set to `true`, Plaid assesses the transfer for guarantee coverage and returns a decision in the authorization response. When omitted or set to `false`, the authorization is evaluated without guarantee coverage.
    
</dd>
</dl>

<dl>
<dd>

**beaconSessionId:** `Optional<String>` — The unique identifier returned by Plaid's [beacon](https://plaid.com/docs/transfer/guarantee/#using-a-beacon) when it is run on your webpage.
    
</dd>
</dl>

<dl>
<dd>

**originatorClientId:** `Optional<String>` — The Plaid client ID that is the originator of this transfer. Only needed if creating transfers on behalf of another client as a [Platform customer](https://plaid.com/docs/transfer/application/#originators-vs-platforms).
    
</dd>
</dl>

<dl>
<dd>

**creditFundsSource:** `Optional<TransferCreditFundsSource>` 
    
</dd>
</dl>

<dl>
<dd>

**testClockId:** `Optional<String>` — Plaid's unique identifier for a test clock. This field may only be used when using `sandbox` environment. If provided, the `authorization` is created at the `virtual_time` on the provided test clock.
    
</dd>
</dl>

<dl>
<dd>

**rulesetKey:** `Optional<String>` — The key of the Ruleset for the transaction. If not provided, Signal will use the `default` ruleset.
    
</dd>
</dl>

<dl>
<dd>

**customAttributes:** `Optional<Map<String, Optional<String>>>` 
    
</dd>
</dl>

<dl>
<dd>

**userAttributes:** `Optional<TransferAuthorizationUserAttributes>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.authorization.cancel(request) -> TransferAuthorizationCancelResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/authorization/cancel` endpoint to cancel a transfer authorization. A transfer authorization is eligible for cancellation if it has not yet been used to create a transfer.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().authorization().cancel(
    TransferAuthorizationCancelRequest
        .builder()
        .authorizationId("authorization_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**authorizationId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Transfer Balance
<details><summary><code>client.transfer.balance.get(request) -> TransferBalanceGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

(Deprecated) Use the `/transfer/ledger/get` endpoint to view a balance held with Plaid.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().balance().get(
    TransferBalanceGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**originatorClientId:** `Optional<String>` — Client ID of the end customer.
    
</dd>
</dl>

<dl>
<dd>

**type:** `Optional<TransferBalanceType>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Transfer Capabilities
<details><summary><code>client.transfer.capabilities.get(request) -> TransferCapabilitiesGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/capabilities/get` endpoint to determine the RTP eligibility information of an account to be used with Transfer. This endpoint works on all Transfer-capable Items, including those created by `/transfer/migrate_account`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().capabilities().get(
    TransferCapabilitiesGetRequest
        .builder()
        .accessToken("access_token")
        .accountId("account_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accessToken:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**accountId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**paymentProfileToken:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Transfer Configuration
<details><summary><code>client.transfer.configuration.get(request) -> TransferConfigurationGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/configuration/get` endpoint to view your transfer product configurations.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().configuration().get(
    TransferConfigurationGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**originatorClientId:** `Optional<String>` — The Plaid client ID of the transfer originator. Should only be present if `client_id` is a [Platform customer](https://plaid.com/docs/transfer/application/#originators-vs-platforms).
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Transfer Ledger
<details><summary><code>client.transfer.ledger.get(request) -> TransferLedgerGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/ledger/get` endpoint to view a balance on the ledger held with Plaid.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().ledger().get(
    TransferLedgerGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**ledgerId:** `Optional<String>` — Specify which ledger balance to get. Customers can find a list of `ledger_id`s in the Accounts page of your Plaid Dashboard. If this field is left blank, this will default to the id of the default ledger balance.
    
</dd>
</dl>

<dl>
<dd>

**originatorClientId:** `Optional<String>` — Client ID of the end customer.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.ledger.distribute(request) -> TransferLedgerDistributeResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/ledger/distribute` endpoint to move available balance between ledgers, if you have multiple. If you're a platform, you can move funds between one of your ledgers and one of your customer's ledgers.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().ledger().distribute(
    TransferLedgerDistributeRequest
        .builder()
        .fromLedgerId("from_ledger_id")
        .toLedgerId("to_ledger_id")
        .amount("amount")
        .idempotencyKey("idempotency_key")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**fromLedgerId:** `String` — The Ledger to pull money from.
    
</dd>
</dl>

<dl>
<dd>

**toLedgerId:** `String` — The Ledger to credit money to.
    
</dd>
</dl>

<dl>
<dd>

**amount:** `String` — The amount to move (decimal string with two digits of precision e.g. "10.00"). Amount must be positive.
    
</dd>
</dl>

<dl>
<dd>

**idempotencyKey:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**description:** `Optional<String>` — An optional description for the ledger distribute operation.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.ledger.deposit(request) -> TransferLedgerDepositResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/ledger/deposit` endpoint to deposit funds into Plaid Ledger.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().ledger().deposit(
    TransferLedgerDepositRequest
        .builder()
        .amount("amount")
        .idempotencyKey("idempotency_key")
        .network(TransferAchNetwork.ACH)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**originatorClientId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**fundingAccountId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**ledgerId:** `Optional<String>` — Specify which ledger balance to deposit to. Customers can find a list of `ledger_id`s in the Accounts page of your Plaid Dashboard. If this field is left blank, this will default to the id of the default ledger balance.
    
</dd>
</dl>

<dl>
<dd>

**amount:** `String` — A positive amount of how much will be deposited into ledger (decimal string with two digits of precision e.g. "5.50").
    
</dd>
</dl>

<dl>
<dd>

**description:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**idempotencyKey:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**network:** `TransferAchNetwork` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.ledger.withdraw(request) -> TransferLedgerWithdrawResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/ledger/withdraw` endpoint to withdraw funds from a Plaid Ledger balance.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().ledger().withdraw(
    TransferLedgerWithdrawRequest
        .builder()
        .amount("amount")
        .idempotencyKey("idempotency_key")
        .network(TransferNetwork.ACH)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**originatorClientId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**fundingAccountId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**ledgerId:** `Optional<String>` — Specify which ledger balance to withdraw from. Customers can find a list of `ledger_id`s in the Accounts page of your Plaid Dashboard. If this field is left blank, this will default to the id of the default ledger balance.
    
</dd>
</dl>

<dl>
<dd>

**amount:** `String` — A positive amount of how much will be withdrawn from the ledger balance (decimal string with two digits of precision e.g. "5.50").
    
</dd>
</dl>

<dl>
<dd>

**description:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**idempotencyKey:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**network:** `TransferNetwork` 

The network or rails used for the withdrawal: `ach` for Standard ACH or `same-day-ach` for Same Day ACH. The limit for a single Standard ACH withdrawal is $10,000,000, and the limit for a single Same Day ACH withdrawal is $1,000,000; withdrawals above the limit for their network will fail.

The Same Day ACH cutoff is 3:00 PM Eastern Time and the Standard ACH cutoff is 8:30 PM Eastern Time. If a `same-day-ach` withdrawal is submitted on a banking day after the Same Day ACH cutoff and before the Standard ACH cutoff, it is downgraded to Standard ACH. Withdrawals submitted after the Standard ACH cutoff, or on a weekend or bank holiday, stay Same Day ACH and are submitted in the first Same Day ACH window of the next banking day. See [ACH processing windows](https://plaid.com/docs/transfer/creating-transfers/#ach-processing-windows).
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.ledger.listEvents(request) -> SyncPagingIterable&amp;lt;TransferLedgerEvent&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/ledger/event/list` endpoint to get a list of ledger events for a specific ledger based on specified filter criteria.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().ledger().listEvents(
    TransferLedgerEventListRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**originatorClientId:** `Optional<String>` — Filter transfer events to only those with the specified originator client. (This field is specifically for resellers. Caller's client ID will be used if this field is not specified.)
    
</dd>
</dl>

<dl>
<dd>

**startDate:** `Optional<OffsetDateTime>` — The start created datetime of transfers to list. This should be in RFC 3339 format (i.e. 2019-12-06T22:35:49Z)
    
</dd>
</dl>

<dl>
<dd>

**endDate:** `Optional<OffsetDateTime>` — The end created datetime of transfers to list. This should be in RFC 3339 format (i.e. 2019-12-06T22:35:49Z)
    
</dd>
</dl>

<dl>
<dd>

**ledgerId:** `Optional<String>` — Plaid's unique identifier for a Plaid Ledger Balance.
    
</dd>
</dl>

<dl>
<dd>

**ledgerEventId:** `Optional<String>` — Plaid's unique identifier for the ledger event.
    
</dd>
</dl>

<dl>
<dd>

**sourceType:** `Optional<LedgerEventSourceType>` 
    
</dd>
</dl>

<dl>
<dd>

**sourceId:** `Optional<String>` — Plaid's unique identifier for a transfer, sweep, or refund.
    
</dd>
</dl>

<dl>
<dd>

**count:** `Optional<Integer>` — The maximum number of transfer events to return. If the number of events matching the above parameters is greater than `count`, the most recent events will be returned.
    
</dd>
</dl>

<dl>
<dd>

**offset:** `Optional<Integer>` — The offset into the list of transfer events. When `count`=25 and `offset`=0, the first 25 events will be returned. When `count`=25 and `offset`=25, the next 25 events will be returned.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Transfer Originator
<details><summary><code>client.transfer.originator.updateFundingAccount(request) -> TransferOriginatorFundingAccountUpdateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/originator/funding_account/update` endpoint to update the funding account associated with the originator.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().originator().updateFundingAccount(
    TransferOriginatorFundingAccountUpdateRequest
        .builder()
        .originatorClientId("originator_client_id")
        .fundingAccount(
            TransferFundingAccount
                .builder()
                .accessToken("access_token")
                .accountId("account_id")
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**originatorClientId:** `String` — The Plaid client ID of the transfer originator.
    
</dd>
</dl>

<dl>
<dd>

**fundingAccount:** `TransferFundingAccount` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.originator.createFundingAccount(request) -> TransferOriginatorFundingAccountCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/originator/funding_account/create` endpoint to create a new funding account for the originator.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().originator().createFundingAccount(
    TransferOriginatorFundingAccountCreateRequest
        .builder()
        .originatorClientId("originator_client_id")
        .fundingAccount(
            TransferFundingAccountWithDisplayName
                .builder()
                .accessToken("access_token")
                .accountId("account_id")
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**originatorClientId:** `String` — The Plaid client ID of the transfer originator.
    
</dd>
</dl>

<dl>
<dd>

**fundingAccount:** `TransferFundingAccountWithDisplayName` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.originator.create(request) -> TransferOriginatorCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/originator/create` endpoint to create a new originator and return an `originator_client_id`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().originator().create(
    TransferOriginatorCreateRequest
        .builder()
        .companyName("company_name")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**companyName:** `String` — The company name of the end customer being created. This will be displayed in public-facing surfaces, e.g. Plaid Dashboard.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.originator.get(request) -> TransferOriginatorGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/transfer/originator/get` endpoint gets status updates for an originator's onboarding process. This information is also available via the Transfer page on the Plaid dashboard.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().originator().get(
    TransferOriginatorGetRequest
        .builder()
        .originatorClientId("originator_client_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**originatorClientId:** `String` — Client ID of the end customer (i.e. the originator).
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.originator.list(request) -> SyncPagingIterable&amp;lt;Originator&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/transfer/originator/list` endpoint gets status updates for all of your originators' onboarding. This information is also available via the Plaid dashboard.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().originator().list(
    TransferOriginatorListRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**count:** `Optional<Integer>` — The maximum number of originators to return.
    
</dd>
</dl>

<dl>
<dd>

**offset:** `Optional<Integer>` — The number of originators to skip before returning results.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Transfer Metrics
<details><summary><code>client.transfer.metrics.get(request) -> TransferMetricsGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/metrics/get` endpoint to view your transfer product usage metrics.

In the Sandbox environment, this endpoint returns static placeholder values rather than metrics computed from your Sandbox transfer activity.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().metrics().get(
    TransferMetricsGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**originatorClientId:** `Optional<String>` — The Plaid client ID of the transfer originator. Should only be present if `client_id` is a [Platform customer](https://plaid.com/docs/transfer/application/#originators-vs-platforms).
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Transfer Event
<details><summary><code>client.transfer.event.list(request) -> SyncPagingIterable&amp;lt;TransferEvent&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/event/list` endpoint to get a list of transfer events based on specified filter criteria.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().event().list(
    TransferEventListRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**startDate:** `Optional<OffsetDateTime>` — The start `created` datetime of transfers to list. This should be in RFC 3339 format (i.e. `2019-12-06T22:35:49Z`)
    
</dd>
</dl>

<dl>
<dd>

**endDate:** `Optional<OffsetDateTime>` — The end `created` datetime of transfers to list. This should be in RFC 3339 format (i.e. `2019-12-06T22:35:49Z`)
    
</dd>
</dl>

<dl>
<dd>

**transferId:** `Optional<String>` — Plaid's unique identifier for a transfer.
    
</dd>
</dl>

<dl>
<dd>

**accountId:** `Optional<String>` — The account ID to get events for all transactions to/from an account.
    
</dd>
</dl>

<dl>
<dd>

**transferType:** `Optional<TransferEventListTransferType>` 
    
</dd>
</dl>

<dl>
<dd>

**eventTypes:** `Optional<List<TransferEventType>>` — Filter events by event type.
    
</dd>
</dl>

<dl>
<dd>

**sweepId:** `Optional<String>` — Plaid's unique identifier for a sweep.
    
</dd>
</dl>

<dl>
<dd>

**count:** `Optional<Integer>` — The maximum number of transfer events to return. If the number of events matching the above parameters is greater than `count`, the most recent events will be returned.
    
</dd>
</dl>

<dl>
<dd>

**offset:** `Optional<Integer>` — The offset into the list of transfer events. When `count`=25 and `offset`=0, the first 25 events will be returned. When `count`=25 and `offset`=25, the next 25 events will be returned.
    
</dd>
</dl>

<dl>
<dd>

**originationAccountId:** `Optional<String>` — The origination account ID to get events for transfers from a specific origination account.
    
</dd>
</dl>

<dl>
<dd>

**originatorClientId:** `Optional<String>` — Filter transfer events to only those with the specified originator client.
    
</dd>
</dl>

<dl>
<dd>

**fundingAccountId:** `Optional<String>` — Filter transfer events to only those with the specified `funding_account_id`.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.event.sync(request) -> TransferEventSyncResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

`/transfer/event/sync` allows you to request up to the next 500 transfer events that happened after a specific `event_id`. Use the `/transfer/event/sync` endpoint to guarantee you have seen all transfer events.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().event().sync(
    TransferEventSyncRequest
        .builder()
        .afterId(1)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**afterId:** `Integer` — The latest (largest) `event_id` fetched via the sync endpoint, or 0 initially.
    
</dd>
</dl>

<dl>
<dd>

**count:** `Optional<Integer>` — The maximum number of transfer events to return.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Transfer Sweep
<details><summary><code>client.transfer.sweep.get(request) -> TransferSweepGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/transfer/sweep/get` endpoint fetches a sweep corresponding to the given `sweep_id`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().sweep().get(
    TransferSweepGetRequest
        .builder()
        .sweepId("sweep_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**sweepId:** `String` — Plaid's unique identifier for the sweep (UUID) or a shortened form consisting of the first 8 characters of the identifier (8-digit hexadecimal string).
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.sweep.list(request) -> SyncPagingIterable&amp;lt;TransferSweep&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/transfer/sweep/list` endpoint fetches sweeps matching the given filters.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().sweep().list(
    TransferSweepListRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**startDate:** `Optional<OffsetDateTime>` — The start `created` datetime of sweeps to return (RFC 3339 format).
    
</dd>
</dl>

<dl>
<dd>

**endDate:** `Optional<OffsetDateTime>` — The end `created` datetime of sweeps to return (RFC 3339 format).
    
</dd>
</dl>

<dl>
<dd>

**count:** `Optional<Integer>` — The maximum number of sweeps to return.
    
</dd>
</dl>

<dl>
<dd>

**offset:** `Optional<Integer>` — The number of sweeps to skip before returning results.
    
</dd>
</dl>

<dl>
<dd>

**amount:** `Optional<String>` — Filter sweeps to only those with the specified amount.
    
</dd>
</dl>

<dl>
<dd>

**status:** `Optional<SweepStatus>` 
    
</dd>
</dl>

<dl>
<dd>

**originatorClientId:** `Optional<String>` — Filter sweeps to only those with the specified originator client.
    
</dd>
</dl>

<dl>
<dd>

**fundingAccountId:** `Optional<String>` — Filter sweeps to only those with the specified `funding_account_id`.
    
</dd>
</dl>

<dl>
<dd>

**transferId:** `Optional<String>` — Filter sweeps to only those with the included `transfer_id`.
    
</dd>
</dl>

<dl>
<dd>

**trigger:** `Optional<SweepTrigger>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Transfer Intent
<details><summary><code>client.transfer.intent.create(request) -> TransferIntentCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/intent/create` endpoint to generate a transfer intent object and invoke the Transfer UI.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().intent().create(
    TransferIntentCreateRequest
        .builder()
        .mode(TransferIntentCreateMode.PAYMENT)
        .amount("amount")
        .description("description")
        .user(
            TransferUserInRequest
                .builder()
                .legalName("legal_name")
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**accountId:** `Optional<String>` — The Plaid `account_id` corresponding to the end-user account that will be debited or credited.
    
</dd>
</dl>

<dl>
<dd>

**fundingAccountId:** `Optional<String>` 
    
</dd>
</dl>

<dl>
<dd>

**mode:** `TransferIntentCreateMode` 
    
</dd>
</dl>

<dl>
<dd>

**network:** `Optional<TransferIntentCreateNetwork>` 
    
</dd>
</dl>

<dl>
<dd>

**amount:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**description:** `String` — A description for the underlying transfer. Maximum of 15 characters.
    
</dd>
</dl>

<dl>
<dd>

**achClass:** `Optional<AchClass>` 
    
</dd>
</dl>

<dl>
<dd>

**originationAccountId:** `Optional<String>` — Plaid's unique identifier for the origination account for the intent. If not provided, the default account will be used.
    
</dd>
</dl>

<dl>
<dd>

**user:** `TransferUserInRequest` 
    
</dd>
</dl>

<dl>
<dd>

**metadata:** `Optional<Map<String, Optional<String>>>` 
    
</dd>
</dl>

<dl>
<dd>

**isoCurrencyCode:** `Optional<String>` — The currency of the transfer amount, e.g. "USD"
    
</dd>
</dl>

<dl>
<dd>

**requireGuarantee:** `Optional<Boolean>` — When `true`, the transfer requires a `GUARANTEED` decision by Plaid to proceed (Guarantee customers only).
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.intent.get(request) -> TransferIntentGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/intent/get` endpoint to retrieve more information about a transfer intent.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().intent().get(
    TransferIntentGetRequest
        .builder()
        .transferIntentId("transfer_intent_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**transferIntentId:** `String` — Plaid's unique identifier for a transfer intent object.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Transfer Repayment
<details><summary><code>client.transfer.repayment.list(request) -> SyncPagingIterable&amp;lt;TransferRepayment&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/transfer/repayment/list` endpoint fetches repayments matching the given filters. Repayments are returned in reverse-chronological order (most recent first) starting at the given `start_date`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().repayment().list(
    TransferRepaymentListRequest
        .builder()
        .startDate(OffsetDateTime.parse("2022-01-10T12:34:56Z"))
        .count(1)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**startDate:** `Optional<OffsetDateTime>` — The start `created` datetime of repayments to return (RFC 3339 format).
    
</dd>
</dl>

<dl>
<dd>

**endDate:** `Optional<OffsetDateTime>` — The end `created` datetime of repayments to return (RFC 3339 format).
    
</dd>
</dl>

<dl>
<dd>

**count:** `Optional<Integer>` — The maximum number of repayments to return.
    
</dd>
</dl>

<dl>
<dd>

**offset:** `Optional<Integer>` — The number of repayments to skip before returning results.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.repayment.listReturns(request) -> SyncPagingIterable&amp;lt;TransferRepaymentReturn&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/transfer/repayment/return/list` endpoint retrieves the set of returns that were batched together into the specified repayment. The sum of amounts of returns retrieved by this request equals the amount of the repayment.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().repayment().listReturns(
    TransferRepaymentReturnListRequest
        .builder()
        .repaymentId("d4bfce70-2470-4298-ae87-5e9b3e18bfaf")
        .count(1)
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**repaymentId:** `String` — Identifier of the repayment to query.
    
</dd>
</dl>

<dl>
<dd>

**count:** `Optional<Integer>` — The maximum number of repayments to return.
    
</dd>
</dl>

<dl>
<dd>

**offset:** `Optional<Integer>` — The number of repayments to skip before returning results.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Transfer Platform
<details><summary><code>client.transfer.platform.submitRequirement(request) -> TransferPlatformRequirementSubmitResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/platform/requirement/submit` endpoint to submit additional onboarding information that is needed by Plaid to approve or decline the originator. See [Requirement type schema documentation](https://docs.google.com/document/d/1NEQkTD0sVK50iAQi6xHigrexDUxZ4QxXqSEfV_FFTiU/) for a list of requirement types and possible values.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().platform().submitRequirement(
    TransferPlatformRequirementSubmitRequest
        .builder()
        .originatorClientId("originator_client_id")
        .requirementSubmissions(
            Arrays.asList(
                TransferPlatformRequirementSubmission
                    .builder()
                    .requirementType("requirement_type")
                    .value("value")
                    .build()
            )
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**originatorClientId:** `String` — The client ID of the originator
    
</dd>
</dl>

<dl>
<dd>

**requirementSubmissions:** `List<TransferPlatformRequirementSubmission>` — Use the `/transfer/platform/requirement/submit` endpoint to submit a list of requirement submissions that all relate to the originator. Must contain between 1 and 50 requirement submissions. See [Requirement type schema documentation](https://docs.google.com/document/d/1NEQkTD0sVK50iAQi6xHigrexDUxZ4QxXqSEfV_FFTiU/) for a list of requirements and possible values.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.platform.createOriginator(request) -> TransferPlatformOriginatorCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/platform/originator/create` endpoint to submit information about the originator you are onboarding, including the originator's agreement to the required legal terms.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().platform().createOriginator(
    TransferPlatformOriginatorCreateRequest
        .builder()
        .originatorClientId("originator_client_id")
        .tosAcceptanceMetadata(
            TransferPlatformTosAcceptanceMetadata
                .builder()
                .agreementAccepted(true)
                .originatorIpAddress("originator_ip_address")
                .agreementAcceptedAt(OffsetDateTime.parse("2024-01-15T09:30:00Z"))
                .build()
        )
        .originatorReviewedAt(OffsetDateTime.parse("2024-01-15T09:30:00Z"))
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**originatorClientId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**tosAcceptanceMetadata:** `TransferPlatformTosAcceptanceMetadata` 
    
</dd>
</dl>

<dl>
<dd>

**originatorReviewedAt:** `OffsetDateTime` — ISO8601 timestamp indicating the most recent time the platform collected onboarding data from the originator
    
</dd>
</dl>

<dl>
<dd>

**webhook:** `Optional<String>` — The webhook URL to which a `PLATFORM_ONBOARDING_UPDATE` webhook should be sent.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.platform.createPerson(request) -> TransferPlatformPersonCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/platform/person/create` endpoint to create a person associated with an originator (e.g. beneficial owner or control person) and optionally submit personal identification information for them.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().platform().createPerson(
    TransferPlatformPersonCreateRequest
        .builder()
        .originatorClientId("originator_client_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**originatorClientId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**name:** `Optional<TransferPlatformPersonName>` 
    
</dd>
</dl>

<dl>
<dd>

**emailAddress:** `Optional<String>` — A valid email address. Must not have leading or trailing spaces.
    
</dd>
</dl>

<dl>
<dd>

**phoneNumber:** `Optional<String>` — A valid phone number in E.164 format. Phone number input may be validated against valid number ranges; number strings that do not match a real-world phone numbering scheme may cause the request to fail, even in the Sandbox test environment.
    
</dd>
</dl>

<dl>
<dd>

**address:** `Optional<TransferPlatformPersonAddress>` 
    
</dd>
</dl>

<dl>
<dd>

**idNumber:** `Optional<TransferPlatformPersonIdNumber>` 
    
</dd>
</dl>

<dl>
<dd>

**dateOfBirth:** `Optional<LocalDate>` — The date of birth of the person. Formatted as YYYY-MM-DD.
    
</dd>
</dl>

<dl>
<dd>

**relationshipToOriginator:** `Optional<String>` — The relationship between this person and the originator they are related to.
    
</dd>
</dl>

<dl>
<dd>

**ownershipPercentage:** `Optional<Integer>` — The percentage of ownership this person has in the onboarding business. Only applicable to beneficial owners with 25% or more ownership.
    
</dd>
</dl>

<dl>
<dd>

**title:** `Optional<String>` — The title of the person at the business. Only applicable to control persons - for example, "CEO", "President", "Owner", etc.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Transfer Questionnaire
<details><summary><code>client.transfer.questionnaire.create(request) -> TransferQuestionnaireCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/transfer/questionnaire/create` endpoint generates a Plaid-hosted onboarding UI URL. Redirect the originator to this URL to provide their due diligence information and agree to Plaid's terms for ACH money movement.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().questionnaire().create(
    TransferQuestionnaireCreateRequest
        .builder()
        .originatorClientId("originator_client_id")
        .redirectUri("redirect_uri")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**originatorClientId:** `String` — Client ID of the end customer.
    
</dd>
</dl>

<dl>
<dd>

**redirectUri:** `String` — URL the end customer will be redirected to after completing questions in Plaid-hosted onboarding flow.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Transfer Diligence
<details><summary><code>client.transfer.diligence.submit(request) -> TransferDiligenceSubmitResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/diligence/submit` endpoint to submit transfer diligence on behalf of the originator (i.e., the end customer).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().diligence().submit(
    TransferDiligenceSubmitRequest
        .builder()
        .originatorClientId("originator_client_id")
        .originatorDiligence(
            TransferOriginatorDiligence
                .builder()
                .dba("dba")
                .taxId("tax_id")
                .address(
                    TransferOriginatorAddress
                        .builder()
                        .city("city")
                        .street("street")
                        .region("region")
                        .postalCode("postal_code")
                        .countryCode("country_code")
                        .build()
                )
                .website("website")
                .naicsCode("naics_code")
                .fundingAccount(
                    TransferFundingAccount
                        .builder()
                        .accessToken("access_token")
                        .accountId("account_id")
                        .build()
                )
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**originatorClientId:** `String` — Client ID of the originator whose diligence that you want to submit.
    
</dd>
</dl>

<dl>
<dd>

**originatorDiligence:** `TransferOriginatorDiligence` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.diligence.uploadDocument(request) -> TransferDiligenceDocumentUploadResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Third-party sender customers can use the `/transfer/diligence/document/upload` endpoint to upload a document on behalf of their end customer (i.e. originator) to Plaid. You'll need to send a request of type `multipart/form-data`.
You must provide the `client_id` in the `PLAID-CLIENT-ID` header and `secret` in the `PLAID-SECRET` header.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().diligence().uploadDocument(
    TransferDiligenceDocumentUploadRequest
        .builder()
        .originatorClientId("originator_client_id")
        .purpose(TransferDocumentPurpose.DUE_DILIGENCE)
        .file(
            new File("path/to/file")
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Transfer Refund
<details><summary><code>client.transfer.refund.create(request) -> TransferRefundCreateResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/refund/create` endpoint to create a refund for a transfer. A transfer can be refunded if the transfer was initiated in the past 180 days.

Refunds come out of the available balance of the ledger used for the original debit transfer. If there are not enough funds in the available balance to cover the refund amount, the refund will be rejected. Plaid does not impose a hold time before a refund can be created; you do not need to wait for the original transfer to settle.

A refund can still be issued even if the Item's `access_token` is no longer valid (e.g. if the user revoked OAuth consent or the Item was deleted via `/item/remove`), as long as the account and routing number pair used to make the original transaction is still valid. A refund cannot be issued if the Item has an [invalidated TAN](https://plaid.com/docs/auth/#tokenized-account-numbers), which can occur at Chase or PNC.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().refund().create(
    TransferRefundCreateRequest
        .builder()
        .transferId("transfer_id")
        .amount("amount")
        .idempotencyKey("idempotency_key")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**transferId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**amount:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**idempotencyKey:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.refund.get(request) -> TransferRefundGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

The `/transfer/refund/get` endpoint fetches information about the refund corresponding to the given `refund_id`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().refund().get(
    TransferRefundGetRequest
        .builder()
        .refundId("refund_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**refundId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.transfer.refund.cancel(request) -> TransferRefundCancelResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Use the `/transfer/refund/cancel` endpoint to cancel a refund.  A refund is eligible for cancellation if it has not yet been submitted to the payment network.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.transfer().refund().cancel(
    TransferRefundCancelRequest
        .builder()
        .refundId("refund_id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**refundId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## User Account
<details><summary><code>client.user.account.getSession(request) -> UserAccountSessionGetResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

This endpoint returns user permissioned account data, including identity and Item access tokens, for use with [Plaid Layer](https://plaid.com/docs/layer). Note that end users are permitted to edit the prefilled identity data in the Link flow before sharing it with you; you should treat any identity data returned by this endpoint as user-submitted, unverified data. For a verification layer, you can add [Identity Verification](https://plaid.com/docs/identity-verification/) to your flow, or check the submitted identity data against bank account data from linked accounts using [Identity Match](https://plaid.com/docs/identity/#identity-match).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.user().account().getSession(
    UserAccountSessionGetRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**publicToken:** `Optional<String>` — The public token generated by the end user Layer session. Required.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.user.account.sendSessionEvent(request) -> UserAccountSessionEventSendResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

This endpoint allows sending client-specific events related to Layer sessions for analytics and tracking purposes.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.user().account().sendSessionEvent(
    UserAccountSessionEventSendRequest
        .builder()
        .linkSessionId("link_session_id")
        .event(
            UserAccountSessionEvent
                .builder()
                .name("name")
                .timestamp(OffsetDateTime.parse("2024-01-15T09:30:00Z"))
                .build()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**cohortId:** `Optional<String>` — Optional cohort identifier for the user session.
    
</dd>
</dl>

<dl>
<dd>

**linkSessionId:** `String` — The Link session identifier.
    
</dd>
</dl>

<dl>
<dd>

**event:** `UserAccountSessionEvent` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

