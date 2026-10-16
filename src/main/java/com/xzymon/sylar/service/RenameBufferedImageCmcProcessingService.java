package com.xzymon.sylar.service;

import com.xzymon.sylar.constants.*;
import com.xzymon.sylar.constants.framecoords.*;
import com.xzymon.sylar.constants.marker.MarkerCharacter;
import com.xzymon.sylar.exception.IntervalExtractException;
import com.xzymon.sylar.helper.BufferedImageHelper;
import com.xzymon.sylar.helper.ColorReplacementHelper;
import com.xzymon.sylar.helper.ExtractedTagObject;
import com.xzymon.sylar.helper.MetadataPngFileHelper;
import com.xzymon.sylar.model.CmcRawDataContainer;
import com.xzymon.sylar.model.FrameCoords;
import com.xzymon.sylar.model.TextPixelFlattenedArea;
import com.xzymon.sylar.predicate.*;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.xzymon.sylar.config.SylarLogs.PHASE;
import static com.xzymon.sylar.config.SylarLogs.TEXT_DETECT;

@Service
@Slf4j
public class RenameBufferedImageCmcProcessingService implements CmcProcessingService, BufferedImageCmcProcessingService {
	private static final String UI_VERSION_01_02_CHART_TEXT = "G...we";
	private static final String UI_VERSION_03_CHART_TEXT = "Gotowe";


	@Value("${default.year}")
	private Integer defaultYearForNewFilename;

	@Value("${processing.files.rename}")
	private boolean renameFiles;

	// pipe-separated lista wartości odpowiadających property 'name' w enumie CmcProcessingMaiorPhase,
	// np. "recognize raw png|rename png" - parsowana do zbioru w initActivatedMaiorPhases()
	@Value("${cmc.processing.activated.maior.phases}")
	private String activatedMaiorPhasesRaw;

	Set<CmcProcessingMaiorPhase> activatedMaiorPhases;

	@PostConstruct
	void initActivatedMaiorPhases() {
		activatedMaiorPhases = Arrays.stream(activatedMaiorPhasesRaw.split("\\|"))
				.map(String::trim)
				.map(CmcProcessingMaiorPhase::fromString)
				.collect(Collectors.toSet());
	}

	@Override
	public boolean hasActivatedMaiorPhase(CmcProcessingMaiorPhase maiorPhase) {
		return activatedMaiorPhases.contains(maiorPhase);
	}

	@Override
	public CmcRawDataContainer extractRawDataFromImage(BufferedImage image, Map<String, ExtractedTagObject> metadataMap, Path inputPath) throws IOException {
		CmcRawDataContainer rawDataContainer = new CmcRawDataContainer();
		rawDataContainer.setExtractedMetadataMap(metadataMap);

		rawDataContainer.setSourceFileName(inputPath.getFileName().toString());

		if (hasActivatedMaiorPhase(CmcProcessingMaiorPhase.RECOGNIZE_RAW_PNG)) {
			PHASE.info("----> CmcProcessingMaiorPhase.RECOGNIZE_RAW_PNG");

			estimateUiVersionBasedOnSourceFileName(rawDataContainer);

			extractSnapshotDateTimeAreaInDataContainer(rawDataContainer, image);

			determineIfIsChartMarker(rawDataContainer, image);
			if (rawDataContainer.isChart()) {

				extractValorNameAreaInDataContainer(rawDataContainer, image);

				determineIfIsNarrowToolboxMarker(rawDataContainer, image);

				// toolbox flag może się pojawić w różnym miejscu - w zależności który widok jest na zdjęciu
				// najpierw (powyżej) przeprowadzono próbę sprawdzenia czy toolboxMarker jest obecny w położeniu charakterystycznym dla wąskiego wykresu
				// więc poniżej jest sprawdzenie czy flaga została ustawiona -> jeżeli tak to to jest wąski wykres
				if (rawDataContainer.isToolboxFlag()) {
					rawDataContainer.setNarrowFlag(true);
				} else {
					// skoro flaga nie została ustawiona - to teraz bieżemy ustawienia charakterystyczne dla szerokiego wykresu
					// i sprawdzamy czy zostanie wykryty toolboxMarker
					determineIfIsWideToolboxMarker(rawDataContainer, image);
					// jeżeli został wykryty toolboxMarker to ustawiamy flagę szerokiego wykresu
					rawDataContainer.setWideFlag(rawDataContainer.isToolboxFlag());
				}

				if (rawDataContainer.isToolboxFlag()) {
					//jeżeli toolboxFlag jest ustawiony, to mamy do czynienia z napisem w 2 rzędach - więc próbujemy zmapować znaki z 2 rzędów
					extractIntervalLine1AreaInDataContainer(rawDataContainer, image);

					extractIntervalLine2AreaInDataContainer(rawDataContainer, image);
				} else {
					// jeżeli nie jest ustawiony toolboxFlag - to znaczy że widok zawiera napis "Opcje" i interwał jest zapisany w jednym wierszu
					// - zatem należy zmapować kod interwału dla znanego charakterystycznego położenia tego kodu
					extractIntervalOptionsAreaInDataContainer(rawDataContainer, image);
					//ale w tym wypadku nie wiadomo czy wykres jest wąski czy szeroki
				}

				extractInterval(rawDataContainer);

				if (hasActivatedMaiorPhase(CmcProcessingMaiorPhase.PREPARE_RENAMED_PNG)) {
					PHASE.info("----> CmcProcessingMaiorPhase.PREPARE_RENAMED_PNG chart");
					prepareChartSnapshotDateTimeBasedFileNameForPNGFileRenamingMode(rawDataContainer);
				}
				return rawDataContainer;
			}

			determineIfIsAppNotChartMarker(rawDataContainer, image);
			// dalsze pobieranie danych nie ma sensu jeżeli to jednak nie jest prawidłowy obraz z wykresem
			if (!rawDataContainer.isAppNotChart()) {
				if (hasActivatedMaiorPhase(CmcProcessingMaiorPhase.PREPARE_RENAMED_PNG)) {
					PHASE.info("----> CmcProcessingMaiorPhase.PREPARE_RENAMED_PNG app not chart");
					prepareAppNotChartSnapshotDateTimeBasedFileNameForPNGFileRenamingMode(rawDataContainer);
				}
			} else {
				if (hasActivatedMaiorPhase(CmcProcessingMaiorPhase.PREPARE_RENAMED_PNG)) {
					PHASE.info("----> CmcProcessingMaiorPhase.PREPARE_RENAMED_PNG not app");
					prepareNotAppSnapshotDateTimeBasedFileNameForPNGFileRenamingMode(rawDataContainer);
				}
			}
		}

		return rawDataContainer;
	}

	private void estimateUiVersionBasedOnSourceFileName(CmcRawDataContainer rawDataContainer) {
		String sourceFileName = rawDataContainer.getSourceFileName();
		String transferOrdinalNumberString = sourceFileName.substring(0, 3);
		String snapshotOrdinalNumberString = sourceFileName.substring(4, 8);

		Integer transferOrdinalNumber = getIntegerFromString(transferOrdinalNumberString);
		Integer snapshotOrdinalNumber = getIntegerFromString(snapshotOrdinalNumberString);

		if (transferOrdinalNumber != null && snapshotOrdinalNumber != null) {
			if (transferOrdinalNumber < 4 || (transferOrdinalNumber == 4 && snapshotOrdinalNumber < 2210)) {
				rawDataContainer.setUiVersion(UIVersion.V01);
				rawDataContainer.setFrameCoordsProvider(new CmcVersion01FrameCoordsProvider());
				return;
			}
			if (transferOrdinalNumber < 21) {
				rawDataContainer.setUiVersion(UIVersion.V02);
				rawDataContainer.setFrameCoordsProvider(new CmcVersion02FrameCoordsProvider());
				return;
			}
			if (transferOrdinalNumber < 26 || (transferOrdinalNumber == 26 && snapshotOrdinalNumber < 6918)) {
				rawDataContainer.setUiVersion(UIVersion.V03);
				rawDataContainer.setFrameCoordsProvider(new CmcVersion03FrameCoordsProvider());
				return;
			}
			if (transferOrdinalNumber < 34 || (transferOrdinalNumber == 34 && snapshotOrdinalNumber < 9189)) {
				rawDataContainer.setUiVersion(UIVersion.V04);
				rawDataContainer.setFrameCoordsProvider(new CmcVersion04FrameCoordsProvider());
				return;
			}
			rawDataContainer.setUiVersion(UIVersion.V05);
			rawDataContainer.setFrameCoordsProvider(new CmcVersion05FrameCoordsProvider());
		}
	}

	private void extractSnapshotDateTimeAreaInDataContainer(CmcRawDataContainer rawDataContainer, BufferedImage image) throws IOException {
		FrameCoords frameCoords = rawDataContainer.getFrameCoordsProvider().getFrameCoords(FrameCoordsNames.SNAPSHOT_DATETIME);
		rawDataContainer.setSnapshotDateTimeFC(frameCoords);
		TextPixelFlattenedArea snapshotDateTimeArea = rawDataContainer.getSnapshotDateTimeArea();
		//snapshotDateTimeArea.setPixelArea(extractFrameAsImage("snapshotDateTime", rawDataContainer.getSnapshotDateTimeFC(), genPngDir, image));
		snapshotDateTimeArea.setPixelArea(BufferedImageHelper.extractPixelsFromFrame(rawDataContainer.getSnapshotDateTimeFC(), image));
		snapshotDateTimeArea.setXLength(frameCoords.getRight() - frameCoords.getLeft());
		snapshotDateTimeArea.setYLength(frameCoords.getBottom() - frameCoords.getTop());
		int[] scannedVertically = BufferedImageHelper.scanVerticallyRemappingToMonochromaticComparingToTopLeftPixel(snapshotDateTimeArea);
		String detectedText = BufferedImageHelper.detectTrimmedCharsAndRun(scannedVertically, snapshotDateTimeArea, Map.of(), new FontSize17ReportingUnknownTrimmedShapePredicate());
		TEXT_DETECT.info("extractSnapshotDateTimeAreaInDataContainer: detectedText: [{}]", detectedText);
		snapshotDateTimeArea.setExtractedText(detectedText);
		/*
		String[] splitted = detectedText.split(" ");
		if (splitted.length == 4) {
			LocalTime localTime = LocalTime.parse(splitted[0], DateTimeFormatter.ofPattern("HH:mm"));
			Integer day = Integer.parseInt(splitted[2]);
			Integer month = MonthPlMapping.MAC_MMM_TO_INT.get(splitted[3]);
			LocalDateTime snapshotDateTime = LocalDateTime.of(defaultYearForNewFilename, month, day, localTime.getHour(), localTime.getMinute());
			rawDataContainer.setDateTimePartForPNGFileRenamingMode(DateTimeFormatter.ofPattern("yyyyMMdd").format(snapshotDateTime) + "T" + DateTimeFormatter.ofPattern("HHmmss").format(snapshotDateTime));
		}*/
		LocalDateTime metadataDateTimeOriginal = MetadataPngFileHelper.extractDateTimeOriginal(rawDataContainer.getExtractedMetadataMap());
		if (metadataDateTimeOriginal != null) {
			rawDataContainer.setDateTimePartForPNGFileRenamingMode(DateTimeFormatter.ofPattern("yyyyMMdd").format(metadataDateTimeOriginal) + "T" + DateTimeFormatter.ofPattern("HHmmss").format(metadataDateTimeOriginal));
		}
	}

	private static void determineIfIsChartMarker(CmcRawDataContainer rawDataContainer, BufferedImage image) throws IOException {
		FrameCoords frameCoords = rawDataContainer.getFrameCoordsProvider().getFrameCoords(FrameCoordsNames.CHART_MARKER);
		rawDataContainer.setChartMarkerFC(frameCoords);
		TextPixelFlattenedArea chartMarkerArea = rawDataContainer.getChartMarkerArea();
		chartMarkerArea.setPixelArea(BufferedImageHelper.extractPixelsFromFrame(rawDataContainer.getChartMarkerFC(), image));
		chartMarkerArea.setXLength(frameCoords.getRight() - frameCoords.getLeft());
		chartMarkerArea.setYLength(frameCoords.getBottom() - frameCoords.getTop());
		int[] scannedVertically = BufferedImageHelper.scanVerticallyRemappingToMonochromaticComparingToTopLeftPixel(chartMarkerArea);
		if (rawDataContainer.isUiVersion01() || rawDataContainer.isUiVersion02()) {
			// szukamy tekstu "G...we"
			String detectedText = BufferedImageHelper.detectTrimmedCharsAndRun(scannedVertically, chartMarkerArea, ColorReplacementHelper.NO_REPLACEMENTS, new FontSize30ReportingUnknownTrimmedShapePredicate());
			TEXT_DETECT.info("determineIfIsChartMarker {V01,V02}: detectedText: [{}]", detectedText);
			String trimmedText = detectedText.trim();
			TEXT_DETECT.info("determineIfIsChartMarker {V01,V02}: trimmedText: [{}]", trimmedText);
			chartMarkerArea.setExtractedText(trimmedText);
			rawDataContainer.setChart(trimmedText.equals(UI_VERSION_01_02_CHART_TEXT));
			return;
		}
		if (rawDataContainer.isUiVersion03()) {
			// szukamy tekstu "Gotowe"
			String detectedText = BufferedImageHelper.detectTrimmedCharsAndRun(scannedVertically, chartMarkerArea, ColorReplacementHelper.NO_REPLACEMENTS, new FontSize26ReportingUnknownTrimmedShapePredicate());
			TEXT_DETECT.info("determineIfIsChartMarker {V03}: detectedText: [{}]", detectedText);
			String trimmedText = detectedText.trim();
			TEXT_DETECT.info("determineIfIsChartMarker {V03}: trimmedText: [{}]", trimmedText);
			chartMarkerArea.setExtractedText(trimmedText);
			rawDataContainer.setChart(trimmedText.equals(UI_VERSION_03_CHART_TEXT));
			return;
		}
		if (rawDataContainer.isUiVersion04() || rawDataContainer.isUiVersion05()) {
			try {
				String detectedText = BufferedImageHelper.detectTrimmedCharsAndRun(scannedVertically, chartMarkerArea, Map.of(), new MarkerReportingUnknownTrimmedShapePredicate());
				TEXT_DETECT.info("determineIfIsChartMarker {V04,V05}: detectedText: [{}] - when searching for symbol X", detectedText);
				rawDataContainer.setChart(detectedText.equals(MarkerCharacter.CHART_X));
			} catch (RuntimeException e) {
				rawDataContainer.setChart(false);
			}
		}
	}

	private static void determineIfIsAppNotChartMarker(CmcRawDataContainer rawDataContainer, BufferedImage image) throws IOException {
		FrameCoords frameCoords = rawDataContainer.getFrameCoordsProvider().getFrameCoords(FrameCoordsNames.APP_NOT_CHART_MARKER);
		rawDataContainer.setAppNotChartMarkerFC(frameCoords);
		TextPixelFlattenedArea notChartMarkerArea = rawDataContainer.getAppNotChartMarkerArea();
		notChartMarkerArea.setPixelArea(BufferedImageHelper.extractPixelsFromFrame(rawDataContainer.getAppNotChartMarkerFC(), image));
		notChartMarkerArea.setXLength(frameCoords.getRight() - frameCoords.getLeft());
		notChartMarkerArea.setYLength(frameCoords.getBottom() - frameCoords.getTop());
		int[] scannedVertically = BufferedImageHelper.scanVerticallyRemappingToMonochromaticComparingToTopLeftPixel(notChartMarkerArea);
		try {
			String detectedText = BufferedImageHelper.detectTrimmedCharsAndRun(scannedVertically, notChartMarkerArea, Map.of(), new MarkerReportingUnknownTrimmedShapePredicate());
			TEXT_DETECT.info("determineIfIsAppNotChartMarker: detectedText: [{}]", detectedText);
			rawDataContainer.setAppNotChart(detectedText.equals(MarkerCharacter.APP_NOT_CHART));
		} catch (RuntimeException e) {
			rawDataContainer.setAppNotChart(false);
		}
	}

	private static void extractValorNameAreaInDataContainer(CmcRawDataContainer rawDataContainer, BufferedImage image) throws IOException {
		FrameCoords frameCoords = rawDataContainer.getFrameCoordsProvider().getFrameCoords(FrameCoordsNames.VALOR_NAME);
		rawDataContainer.setValorNameFC(frameCoords);
		TextPixelFlattenedArea valorNameArea = rawDataContainer.getValorNameArea();
		valorNameArea.setPixelArea(BufferedImageHelper.extractPixelsFromFrame(rawDataContainer.getValorNameFC(), image));
		valorNameArea.setXLength(frameCoords.getRight() - frameCoords.getLeft());
		valorNameArea.setYLength(frameCoords.getBottom() - frameCoords.getTop());
		int[] scannedVertically = BufferedImageHelper.scanVerticallyRemappingToMonochromaticComparingToTopLeftPixel(valorNameArea);
		String detectedText = BufferedImageHelper.detectTrimmedCharsAndRun(scannedVertically, valorNameArea, ColorReplacementHelper.NO_REPLACEMENTS, new FontSize27ReportingUnknownTrimmedShapePredicate());
		TEXT_DETECT.info("extractValorNameAreaInDataContainer: detectedText: [{}]", detectedText);
		String trimmedText = detectedText.trim();
		TEXT_DETECT.info("extractValorNameAreaInDataContainer: trimmedText: [{}]", trimmedText);
		valorNameArea.setExtractedText(trimmedText);
	}

	private static void determineIfIsNarrowToolboxMarker(CmcRawDataContainer rawDataContainer, BufferedImage image) throws IOException {
		FrameCoords frameCoords = rawDataContainer.getFrameCoordsProvider().getFrameCoords(FrameCoordsNames.NARROW_TOOLBOX_MARKER);
		rawDataContainer.setToolboxMarkerFC(frameCoords);
		TextPixelFlattenedArea toolboxMarkerArea = rawDataContainer.getToolboxMarkerArea();
		int[] pixelArea = BufferedImageHelper.extractPixelsFromFrame(rawDataContainer.getToolboxMarkerFC(), image);
		toolboxMarkerArea.setPixelArea(BufferedImageHelper.recolorAllWithMap(ColorReplacementHelper.BARELY_BLACK_DEVIATIONS, pixelArea));
		toolboxMarkerArea.setXLength(frameCoords.getRight() - frameCoords.getLeft());
		toolboxMarkerArea.setYLength(frameCoords.getBottom() - frameCoords.getTop());
		int[] scannedVertically = BufferedImageHelper.scanVerticallyRemappingToMonochromaticComparingToTopLeftPixel(toolboxMarkerArea);
		try {
			String detectedText = BufferedImageHelper.detectTrimmedCharsAndRun(scannedVertically, toolboxMarkerArea, ColorReplacementHelper.NO_REPLACEMENTS, new MarkerReportingUnknownTrimmedShapePredicate());
			TEXT_DETECT.info("determineIfIsNarrowToolboxMarker: detectedText: [{}]", detectedText);
			rawDataContainer.setToolboxFlag(detectedText.equals(MarkerCharacter.TOOLBOX));
		} catch (RuntimeException e) {
			rawDataContainer.setToolboxFlag(false);
		}
	}

	private static void determineIfIsWideToolboxMarker(CmcRawDataContainer rawDataContainer, BufferedImage image) throws IOException {
		FrameCoords frameCoords = rawDataContainer.getFrameCoordsProvider().getFrameCoords(FrameCoordsNames.WIDE_TOOLBOX_MARKER);
		rawDataContainer.setToolboxMarkerFC(frameCoords);
		TextPixelFlattenedArea toolboxMarkerArea = rawDataContainer.getToolboxMarkerArea();
		int[] pixelArea = BufferedImageHelper.extractPixelsFromFrame(rawDataContainer.getToolboxMarkerFC(), image);
		toolboxMarkerArea.setPixelArea(BufferedImageHelper.recolorAllWithMap(ColorReplacementHelper.BARELY_BLACK_DEVIATIONS, pixelArea));
		toolboxMarkerArea.setXLength(frameCoords.getRight() - frameCoords.getLeft());
		toolboxMarkerArea.setYLength(frameCoords.getBottom() - frameCoords.getTop());
		int[] scannedVertically = BufferedImageHelper.scanVerticallyRemappingToMonochromaticComparingToTopLeftPixel(toolboxMarkerArea);
		try {
			String detectedText = BufferedImageHelper.detectTrimmedCharsAndRun(scannedVertically, toolboxMarkerArea, ColorReplacementHelper.NO_REPLACEMENTS, new MarkerReportingUnknownTrimmedShapePredicate());
			TEXT_DETECT.info("determineIfIsWideToolboxMarker: detectedText: [{}]", detectedText);
			rawDataContainer.setToolboxFlag(detectedText.equals(MarkerCharacter.TOOLBOX));
		} catch (RuntimeException e) {
			rawDataContainer.setToolboxFlag(false);
		}
	}

	private static void extractIntervalLine1AreaInDataContainer(CmcRawDataContainer rawDataContainer, BufferedImage image) throws IOException {
		FrameCoords frameCoords = rawDataContainer.getFrameCoordsProvider().getFrameCoords(FrameCoordsNames.INTERVAL_LINE_1);
		rawDataContainer.setIntervalLine1FC(frameCoords);
		TextPixelFlattenedArea intervalLine1Area = rawDataContainer.getIntervalLine1Area();
		int[] pixelArea = BufferedImageHelper.extractPixelsFromFrame(rawDataContainer.getIntervalLine1FC(), image);
		intervalLine1Area.setPixelArea(BufferedImageHelper.recolorAllWithMap(ColorReplacementHelper.BARELY_BLACK_DEVIATIONS, pixelArea));
		intervalLine1Area.setXLength(frameCoords.getRight() - frameCoords.getLeft());
		intervalLine1Area.setYLength(frameCoords.getBottom() - frameCoords.getTop());
		int[] scannedVertically = BufferedImageHelper.scanVerticallyRemappingToMonochromaticComparingToTopLeftPixel(intervalLine1Area);
		String detectedText = BufferedImageHelper.detectTrimmedCharsAndRun(scannedVertically, intervalLine1Area, ColorReplacementHelper.NO_REPLACEMENTS, new FontSize22ReportingUnknownTrimmedShapePredicate());
		TEXT_DETECT.info("extractIntervalLine1AreaInDataContainer: detectedText: [{}]", detectedText);
		String trimmedText = detectedText.trim();
		TEXT_DETECT.info("extractIntervalLine1AreaInDataContainer: trimmedText: [{}]", trimmedText);
		intervalLine1Area.setExtractedText(trimmedText);
	}

	private static void extractIntervalLine2AreaInDataContainer(CmcRawDataContainer rawDataContainer, BufferedImage image) throws IOException {
		FrameCoords frameCoords = rawDataContainer.getFrameCoordsProvider().getFrameCoords(FrameCoordsNames.INTERVAL_LINE_2);
		rawDataContainer.setIntervalLine2FC(frameCoords);
		TextPixelFlattenedArea intervalLine2Area = rawDataContainer.getIntervalLine2Area();
		int[] pixelArea = BufferedImageHelper.extractPixelsFromFrame(rawDataContainer.getIntervalLine2FC(), image);
		intervalLine2Area.setPixelArea(BufferedImageHelper.recolorAllWithMap(ColorReplacementHelper.BARELY_BLACK_DEVIATIONS, pixelArea));
		intervalLine2Area.setXLength(frameCoords.getRight() - frameCoords.getLeft());
		intervalLine2Area.setYLength(frameCoords.getBottom() - frameCoords.getTop());
		int[] scannedVertically = BufferedImageHelper.scanVerticallyRemappingToMonochromaticComparingToTopLeftPixel(intervalLine2Area);
		String detectedText = BufferedImageHelper.detectTrimmedCharsAndRun(scannedVertically, intervalLine2Area, ColorReplacementHelper.NO_REPLACEMENTS, new FontSize16ReportingUnknownTrimmedShapePredicate());
		TEXT_DETECT.info("extractIntervalLine2AreaInDataContainer: detectedText: [{}]", detectedText);
		String trimmedText = detectedText.trim();
		TEXT_DETECT.info("extractIntervalLine2AreaInDataContainer: trimmedText: [{}]", trimmedText);
		intervalLine2Area.setExtractedText(trimmedText);
	}

	private static void extractIntervalOptionsAreaInDataContainer(CmcRawDataContainer rawDataContainer, BufferedImage image) throws IOException {
		FrameCoords frameCoords = rawDataContainer.getFrameCoordsProvider().getFrameCoords(FrameCoordsNames.INTERVAL_OPTIONS);
		rawDataContainer.setIntervalOptionsFC(frameCoords);
		TextPixelFlattenedArea intervalOptionsArea = rawDataContainer.getIntervalOptionsArea();
		intervalOptionsArea.setPixelArea(BufferedImageHelper.extractPixelsFromFrame(rawDataContainer.getIntervalOptionsFC(), image));
		intervalOptionsArea.setXLength(frameCoords.getRight() - frameCoords.getLeft());
		intervalOptionsArea.setYLength(frameCoords.getBottom() - frameCoords.getTop());
		int[] scannedVertically = BufferedImageHelper.scanVerticallyRemappingToMonochromaticComparingToTopLeftPixel(intervalOptionsArea);
		String detectedText = BufferedImageHelper.detectTrimmedCharsAndRun(scannedVertically, intervalOptionsArea, ColorReplacementHelper.INTERVAL_OPTIONS, new FontSize20ReportingUnknownTrimmedShapePredicate());
		TEXT_DETECT.info("extractIntervalOptionsAreaInDataContainer: detectedText: [{}]", detectedText);
		String trimmedText = detectedText.trim();
		TEXT_DETECT.info("extractIntervalOptionsAreaInDataContainer: trimmedText: [{}]", trimmedText);
		intervalOptionsArea.setExtractedText(trimmedText);
	}

	private static void extractInterval(CmcRawDataContainer rawDataContainer) {
		String intervalText = null;
		if (rawDataContainer.isToolboxFlag()) {
			String rawIntevalLine1 = rawDataContainer.getIntervalLine1Area().getExtractedText();
			log.info("extractInterval: rawIntevalLine1: {}", rawIntevalLine1);
			String rawIntevalLine2 = rawDataContainer.getIntervalLine2Area().getExtractedText();
			log.info("extractInterval: rawIntevalLine2: {}", rawIntevalLine2);

			if (rawIntevalLine1 != null && rawIntevalLine2 != null) {
				String mappedIntervalLine1 = IntervalHelper.LENGTHS_MAP.get(rawIntevalLine1);
				if (mappedIntervalLine1 == null) {
					throw new IntervalExtractException("Unknown interval line 1 text: " + rawIntevalLine1);
				}
				String mappedIntervalLine2 = IntervalHelper.UNITS_MAP.get(rawIntevalLine2);
				if (mappedIntervalLine2 == null) {
					throw new IntervalExtractException("Unknown interval line 2 text: " + rawIntevalLine2);
				}
				intervalText = mappedIntervalLine1 + mappedIntervalLine2;
			}
		} else {
			String rawIntervalOptions = rawDataContainer.getIntervalOptionsArea().getExtractedText();
			log.info("extractInterval: rawIntervalOptions: {}", rawIntervalOptions);
			intervalText = rawIntervalOptions;
		}
		if (intervalText == null) {
			throw new IntervalExtractException("Interval text cannot be null after processing");
		}
		Interval interval = Interval.getIntervalByName(intervalText);
		if (interval == null) {
			throw new IntervalExtractException("Unknown interval: " + intervalText);
		}
		rawDataContainer.setInterval(interval);
	}

	private static void prepareChartSnapshotDateTimeBasedFileNameForPNGFileRenamingMode(CmcRawDataContainer rawDataContainer) {
		String datePart = rawDataContainer.getDateTimePartForPNGFileRenamingMode();
		String rawValorNameText = rawDataContainer.getValorNameArea().getExtractedText();

		if (rawValorNameText != null) {
			String mappedValorNameText = ValorNameHelper.VALOR_NAME_MAP.get(rawValorNameText);
			if (mappedValorNameText == null) {
				throw new RuntimeException("Unknown valor name text: " + rawValorNameText);
			}

			String transferOrdinalNumber = rawDataContainer.getSourceFileName().substring(0, 3);
			String snapshotOrdinalNumber = rawDataContainer.getSourceFileName().substring(4, 8);
			String intervalFileNameComponent = rawDataContainer.getInterval().getFileNameComponent();
			String uiVersion = rawDataContainer.getUiVersion().toString();
			String toolboxFlagString = rawDataContainer.isToolboxFlag() ? "T" : "t";
			String narrowFlagString = rawDataContainer.isNarrowFlag() ? "N" : "n";
			String wideFlagString = rawDataContainer.isWideFlag() ? "W" : "w";
			String flagsString = toolboxFlagString + narrowFlagString + wideFlagString;
			String newValue = String.format("%s_b%s_v%s_%s_%s_%s_%s.png", mappedValorNameText, intervalFileNameComponent, uiVersion, datePart, transferOrdinalNumber, snapshotOrdinalNumber, flagsString);
			rawDataContainer.setSnapshotDateTimeBasedFileNameForPNGFileRenamingMode(newValue);
		}
	}

	private static void prepareAppNotChartSnapshotDateTimeBasedFileNameForPNGFileRenamingMode(CmcRawDataContainer rawDataContainer) {
		String transferOrdinalNumber = rawDataContainer.getSourceFileName().substring(0, 3);
		String snapshotOrdinalNumber = rawDataContainer.getSourceFileName().substring(4, 8);
		String uiVersion = rawDataContainer.getUiVersion().toString();
		String proposedNewName = String.format("appnc_v%s_%s_%s_%s.png", uiVersion, rawDataContainer.getDateTimePartForPNGFileRenamingMode(), transferOrdinalNumber, snapshotOrdinalNumber);
		rawDataContainer.setSnapshotDateTimeBasedFileNameForPNGFileRenamingMode(proposedNewName);
	}

	private static void prepareNotAppSnapshotDateTimeBasedFileNameForPNGFileRenamingMode(CmcRawDataContainer rawDataContainer) {
		String transferOrdinalNumber = rawDataContainer.getSourceFileName().substring(0, 3);
		String snapshotOrdinalNumber = rawDataContainer.getSourceFileName().substring(4, 8);
		String uiVersion = rawDataContainer.getUiVersion().toString();
		String proposedNewName = String.format("na_v%s_%s_%s_%s.png", uiVersion, rawDataContainer.getDateTimePartForPNGFileRenamingMode(), transferOrdinalNumber, snapshotOrdinalNumber);
		rawDataContainer.setSnapshotDateTimeBasedFileNameForPNGFileRenamingMode(proposedNewName);
	}

	private static Integer getIntegerFromString(String value) {
		try {
			return Integer.parseInt(value);
		} catch (NumberFormatException e) {
			log.error("Failed to parse integer from string: {}", value, e);
			return null;
		}
	}
}
