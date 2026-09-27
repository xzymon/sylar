# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run Commands

```bash
# Build
./gradlew build

# Run tests
./gradlew test

# Run a single test class
./gradlew test --tests "com.xzymon.sylar.service.ExtractCandlesBufferedImageCmcProcessingService_ActivatedMaiorPhasesTest"

# Run the application
./gradlew bootRun
```

Java 21, Spring Boot 3.4.0, Gradle 8.x. Packaged as WAR.

## Architecture Overview

Sylar is a scheduled image-processing service that extracts OHLC financial data from chart screenshots and outputs CSV files. It has two independent processing pipelines, both triggered by `MainScheduler` (polling every 15 seconds via `@Scheduled(cron = "0/15 * * * * *")`).

### Two pipelines

**STQ (Stooq)** — processes bar-chart PNGs from stooq.pl (15-minute candlestick charts for currencies and crypto).
- Input: palette-mode PNGs decoded via the embedded `io.nayuki.png` library into `BufferedPaletteImage`
- Core service: `BarStockPngPaletteImageProcessingService`
- Consumer: `StqProcessFilesConsumer`

**CMC (CoinMarketCap)** — processes candle-chart screenshots from the CMC mobile app (30-second interval).
- Input: standard RGBA PNGs decoded via `ImageIO.read()` into `BufferedImage`
- Core service: `ExtractCandlesBufferedImageCmcProcessingService` (implements `BufferedImageCmcProcessingService`)
- Consumer: `CmcProcessFilesConsumer`
- Processing is phase-gated: the `cmc.processing.activated.maior.phases` property (pipe-separated) controls which `CmcProcessingMaiorPhase` enum values are active at runtime. Parsed in `@PostConstruct`.

### Key data flow (CMC)

1. `MainScheduler` lists files in `loading.directory.cmc.in`, passes each to `CmcProcessFilesConsumer`
2. Consumer calls `CandleCmcBufferedImageProcessingService.extractRawDataFromImage()` → returns `CmcRawDataContainer`
3. The container accumulates all extracted data: snapshot datetime, valor name, detected chart layout (narrow/wide), interval, gauge values, candle positions, etc.
4. If `RENAME_PNG` phase is active, the file is renamed using the detected snapshot datetime before moving to the processed directory.

### Character recognition approach

There is no external OCR library. The codebase uses handcrafted pixel-pattern matching: constants classes under `constants/fontsize16/`, `constants/fontsize17/`, etc. each encode pixel widths for individual characters at that font size. Similarly `constants/recoloring30/` holds patterns for a recolored variant. `FrameCoords` defines rectangular regions of interest; `TextPixelFlattenedArea` holds the flattened pixel data from such a region; predicates (`FontSize17ReportingUnknownTrimmedShapePredicate`, etc.) match trimmed pixel shapes against the known character tables.

### UIVersion versioning

The CMC app's layout has changed over time (v01–v05, spanning 2025-03 through at least 2026-05). `UIVersion` enum tracks these versions. `CmcFrameCoordsConstants` currently holds coordinates for v01; adding support for other versions requires version-specific `FrameCoords` sets. The version characteristics are documented in `sylar.md`.

### Embedded library

`io.nayuki.png` (under `src/main/java/io/nayuki/png/`) is vendored directly — it is not a Maven/Gradle dependency. It provides a low-level PNG chunk reader/writer and palette/RGBA image types used by the STQ pipeline.

## Configuration (`application.properties`)

| Property | Purpose |
|---|---|
| `mainScheduler.enabled` | Master on/off switch for the scheduler |
| `loading.directory.stq.in` / `cmc.in` | Input directories (files consumed and moved after processing) |
| `loading.directory.cmc.renamed` | Intermediate directory when renaming CMC PNGs |
| `generatedCSV.directory.stq.out` / `cmc.out` | CSV output directories |
| `generatedPNG.directory.cmc.out` | PNG output directory (CMC) |
| `cmc.processing.activated.maior.phases` | Pipe-separated list of active `CmcProcessingMaiorPhase` names |
| `processing.files.rename` | Whether to rename CMC files by detected snapshot datetime |
| `default.year` | Fallback year used when datetime cannot be fully parsed from image |
| `tradingDays.generator` | `stock` or `crypto` — controls trading-day calendar for STQ |

## Test Structure

Integration tests use `@SpringBootTest` and load actual PNG fixtures from `src/test/resources/test-files/`. Tests are named `<ServiceClass>_<Instrument><Date>_Test`. Use `@TestPropertySource` to override `application.properties` for specific test scenarios (see `ExtractCandlesBufferedImageCmcProcessingService_ActivatedMaiorPhasesTest`).

## Scripts

`scripts/` contains bash helpers for copying/moving PNGs and CSVs between directories and creating monthly archives. Variable names and directory conventions are documented in `sylar.md`.
