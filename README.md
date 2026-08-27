# Tesseract OCR Demo (Java 21 + Maven + Tess4J)

A minimal, ready-to-run OCR application. Reads `sample.png`, extracts text
with Tesseract OCR (via the Tess4J wrapper), and prints it to the console.

## What's included

```
tesseract-ocr-demo/
├── pom.xml
├── sample.png                 <- sample test image (already included)
├── tessdata/
│   └── eng.traineddata         <- English language data (already included)
└── src/main/java/com/example/Main.java
```

## Prerequisites

- JDK 21+
- Maven 3.8+
- Internet access on first build (Maven needs to download the Tess4J
  dependency from Maven Central)
- On Linux/macOS you also need the native Tesseract/Leptonica libraries
  installed (Tess4J bundles native binaries for Windows, but relies on the
  system install elsewhere):

  ```bash
  # Ubuntu/Debian
  sudo apt-get install tesseract-ocr libtesseract-dev libleptonica-dev

  # macOS (Homebrew)
  brew install tesseract leptonica
  ```

## Run it

```bash
cd tesseract-ocr-demo
mvn clean compile
mvn exec:java
```

Or build a self-contained runnable jar (all dependencies bundled) and run it directly:

```bash
mvn clean package
java -jar target/tesseract-ocr-demo.jar
```

## Expected output

```
----- Extracted Text -----
Hello World

---------------------------
```

(Replace `sample.png` with your own image to OCR something else. Supported
formats: PNG, JPEG, GIF, BMP, TIFF.)

## Troubleshooting

**`UnsatisfiedLinkError`**
JNA can't find the native Tesseract/Leptonica libraries.
- Linux/macOS: install `tesseract-ocr` and `leptonica` (see Prerequisites).
- Windows: make sure you're using a 64-bit JDK matching the bundled DLLs.

**`TesseractException`**
Generic OCR failure — usually a bad file path or corrupted image/data file.
- Confirm `sample.png` exists in the directory you're running from.
- Confirm `tessdata/eng.traineddata` exists and isn't 0 bytes.

**Missing `tessdata` / "Error opening data file ...eng.traineddata"**
- Make sure `tessdata/eng.traineddata` is present next to `pom.xml`.
- `Main.java` uses `new File("tessdata").getAbsolutePath()`, so always run
  the app from the project root (not from inside `target/` or an IDE with a
  different working directory).
- To re-download the language file manually:
  ```bash
  curl -L -o tessdata/eng.traineddata \
    https://github.com/tesseract-ocr/tessdata_fast/raw/main/eng.traineddata
  ```

**Unsupported image format**
Tesseract natively supports TIFF, JPEG, GIF, PNG, BMP only.
- Convert other formats (e.g. WEBP, HEIC) to PNG/JPEG first.
- For PDFs, use `doOCR(File, int)` page-range overloads or Tess4J's
  `PDFUtilities` (requires Ghostscript).
