package com.xzymon.sylar.consumer;

import com.xzymon.sylar.helper.ExtractedTagObject;
import com.xzymon.sylar.helper.MetadataPngFileHelper;
import com.xzymon.sylar.helper.PathsDto;
import com.xzymon.sylar.model.CmcRawDataContainer;
import com.xzymon.sylar.model.CsvOutput;
import com.xzymon.sylar.service.ExtractCandlesBufferedImageCmcProcessingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

@Component
@Slf4j
public class ExtractChartAsFragmentCsvCmcProcessFilesConsumer implements ProcessFilesConsumer {

	private final ExtractCandlesBufferedImageCmcProcessingService imageProcessingService;

	public ExtractChartAsFragmentCsvCmcProcessFilesConsumer(ExtractCandlesBufferedImageCmcProcessingService imageProcessingService) {
		this.imageProcessingService = imageProcessingService;
	}

	@Override
	public void accept(PathsDto pathsDto) {
		try {
			log.info(String.format("Processing file: %1$s", pathsDto.getPathToInputFile().getFileName().toString()));
			CmcRawDataContainer rawDataContainer = processSingleFileForPath(pathsDto.getPathToInputFile());
			log.info(String.format("File %1$s processed.", pathsDto.getPathToInputFile().getFileName().toString()));
			//String nameForMovedFile = rawDataContainer.getSourceFileName();
			CsvOutput csvOutput = imageProcessingService.toCsvOutput(rawDataContainer);
			storeInCsvFile(pathsDto.getOutDirectory(), csvOutput);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	private CmcRawDataContainer processSingleFileForPath(Path inputPath) throws IOException {
		log.info("Processing file: " + inputPath.toString());
		File file = new File(inputPath.toString());
		Map<String, ExtractedTagObject> extractedMetadataMap = MetadataPngFileHelper.extract(file);
		BufferedImage image = ImageIO.read(file);
		return imageProcessingService.extractRawDataFromImage(image, extractedMetadataMap, inputPath);
	}
}
