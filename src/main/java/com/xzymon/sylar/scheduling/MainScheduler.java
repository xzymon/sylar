package com.xzymon.sylar.scheduling;

import com.xzymon.sylar.constants.marker.MarkerHeight43Character;
import com.xzymon.sylar.consumer.*;
import com.xzymon.sylar.helper.PathsDto;
import com.xzymon.sylar.helper.PrintHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Configuration
@Slf4j
public class MainScheduler {

	private static final String DIR_STQ_IN = "loading.directory.stq.in";
	private static final String DIR_STQ_PROC = "loading.directory.stq.processed";
	private static final String DIR_STQ_GEN = "generatedCSV.directory.stq.out";

	private static final String DIR_CMC_IN_RAW = "dir.cmc.in.raw";
	private static final String DIR_CMC_IN_EXTRACT = "dir.cmc.in.extract";
	private static final String DIR_CMC_IN_FRAGMENTED = "dir.cmc.in.fragment";

	private static final String DIR_CMC_OUT_RENAMED = "dir.cmc.out.renamed";
	private static final String DIR_CMC_OUT_EXTRACTED = "dir.cmc.out.extracted";
	private static final String DIR_CMC_OUT_MERGED = "dir.cmc.out.merged";

	private static final String DIR_CMC_PROC_RENAMING = "dir.cmc.proc.renaming";
	private static final String DIR_CMC_PROC_EXTRACTING = "dir.cmc.proc.extracting";
	private static final String DIR_CMC_PROC_MERGING = "dir.cmc.proc.merging";

	@Value("${loading.directory.stq.in}")
	private String loadingDirectoryStqIn;

	@Value("${loading.directory.stq.processed}")
	private String loadingDirectoryStqProcessed;

	@Value("${generatedCSV.directory.stq.out}")
	private String stqGeneratedCsvDirectory;

	@Value("${dir.cmc.in.raw}")
	private String cmcInRawDirectory;

	@Value("${dir.cmc.out.renamed}")
	private String cmcOutRenamedDirectory;

	@Value("${dir.cmc.proc.renaming}")
	private String cmcProcRenamingDirectory;

	@Value("${dir.cmc.in.extract}")
	private String cmcInExtractDirectory;

	@Value("${dir.cmc.out.extracted}")
	private String cmcOutExtractedDirectory;

	@Value("${dir.cmc.proc.extracting}")
	private String cmcProcExtractingDirectory;

	@Value("${dir.cmc.in.fragment}")
	private String cmcInFragmentedDirectory;

	@Value("${dir.cmc.out.merged}")
	private String cmcOutMergedDirectory;

	@Value("${dir.cmc.proc.merging}")
	private String cmcProcMergingDirectory;

	@Value("${mainScheduler.enabled}")
	private boolean mainSchedulerEnabled;

	private static final SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");

	private StqProcessFilesConsumer stqProcessFilesConsumer;
	private PreprocessingCmcProcessFilesConsumer preprocessingCmcProcessFilesConsumer;
	private ExtractChartAsFragmentCsvCmcProcessFilesConsumer extractChartAsFragmentCsvCmcProcessFilesConsumer;
	private MergeCsvsFilesForDayCmcProcessFilesConsumer mergeCsvsFilesForDayCmcProcessFilesConsumer;

	public MainScheduler(StqProcessFilesConsumer stqProcessFilesConsumer,
						 PreprocessingCmcProcessFilesConsumer preprocessingCmcProcessFilesConsumer,
						 ExtractChartAsFragmentCsvCmcProcessFilesConsumer extractChartAsFragmentCsvCmcProcessFilesConsumer,
						 MergeCsvsFilesForDayCmcProcessFilesConsumer mergeCsvsFilesForDayCmcProcessFilesConsumer) {
		this.stqProcessFilesConsumer = stqProcessFilesConsumer;
		this.preprocessingCmcProcessFilesConsumer = preprocessingCmcProcessFilesConsumer;
		this.extractChartAsFragmentCsvCmcProcessFilesConsumer = extractChartAsFragmentCsvCmcProcessFilesConsumer;
		this.mergeCsvsFilesForDayCmcProcessFilesConsumer = mergeCsvsFilesForDayCmcProcessFilesConsumer;
	}

	//@Scheduled(fixedRate = 60 * 1000)
	@Scheduled(cron = "0/15 * * * * *")
	public void invokeScheduledMethodAtFixedRate() {
		if (mainSchedulerEnabled) {
			log.info("The time is now {}", dateFormat.format(new Date()));
			processStqFiles();
			processPngRenameCmcFiles();
			//processDataExtractCmcFiles();
			//processCsvMergeCmcFiles();
		} else {
			testMode();
		}
	}

	private void testMode() {
		PrintHelper.printShapeHumanReadable(51, 43, MarkerHeight43Character.APP_NOT_CHART_MARKER_H43_W51_A);
	}

	private void processStqFiles() {
		checkDirectory(loadingDirectoryStqIn, DIR_STQ_IN);
		checkDirectory(loadingDirectoryStqProcessed, DIR_STQ_PROC);
		checkDirectory(stqGeneratedCsvDirectory, DIR_STQ_GEN);
		log.debug(loadingDirectoryStqIn);
		processFiles(loadingDirectoryStqIn, loadingDirectoryStqProcessed, stqGeneratedCsvDirectory, stqProcessFilesConsumer);
	}

	private void processPngRenameCmcFiles() {
		checkDirectory(cmcInRawDirectory, DIR_CMC_IN_RAW);
		checkDirectory(cmcProcRenamingDirectory, DIR_CMC_PROC_RENAMING);
		checkDirectory(cmcOutRenamedDirectory, DIR_CMC_OUT_RENAMED);
		log.debug(cmcInRawDirectory);
		processFiles(cmcInRawDirectory, cmcProcRenamingDirectory, cmcOutRenamedDirectory, preprocessingCmcProcessFilesConsumer);
	}

	private void processDataExtractCmcFiles() {
		checkDirectory(cmcInExtractDirectory, DIR_CMC_IN_EXTRACT);
		checkDirectory(cmcProcExtractingDirectory, DIR_CMC_PROC_EXTRACTING);
		checkDirectory(cmcOutExtractedDirectory, DIR_CMC_OUT_EXTRACTED);
		log.debug(cmcInExtractDirectory);
		processFiles(cmcInExtractDirectory, cmcProcExtractingDirectory, cmcOutExtractedDirectory, extractChartAsFragmentCsvCmcProcessFilesConsumer);
	}

	private void processCsvMergeCmcFiles() {
		checkDirectory(cmcInFragmentedDirectory, DIR_CMC_IN_FRAGMENTED);
		checkDirectory(cmcProcMergingDirectory, DIR_CMC_PROC_MERGING);
		checkDirectory(cmcOutMergedDirectory, DIR_CMC_OUT_MERGED);
		log.debug(cmcInFragmentedDirectory);
		processFiles(cmcInFragmentedDirectory, cmcProcMergingDirectory, cmcOutMergedDirectory, mergeCsvsFilesForDayCmcProcessFilesConsumer);
	}

	private void processFiles(String inDirectory,
							  String procDirectory,
							  String outDirectory,
							  ProcessFilesConsumer processFilesConsumer) {
		Path path = Paths.get(inDirectory);
		List<Path> pathsToFiles;
		try {
			pathsToFiles = Files.list(path)
					.filter(p -> !Files.isDirectory(p))
					.sorted()
					.collect(Collectors.toUnmodifiableList());
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
		if (!pathsToFiles.isEmpty()) {
			for (Path pathToFile : pathsToFiles) {
				processFilesConsumer.accept(new PathsDto(procDirectory, outDirectory, pathToFile));
			}
		} else {
			log.info("No files to process.");
		}
	}

	private void checkDirectory(String directoryPath, String propertyName) {
		String directoryPathWithHint = "Property " + propertyName + " problem. Should be Read-Write directory. Hint: ";
		Path path = Paths.get(directoryPath);
		if (!Files.exists(path)) {
			log.debug(directoryPathWithHint + "directory does not exist.");
			return;
		}
		if (!Files.isDirectory(path)) {
			log.debug(directoryPathWithHint + "is not a directory.");
			return;
		}
		if (!Files.isReadable(path)) {
			log.debug(directoryPathWithHint + "is not readable.");
			return;
		}
		if (!Files.isWritable(path)) {
			log.debug(directoryPathWithHint + "is not writable.");
			return;
		}
		try {
			Files.list(path)
					.filter(p -> !Files.isDirectory(p))
					.forEach(p -> log.trace(String.format("file: %1$s", p.getFileName().toString())));
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}
}
