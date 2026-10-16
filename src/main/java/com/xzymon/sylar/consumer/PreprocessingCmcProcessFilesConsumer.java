package com.xzymon.sylar.consumer;

import com.xzymon.sylar.constants.CmcProcessingMaiorPhase;
import com.xzymon.sylar.helper.ExtractedTagObject;
import com.xzymon.sylar.helper.MetadataPngFileHelper;
import com.xzymon.sylar.helper.PathsDto;
import com.xzymon.sylar.model.CmcRawDataContainer;
import com.xzymon.sylar.model.CsvOutput;
import com.xzymon.sylar.service.RenameBufferedImageCmcProcessingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

import static com.xzymon.sylar.config.SylarLogs.PHASE;

@Component
@Slf4j
public class PreprocessingCmcProcessFilesConsumer implements ProcessFilesConsumer {

	private final RenameBufferedImageCmcProcessingService imageProcessingService;

	public PreprocessingCmcProcessFilesConsumer(RenameBufferedImageCmcProcessingService imageProcessingService) {
		this.imageProcessingService = imageProcessingService;
	}

	@Override
	public void accept(PathsDto pathsDto) {
		try {
			log.info(String.format("Processing file: %1$s", pathsDto.getPathToInputFile().getFileName().toString()));
			CmcRawDataContainer rawDataContainer = processSingleFileForPath(pathsDto.getPathToInputFile());
			log.info(String.format("File %1$s processed.", pathsDto.getPathToInputFile().getFileName().toString()));
			String nameForMovedFile = rawDataContainer.getSourceFileName();
			if (imageProcessingService.hasActivatedMaiorPhase(CmcProcessingMaiorPhase.RENAME_PNG)) {
				//FIXME: bieda-kod - to nie powinno być w tym miejscu, logika powinna być raczej w serwisie
				PHASE.info("----> CmcProcessingMaiorPhase.RENAME_PNG");
				nameForMovedFile = rawDataContainer.getSnapshotDateTimeBasedFileNameForPNGFileRenamingMode();
			}
			moveFile(pathsDto.getPathToInputFile(), pathsDto.getProcDirectory(), nameForMovedFile);
			log.info(String.format("File %1$s moved to processed directory.", pathsDto.getPathToInputFile().getFileName().toString()));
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
