# 🚗 CarsXE Java API Library

The **CarsXE Java API Library** is a powerful and developer-friendly library that enables seamless integration with the CarsXE API. Access a wide range of vehicle data, including VIN decoding, market value estimation, license plate recognition, vehicle history, lien & theft checks, and more.

**Java Version:** Java 21 LTS

🌐 **Website:** [https://carsxe.com](https://carsxe.com)  
📄 **Docs:** [https://docs.carsxe.com](https://docs.carsxe.com)

### Products

- [Vehicle History](https://carsxe.com/vehicle-history)
- [Vehicle Plate Decoder](https://carsxe.com/vehicle-plate-decoder)
- [Vehicle Specifications](https://carsxe.com/vehicle-specifications)
- [International VIN Decoder](https://carsxe.com/international-vin-decoder)
- [Vehicle Images](https://carsxe.com/vehicle-images)
- [Vehicle Recalls](https://carsxe.com/vehicle-recalls)
- [Vehicle Market Value](https://carsxe.com/vehicle-market-value)

---

## 🚀 Installation

### Using Maven

Add the following dependency to your `pom.xml` file:

```xml
<dependency>
  <groupId>io.github.carsxe</groupId>
  <artifactId>carsxe</artifactId>
  <version>LATEST_VERSION</version>
</dependency>
```

Replace `LATEST_VERSION` with the newest release on [Maven Central](https://central.sonatype.com/artifact/io.github.carsxe/carsxe).

### ⚠️ `carsxe-api` is deprecated

The old Maven artifact `io.github.carsxe:carsxe-api` is **deprecated** and gets no more updates. It is still on Maven Central only because published artifacts cannot be deleted. Use `io.github.carsxe:carsxe` instead.

To migrate, change the `artifactId` and `version` in your `pom.xml`:

```diff
 <dependency>
   <groupId>io.github.carsxe</groupId>
-  <artifactId>carsxe-api</artifactId>
-  <version>OLD_VERSION</version>
+  <artifactId>carsxe</artifactId>
+  <version>LATEST_VERSION</version>
 </dependency>
```

The Java package and class name (`io.github.carsxe.CarsXE`) are the same, so your imports do not change. Do not keep both artifacts in one project, because they contain the same class.

---

## 🛠️ Configuration

To use the library, you need to create an instance of the `CarsXE` class with your API key:

```java
import io.github.carsxe.CarsXE;

CarsXE carsxe = new CarsXE("YOUR_API_KEY");
```

Replace `YOUR_API_KEY` with your own CarsXE API key. You can get your API key by signing up at [CarsXE](https://carsxe.com).

### Timeouts

> **Note:** These timeouts are not in every release. Older releases have no time limit.

By default the client waits up to 1 minute to connect and up to 10 minutes for data, because some calls are slow. To change this, pass your own timeouts: first connect, then read. `Duration.ZERO` means no limit.

```java
import java.time.Duration;

CarsXE carsxe = new CarsXE("YOUR_API_KEY", Duration.ofSeconds(10), Duration.ofMinutes(2));
```

A call that takes too long throws a `java.net.SocketTimeoutException`.

---

## 📖 Usage

The CarsXE Java library provides methods corresponding to multiple endpoints. Below are examples for **all available products**:

The examples use `Map`, `HashMap` and `List`, so add this import at the top of your file:

```java
import java.util.*;
```

### [VIN Specifications](https://carsxe.com/vehicle-specifications)

```java
Map<String, String> params = new HashMap<>();
params.put("vin", "WBAFR7C57CC811956");

Map<String, Object> specs = carsxe.specs(params);
System.out.println(specs);
```

### [Market Value](https://carsxe.com/vehicle-market-value)

Required: `vin` — Optional: `state` (US state code), `mileage` (numeric), `condition` (`excellent` | `clean` | `average` | `rough`)

```java
Map<String, String> params = new HashMap<>();
params.put("vin", "WBAFR7C57CC811956");
params.put("state", "CA");
params.put("mileage", "45000");
params.put("condition", "clean");

Map<String, Object> marketValue = carsxe.marketvalue(params);
System.out.println(marketValue);
```

### Legacy Market Value (v1)

This is the legacy v1 endpoint (`GET /marketvalue`). It still works for existing integrations. For new code, use `marketvalue` (v2), which also supports `state`, `mileage` and `condition`.

> **Note:** `marketvalueV1` is not in every release. In a release without it, code that calls it does not compile. To upgrade, use the newest release on [Maven Central](https://central.sonatype.com/artifact/io.github.carsxe/carsxe). If it is still missing, it is not published yet.

Required: `vin` — Optional: `format` (keep the default, `json`. This SDK parses JSON, so `xml` fails)

```java
Map<String, String> params = new HashMap<>();
params.put("vin", "WBAFR7C57CC811956");

Map<String, Object> marketValueV1 = carsxe.marketvalueV1(params);
System.out.println(marketValueV1);
```

### [Vehicle History](https://carsxe.com/vehicle-history)

```java
Map<String, String> params = new HashMap<>();
params.put("vin", "WBAFR7C57CC811956");

Map<String, Object> history = carsxe.history(params);
System.out.println(history);
```

### [License Plate Decoder](https://carsxe.com/vehicle-plate-decoder)

```java
Map<String, String> params = new HashMap<>();
params.put("plate", "7XER187");
params.put("state", "CA");
params.put("country", "US");

Map<String, Object> plateInfo = carsxe.platedecoder(params);
System.out.println(plateInfo);
```

### [License Plate Image Recognition](https://carsxe.com/vehicle-plate-decoder)

![License plate recognition sample](https://imagedelivery.net/moyiiSImjJPI_EZVxNMBBw/f49aed53-d736-4370-f3f4-97418841c800/public)

```java
String imageUrl = "https://imagedelivery.net/moyiiSImjJPI_EZVxNMBBw/f49aed53-d736-4370-f3f4-97418841c800/public";

Map<String, Object> plateRecognition = carsxe.plateImageRecognition(imageUrl);
System.out.println(plateRecognition);
```

### VIN OCR from Image

```java
String imageUrl = "https://user-images.githubusercontent.com/5663423/30922082-64edb4fa-a3a8-11e7-873e-3fbcdce8ea3a.png";

Map<String, Object> vinOcr = carsxe.vinOcr(imageUrl);
System.out.println(vinOcr);
```

### Year, Make, and Model Search

```java
Map<String, String> params = new HashMap<>();
params.put("year", "2023");
params.put("make", "Toyota");
params.put("model", "Camry");

Map<String, Object> ymm = carsxe.yearMakeModel(params);
System.out.println(ymm);
```

### [Vehicle Images](https://carsxe.com/vehicle-images)

```java
Map<String, String> params = new HashMap<>();
params.put("make", "BMW");
params.put("model", "X5");
params.put("year", "2019");

Map<String, Object> images = carsxe.images(params);
System.out.println(images);
```

### [Vehicle Recalls](https://carsxe.com/vehicle-recalls)

```java
Map<String, String> params = new HashMap<>();
params.put("vin", "1C4JJXR64PW696340");

Map<String, Object> recalls = carsxe.recalls(params);
System.out.println(recalls);
```

### [International VIN Decoder](https://carsxe.com/international-vin-decoder)

```java
Map<String, String> params = new HashMap<>();
params.put("vin", "WF0MXXGBWM8R43240");

Map<String, Object> internationalVin = carsxe.internationalVinDecoder(params);
System.out.println(internationalVin);
```

### OBD Codes Decoder

```java
Map<String, String> params = new HashMap<>();
params.put("code", "P0115");

Map<String, Object> obdCodes = carsxe.obdcodesdecoder(params);
System.out.println(obdCodes);
```

### Lien & Theft Check

```java
Map<String, String> params = new HashMap<>();
params.put("vin", "2C3CDXFG1FH762860");

Map<String, Object> lienTheft = carsxe.LienAndTheft(params);
System.out.println(lienTheft);
```

### [Recalls by Year, Make, and Model](https://carsxe.com/vehicle-recalls)

Required: `year`, `make`, `model`

```java
Map<String, String> params = new HashMap<>();
params.put("year", "2026");
params.put("make", "toyota");
params.put("model", "corolla");

Map<String, Object> recallsYmm = carsxe.recallsYmm(params);
System.out.println(recallsYmm);
```

### [Recalls Batch](https://carsxe.com/vehicle-recalls)

Submit up to 10,000 VINs, poll status, then fetch JSON results or download CSV. Provide at least one of `vins`, `csv`, or `csvUrl`. Optional: `webhookUrl`.

```java
Map<String, Object> body = new HashMap<>();
body.put("vins", List.of(
    "1HGBH41JXMN109186",
    "5YJSA1E26HF000001",
    "1C4JJXR64PW696340"
));

Map<String, Object> submit = carsxe.recallsBatchSubmit(body);
System.out.println(submit);

Map<String, String> batchParams = new HashMap<>();
batchParams.put("batchId", "brb_mnablbn7_wvbaqv");

Map<String, Object> status = carsxe.recallsBatchStatus(batchParams);
System.out.println(status);

Map<String, Object> results = carsxe.recallsBatchResults(batchParams);
System.out.println(results);

String csv = carsxe.recallsBatchDownload(batchParams);
System.out.println(csv);
```

### Year, Make, and Model Options

Optional: `year`, `make`, `model`, `dimension` (`years` | `makes` | `models` | `trims` | `variants`), `trim`

```java
Map<String, String> params = new HashMap<>();
params.put("year", "2026");
params.put("make", "Toyota");

Map<String, Object> options = carsxe.ymmOptions(params);
System.out.println(options);
```

> **Note:** The 14 methods below, from `recallsCampaigns` to `watchlistEvents`, are not in every release. In a release without them, code that calls them does not compile. To upgrade, use the newest release on [Maven Central](https://central.sonatype.com/artifact/io.github.carsxe/carsxe). If they are still missing, they are not published yet. They throw an `IllegalArgumentException` when a required parameter is missing.

### [Recall Campaign](https://carsxe.com/recalls-campaigns)

`GET /v1/recalls-campaigns`. Required: `make`, `code`

```java
Map<String, String> params = new HashMap<>();
params.put("make", "volkswagen");
params.put("code", "37M2");

Map<String, Object> campaign = carsxe.recallsCampaigns(params);
System.out.println(campaign);
```

### [Bulk Campaign Lookup](https://carsxe.com/recalls-campaigns)

`POST /v1/recalls-campaigns/bulk`. Required: `make`, `codes` (list of 1 to 100 codes for that make)

```java
Map<String, Object> body = new HashMap<>();
body.put("make", "volkswagen");
body.put("codes", List.of("37M2", "37M3"));

Map<String, Object> campaigns = carsxe.recallsCampaignsBulk(body);
System.out.println(campaigns);
```

### Vehicle Dimensions

`GET /v1/vehicle/dimensions`. Get measurements, parking category and weight class. Send exactly one set: `vin`; `plate` and `state` (US); or `year`, `make`, `model` and `trim`

```java
Map<String, String> params = new HashMap<>();
params.put("vin", "3TMKB5FNXRM012539");

Map<String, Object> dimensions = carsxe.vehicleDimensions(params);
System.out.println(dimensions);
```

### Vehicle Classify

`POST /v1/vehicle/classify`. Get the same dimensions data from a photo of one US plate. Required: `imageUrl` (public image URL)

```java
String imageUrl = "https://example.com/us-plate.jpg";

Map<String, Object> classified = carsxe.vehicleClassify(imageUrl);
System.out.println(classified);
```

### [Vehicle Total Cost of Ownership](https://carsxe.com/vehicle-tco)

`GET /v1/vehicle/tco`. Available on request. Required: `vin`, `zip`, `annual_miles`. Optional: `years`

```java
Map<String, String> params = new HashMap<>();
params.put("vin", "4T1BF1FK6HU280187");
params.put("zip", "20878");
params.put("annual_miles", "12000");

Map<String, Object> tco = carsxe.vehicleTco(params);
System.out.println(tco);
```

### Collateral Score

`POST /v1/vehicle/collateral-score`. Score vehicle collateral risk for lenders. Available on request. Required: `vin`, `mileage` (integer), `zip` (string, to keep leading zeros). Optional: `loan_term_months` (integer)

```java
Map<String, Object> loan = new HashMap<>();
loan.put("vin", "3TMKB5FNXRM012539");
loan.put("mileage", 42000);
loan.put("zip", "20878");
loan.put("loan_term_months", 48);

Map<String, Object> score = carsxe.collateralScore(loan);
System.out.println(score);
```

### Collateral Score Batch

Available on request.

- `POST /v1/vehicle/collateral-score/batch`. Required: `vehicles` (list of 1 to 500 maps with the `collateralScore` parameters). Optional: `webhook_url`
- `GET /v1/vehicle/collateral-score/batch`. Required: `batch_id`

```java
Map<String, Object> loan = new HashMap<>();
loan.put("vin", "3TMKB5FNXRM012539");
loan.put("mileage", 42000);
loan.put("zip", "20878");

Map<String, Object> body = new HashMap<>();
body.put("vehicles", List.of(loan));

Map<String, Object> scoreBatch = carsxe.collateralScoreBatchSubmit(body);
System.out.println(scoreBatch);

Map<String, String> batchParams = new HashMap<>();
batchParams.put("batch_id", (String) scoreBatch.get("batch_id"));

Map<String, Object> scoreResults = carsxe.collateralScoreBatchStatus(batchParams);
System.out.println(scoreResults);
```

### VIN Watchlist: Register

> **Note:** VIN Watchlist endpoints work only when VIN Watchlist is available (otherwise they return 404), and your account must be on credit billing (otherwise 403).

`POST /v1/watchlist/register`. Monitor 1 to 25 VINs and get webhooks for recall and value changes. Store the `webhook_secret` returned for each VIN. You need it to verify webhooks.

Required: `vins`, `events` (list of `recall_new`, `recall_remedy_available`, `value_shift`), `webhook_url`. Optional: `value_alert` (map with `interval_days`, `threshold_percent`, `comparison_days`; only with `value_shift`), `metadata` (map)

```java
Map<String, Object> body = new HashMap<>();
body.put("vins", List.of("1HGCV1F34LA000001"));
body.put("events", List.of("recall_new", "recall_remedy_available", "value_shift"));
body.put("webhook_url", "https://example.com/webhooks/carsxe-watchlist");
body.put("value_alert", Map.of("interval_days", 7, "threshold_percent", 8, "comparison_days", 30));

Map<String, Object> registered = carsxe.watchlistRegister(body);
System.out.println(registered);
```

### VIN Watchlist: Unregister

`DELETE /v1/watchlist/unregister`. Required: `vins` (list of 1 to 25 VINs)

```java
Map<String, Object> unregistered = carsxe.watchlistUnregister(Map.of("vins", List.of("1HGCV1F34LA000001")));
System.out.println(unregistered);
```

### VIN Watchlist: List and Dashboard

- `GET /v1/watchlist`. Optional: `limit`, `cursor` (the `next_cursor` of the previous page)
- `GET /v1/watchlist/dashboard`. No parameters

```java
Map<String, String> params = new HashMap<>();
params.put("limit", "25");

Map<String, Object> watched = carsxe.watchlist(params); // or carsxe.watchlist()
System.out.println(watched);

Map<String, Object> fleet = carsxe.watchlistDashboard();
System.out.println(fleet);
```

### VIN Watchlist: Test and Events

- `POST /v1/watchlist/test`. Send a test webhook event. Required: `vin` (a registered VIN)
- `GET /v1/watchlist/events`. List webhook events and delivery status. Optional: `limit`, `cursor` (the `next_cursor` of the previous page)

```java
Map<String, Object> test = carsxe.watchlistTest(Map.of("vin", "1HGCV1F34LA000001"));
System.out.println(test);

Map<String, String> params = new HashMap<>();
params.put("limit", "25");

Map<String, Object> events = carsxe.watchlistEvents(params); // or carsxe.watchlistEvents()
System.out.println(events);
```

---

## 📋 Endpoints

Here is the list of supported endpoints:

- `specs` – Decode VIN & get full vehicle specifications ([Vehicle Specifications](https://carsxe.com/vehicle-specifications))
- `internationalVinDecoder` – Decode VIN with worldwide support ([International VIN Decoder](https://carsxe.com/international-vin-decoder))
- `platedecoder` – Decode license plate info (plate, state, country) ([Vehicle Plate Decoder](https://carsxe.com/vehicle-plate-decoder))
- `marketvalue` – Estimate vehicle market value based on VIN (optional: `state`, `mileage`, `condition`) ([Vehicle Market Value](https://carsxe.com/vehicle-market-value))
- `history` – Retrieve vehicle history (title records, accidents, etc.) ([Vehicle History](https://carsxe.com/vehicle-history))
- `images` – Fetch images by make, model, year, trim ([Vehicle Images](https://carsxe.com/vehicle-images))
- `recalls` – Get safety recall data for a VIN ([Vehicle Recalls](https://carsxe.com/vehicle-recalls))
- `plateImageRecognition` – Read & decode plates from images ([Vehicle Plate Decoder](https://carsxe.com/vehicle-plate-decoder))
- `vinOcr` – Extract VINs from images using OCR
- `yearMakeModel` – Query vehicle by year, make, model, and trim (optional)
- `obdcodesdecoder` – Decode OBD error/diagnostic codes
- `LienAndTheft` – Check for lien and theft records on a vehicle
- `recallsYmm` – Get safety recall data by year, make, and model (no VIN) ([Vehicle Recalls](https://carsxe.com/vehicle-recalls))
- `recallsBatchSubmit` – Submit a bulk VIN recall batch (`vins`, `csv`, or `csvUrl`) ([Vehicle Recalls](https://carsxe.com/vehicle-recalls))
- `recallsBatchStatus` – Poll recall batch status by `batchId` ([Vehicle Recalls](https://carsxe.com/vehicle-recalls))
- `recallsBatchResults` – Fetch recall batch results as JSON ([Vehicle Recalls](https://carsxe.com/vehicle-recalls))
- `recallsBatchDownload` – Download recall batch results as CSV ([Vehicle Recalls](https://carsxe.com/vehicle-recalls))
- `ymmOptions` – List years, makes, models, trims, or variants for dropdowns

These are not in every release:

- `marketvalueV1` – Legacy v1 market value (optional: `format`). Use `marketvalue` (v2) for new code
- `recallsCampaigns` – Look up a manufacturer recall campaign code ([Recall Campaigns](https://carsxe.com/recalls-campaigns))
- `recallsCampaignsBulk` – Look up 1 to 100 campaign codes for one make ([Recall Campaigns](https://carsxe.com/recalls-campaigns))
- `vehicleDimensions` – Get measurements, parking category, and weight class
- `vehicleClassify` – Get the same dimensions data from a photo of one US plate
- `vehicleTco` – Project the total cost of ownership ([Vehicle TCO](https://carsxe.com/vehicle-tco))
- `collateralScore` – Score vehicle collateral risk for lenders
- `collateralScoreBatchSubmit` – Score 1 to 500 vehicles in one batch
- `collateralScoreBatchStatus` – Get batch progress and results by `batch_id`
- `watchlistRegister` – Monitor 1 to 25 VINs and get webhooks
- `watchlistUnregister` – Stop monitoring 1 to 25 VINs
- `watchlist` – List monitored VINs
- `watchlistDashboard` – Get a summary of the monitored fleet
- `watchlistTest` – Send a test webhook event for a registered VIN
- `watchlistEvents` – List webhook events and delivery status

Refer to the [CarsXE API Documentation](https://docs.carsxe.com) for more details about parameters and response formats.
