# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Zasady pracy

- Zanim rozpoczniesz wprowadzanie zmian w kodzie, upewnij się że gałąź jest czysta - tzn. że nie ma niescommitowanych zmian.
- Pliki do śledzenia pracy są w katalogu `worklog/`: `ACTIVE_CHANGE.md`, `CHANGELOG.md`, `TODO.md`.
- Dokumentacja projektu jest w katalogu `docs/`. Wyjątki, które zostają w katalogu głównym: `README.md` (strona startowa repozytorium), `CLAUDE.md` (wczytywany przez Claude Code tylko z katalogu głównego), `LICENSE`.
- Rozpoczęcie pracy nad nową funkcjonalnością wymaga wpisania jej na listę w `worklog/ACTIVE_CHANGE.md` pod nazwą zmiany `SYLAR-<yyMMdd>_<nr>`. Każdy wpis zawiera dwa paragrafy:
  - `Intencja` - do czego dążymy, zwięźle,
  - `Opis` - szczegóły, może być długi.
- Możesz proponować zadania do realizacji dobierając je z `worklog/TODO.md`
- Wprowadzenie każdej zmiany w kodzie i w dokumentacji wymaga jawnej akceptacji.
- Niczego nie commitujesz sam, ale proponujesz nazwę / opis commita gdy z poleceń nadzorującego wynika, że w kodzie wprowadzono spójną zmianę.
- Język commitów: polski.
- Nazwa zmiany: `SYLAR-<yyMMdd>_<nr>`, gdzie `<yyMMdd>` to data rozpoczęcia zmiany (wpisania jej do `ACTIVE_CHANGE.md`), a `<nr>` to kolejny numer zmiany rozpoczętej tego dnia. Nazwa nie zmienia się do zamknięcia zmiany.
- Format wiadomości commita: `SYLAR-<yyMMdd>_<nr> <xyz> <opis>`, gdzie `<xyz>` to trzycyfrowy numer kolejnego spójnego etapu w ramach danej zmiany (`001`, `002`, ...). Numeracja `<xyz>` jest liczona osobno dla każdej zmiany i ciągnie się przez kolejne dni, aż nadzorujący stwierdzi, że dany commit zamyka zmianę.
- Zamknięcie zmiany: gdy zmiana jest scommitowana i nadzorujący jawnie zgodził się uznać zadanie za wykonane, przenieś jej opis z `worklog/ACTIVE_CHANGE.md` do `worklog/CHANGELOG.md` (dopisanie, nigdy nadpisanie) i usuń go z `ACTIVE_CHANGE.md`. `CHANGELOG.md` ma dwie części:
  - na początku pliku: lista zmian od najnowszej do najstarszej, po jednej linii na zmianę - nazwa zmiany (`SYLAR-<yyMMdd>_<nr>`) i skrótowy opis; nowy wpis dodajesz na górę listy,
  - na końcu pliku: pełne opisy przeniesione z `ACTIVE_CHANGE.md`, od najstarszego do najnowszego; nowy opis dopisujesz na koniec pliku.
  
  Przeniesienie opisu do `CHANGELOG.md` jest ostatnim commitem zmiany: proponujesz dla niego wiadomość `SYLAR-<yyMMdd>_<nr> <xyz> Zamknięcie zmiany` (z kolejnym numerem `<xyz>`). Ten commit zawiera wyłącznie zmiany w `worklog/`.
- Nie ruszaj bez pytania: vendored `io.nayuki.png`, `application.properties`, plików pod `scripts`
- Procedury dla konkretnych zadań (np. dodanie wersji UI) są w skillu `.claude/skills/sylar-workflow/SKILL.md`.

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
- Core services: `RenameBufferedImageCmcProcessingService` (renaming stage), `ExtractCandlesBufferedImageCmcProcessingService` (extraction stage)
- Consumers: `PreprocessingCmcProcessFilesConsumer`, `ExtractChartAsFragmentCsvCmcProcessFilesConsumer`, `MergeCsvsFilesForDayCmcProcessFilesConsumer`
- Processing is phase-gated: the `cmc.processing.activated.maior.phases` property (pipe-separated) controls which `CmcProcessingMaiorPhase` enum values are active at runtime. Parsed in `@PostConstruct`.

### Key data flow (CMC)

CMC runs as three stages, each with its own `in` → `proc` → `out` directory triple (`dir.cmc.*` properties):

1. **Renaming** (`dir.cmc.in.raw` → `dir.cmc.proc.renaming` → `dir.cmc.out.renamed`): `PreprocessingCmcProcessFilesConsumer` calls `extractRawDataFromImage()` → `CmcRawDataContainer` (snapshot datetime, UI version, valor name, …). If the `RENAME_PNG` phase is active, the PNG is renamed using the detected snapshot datetime.
2. **Extraction** (`dir.cmc.in.extract` → `dir.cmc.proc.extracting` → `dir.cmc.out.extracted`): `ExtractChartAsFragmentCsvCmcProcessFilesConsumer` reads the chart (layout narrow/wide, interval, gauge values, candle positions) and writes a fragment CSV via `toCsvOutput()`.
3. **Merging** (`dir.cmc.in.fragment` → `dir.cmc.proc.merging` → `dir.cmc.out.merged`): `MergeCsvsFilesForDayCmcProcessFilesConsumer` merges fragment CSVs into a daily CSV.

### Character recognition approach

There is no external OCR library. The codebase uses handcrafted pixel-pattern matching: constants classes under `constants/fontsize16/`, `constants/fontsize17/`, etc. each encode pixel widths for individual characters at that font size. Similarly `constants/recoloring30/` holds patterns for a recolored variant. `FrameCoords` defines rectangular regions of interest; `TextPixelFlattenedArea` holds the flattened pixel data from such a region; predicates (`FontSize17ReportingUnknownTrimmedShapePredicate`, etc.) match trimmed pixel shapes against the known character tables.

### UIVersion versioning

The CMC app's layout has changed over time (v01–v06, from 2025-03 onwards; `V00` = version not detected). The `UIVersion` enum tracks these versions; each value carries the chart-marker start-pixel colour/tolerance and the valor-name font predicate (font 27 for v01–v03, font 24 for v04–v06). Region coordinates live in per-version providers `constants/framecoords/CmcVersionXXFrameCoordsProvider` (implementing `FrameCoordsProvider`); adding a version means adding a provider plus a `UIVersion` value. `scripts/imgc/iPad-cmc-extractor_vXX.bash` crops the same regions with ImageMagick and must be kept in sync with the providers. The version characteristics are documented in `docs/sylar.md`.

### Embedded library

`io.nayuki.png` (under `src/main/java/io/nayuki/png/`) is vendored directly — it is not a Maven/Gradle dependency. It provides a low-level PNG chunk reader/writer and palette/RGBA image types used by the STQ pipeline.

## Configuration (`application.properties`)

| Property | Purpose |
|---|---|
| `mainScheduler.enabled` | Master on/off switch for the scheduler |
| `loading.directory.stq.in` / `loading.directory.stq.processed` | STQ input and processed directories |
| `generatedCSV.directory.stq.out` | STQ CSV output directory |
| `dir.cmc.{in.raw,proc.renaming,out.renamed}` | CMC renaming stage directories |
| `dir.cmc.{in.extract,proc.extracting,out.extracted}` | CMC extraction stage directories |
| `dir.cmc.{in.fragment,proc.merging,out.merged}` | CMC CSV-merging stage directories |
| `cmc.processing.activated.maior.phases` | Pipe-separated list of active `CmcProcessingMaiorPhase` names |
| `processing.files.rename` | Whether to rename CMC files by detected snapshot datetime |
| `default.year` | Fallback year used when datetime cannot be fully parsed from image |
| `tradingDays.generator` | `stock` or `crypto` — controls trading-day calendar for STQ |

## Test Structure

Integration tests use `@SpringBootTest` and load actual PNG fixtures from `src/test/resources/test-files/`. Tests are named `<ServiceClass>_<Instrument><Date>_Test`. Use `@TestPropertySource` to override `application.properties` for specific test scenarios (see `ExtractCandlesBufferedImageCmcProcessingService_ActivatedMaiorPhasesTest`).

## Scripts

`scripts/` contains bash helpers for copying/moving PNGs and CSVs between directories and creating monthly archives. Variable names and directory conventions are documented in `sylar.md`.
