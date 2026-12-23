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
  <version>1.4.0</version>
</dependency>
```

### ⚠️ `carsxe-api` is deprecated

The old Maven artifact `io.github.carsxe:carsxe-api` (versions `1.0.0` to `1.0.2`) is **deprecated** and gets no more updates. It is still on Maven Central only because published artifacts cannot be deleted. Use `io.github.carsxe:carsxe` instead.

To migrate, change the `artifactId` and `version` in your `pom.xml`:

```diff
 <dependency>
   <groupId>io.github.carsxe</groupId>
-  <artifactId>carsxe-api</artifactId>
-  <version>1.0.2</version>
+  <artifactId>carsxe</artifactId>
+  <version>1.4.0</version>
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

---

## 📖 Usage

The CarsXE Java library provides methods corresponding to multiple endpoints. Below are examples for **all available products**:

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

### Ownership by VIN

Enterprise only. Required: `vin` — Optional: `include` (`demographics`, `emails`, `phones`, `vehicle_history`)

```java
Map<String, String> params = new HashMap<>();
params.put("vin", "1FT8X3BT0BEA61538");

Map<String, Object> ownership = carsxe.ownershipVin(params);
System.out.println(ownership);
```

### Ownership by Person

Enterprise only. Required: `first_name`, `last_name`, `address`, `zip` — Optional: `include`

```java
Map<String, String> params = new HashMap<>();
params.put("first_name", "John");
params.put("last_name", "Sample");
params.put("address", "123 Example St");
params.put("zip", "90210");

Map<String, Object> person = carsxe.ownershipPerson(params);
System.out.println(person);
```

### Ownership by Address

Enterprise only. Required: `address`, `zip` — Optional: `include`

```java
Map<String, String> params = new HashMap<>();
params.put("address", "123 Example St");
params.put("zip", "90210");

Map<String, Object> residents = carsxe.ownershipAddress(params);
System.out.println(residents);
```

### Ownership by ZIP

Enterprise only. Required: `zip` — Optional: `gender`, `min_age`, `max_age`, `income`, `page`, `limit`, `include`

```java
Map<String, String> params = new HashMap<>();
params.put("zip", "90210");
params.put("gender", "f");
params.put("min_age", "45");

Map<String, Object> zipSearch = carsxe.ownershipZip(params);
System.out.println(zipSearch);
```

---

## 📋 Endpoints

Here is the list of supported endpoints:

- `specs` – Decode VIN & get full vehicle specifications ([Vehicle Specifications](https://carsxe.com/vehicle-specifications))
- `internationalVinDecoder` – Decode VIN with worldwide support ([International VIN Decoder](https://carsxe.com/international-vin-decoder))
- `platedecoder` – Decode license plate info (plate, state, country) ([Vehicle Plate Decoder](https://carsxe.com/vehicle-plate-decoder))
- `marketvalue` – Estimate vehicle market value based on VIN (optional: `state`, `mileage`, `condition`) ([Vehicle Market Value](https://carsxe.com/vehicle-market-value))
- `history` – Retrieve vehicle history (ownership, accidents, etc.) ([Vehicle History](https://carsxe.com/vehicle-history))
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
- `ownershipVin` – Look up registered owner(s) by VIN (Enterprise)
- `ownershipPerson` – Resolve contact info by name and address (Enterprise)
- `ownershipAddress` – Find residents at a street address (Enterprise)
- `ownershipZip` – Search people in a ZIP code with optional filters (Enterprise)

Refer to the [CarsXE API Documentation](https://docs.carsxe.com) for more details about parameters and response formats.
