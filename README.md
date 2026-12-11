# Colcuidar Payment Reconciliation API

## Requirements

- Java 21 (JDK)
- Internet connection

No other installation is needed. The Maven wrapper (`mvnw`) downloads Maven and all dependencies on the first run.

## Run

Open a terminal in the project folder (the one that contains `pom.xml`).

**macOS / Linux**

```bash
set -a; source .env; set +a
./mvnw spring-boot:run
```

If you get `permission denied`, run `chmod +x mvnw` first.

The application is ready when the log shows `Started ReconcilitationApplication`.

## Test it

All the data needed to test the application is in the project:

- Schedule CSV: `src/main/resources/static/CSVdailyFile/datatestProductividad.csv`
- Billing statement PDFs: `src/main/resources/static/PDFBillingStatements/`

1. Open http://localhost:8080/swagger-ui.html
2. Expand **POST /api/schedule/upload** and click **Try it out**.
3. In `file`, choose `datatestProductividad.csv`.
4. In `extractionFiles`, choose one or more PDFs from `PDFBillingStatements` (click **Add string item** for each extra file).
5. Click **Execute**, then **Download file** to get the Excel review file.



## Resources used to implement this code.
https://commons.apache.org/proper/commons-csv/apidocs/index.html -- MODEL SERVICE
https://spring.io/guides/gs/uploading-files -- CONTOLLER
https://docs.spring.io/spring-framework/docs/7.0.x/javadoc-api/org/springframework/web/multipart/MultipartFile.html#getInputStream() -- CONTROLLER
https://docs.spring.io/spring-boot/api/java/org/springframework/boot/webmvc/test/autoconfigure/WebMvcTest.html -- TEST CONTROLLER 

