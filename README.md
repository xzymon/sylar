# sylar
Data-extraction project: a scheduled Spring Boot service that reads financial chart screenshots
and extracts OHLC data from them into CSV files. Text and shapes are recognized with handcrafted
pixel-pattern matching (no external OCR).

## Pipelines

Both pipelines are driven by `MainScheduler`, which polls the input directories every 15 seconds.

- **STQ (Stooq)** – 15-minute bar charts from stooq.pl (currencies, crypto). Palette PNGs are decoded
  with the vendored `io.nayuki.png` library (see `Readme.markdown`).
- **CMC (CoinMarketCap)** – 30-second candle charts captured from the CMC app on iPad. Processing is split
  into phases (`CmcProcessingMaiorPhase`); the active ones are listed in
  `cmc.processing.activated.maior.phases`:
  `recognize raw png` → `prepare renamed png` → `rename png` → `load renamed png` → `read chart` →
  `prepare fragment csv output` → `produce fragment csv` → `load fragment csv` → `load many csvs` →
  `merge csvs` → `safe daily csv`.

### CMC UI versions

The CMC app layout changed over time, so screenshots are matched against a `UIVersion` (`V01`–`V06`,
`V00` = not detected). Each version has its own `CmcVersionXXFrameCoordsProvider` with the regions of
interest, a chart-marker colour and a font predicate for the valor name (font 27 for v01–v03,
font 24 for v04–v06). Version characteristics are described in `docs/sylar.md`.

## Running

Requirements: Java 21 (Gradle wrapper included).

```bash
./gradlew build      # build (WAR)
./gradlew test       # run tests
./gradlew bootRun    # start the service (port 18777)
```

Run a single test class:

```bash
./gradlew test --tests "com.xzymon.sylar.service.ExtractCandlesBufferedImageCmcProcessingService_ActivatedMaiorPhasesTest"
```

## Configuration

Set in `src/main/resources/application.properties`:

| Property | Purpose |
|---|---|
| `mainScheduler.enabled` | Master on/off switch for the scheduler |
| `loading.directory.stq.in` / `.processed`, `generatedCSV.directory.stq.out` | STQ input, processed and CSV output directories |
| `dir.cmc.in.raw`, `dir.cmc.proc.renaming`, `dir.cmc.out.renamed` | CMC renaming stage directories |
| `dir.cmc.in.extract`, `dir.cmc.proc.extracting`, `dir.cmc.out.extracted` | CMC extraction stage directories |
| `dir.cmc.in.fragment`, `dir.cmc.proc.merging`, `dir.cmc.out.merged` | CMC CSV-merging stage directories |
| `processing.files.rename` | Rename CMC PNGs using the detected snapshot datetime |
| `cmc.processing.activated.maior.phases` | Pipe-separated list of active CMC phases |
| `default.year` | Fallback year when the full date can't be read from the image |
| `tradingDays.generator` | `stock` or `crypto` – trading-day calendar for STQ |

## Scripts

- `scripts/*.bash` – copying/moving PNGs and CSVs between directories, monthly archives
  (see `docs/sylar-scripts.md`).
- `scripts/imgc/iPad-cmc-extractor_vXX.bash` – ImageMagick helpers that crop the regions of interest
  of a given UI version from an iPad screenshot; useful when preparing new character patterns.

## TODO
- sprawdzenie obrazów dla v04 - z tego powodu że font24 prawdopodobnie był tu błędnie podstawiony - prawdopodobnie powinien być font27
- wykonanie szerszych testów dla v05
- wykonanie szerszych testów dla v06 - conajmniej dla nich powinny być wyłapane przykłady dla wszystkich 6 30s wykresów (dla walut)
