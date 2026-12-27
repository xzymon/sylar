package com.xzymon.sylar.service;

import com.xzymon.sylar.helper.ExtractedTagObject;
import com.xzymon.sylar.model.CmcRawDataContainer;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

public interface BufferedImageCmcProcessingService {
	CmcRawDataContainer extractRawDataFromImage(BufferedImage image, Map<String, ExtractedTagObject> metadataMap, Path inputPath) throws IOException;
}
