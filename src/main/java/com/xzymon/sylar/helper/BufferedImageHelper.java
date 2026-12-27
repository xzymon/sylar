package com.xzymon.sylar.helper;

import com.xzymon.sylar.model.FrameCoords;
import com.xzymon.sylar.model.PixelShapeContainer;
import com.xzymon.sylar.model.TextPixelFlattenedArea;
import com.xzymon.sylar.predicate.DetectedTrimmedShapePredicate;
import com.xzymon.sylar.predicate.PrintTrimmedMonoShapePredicate;
import lombok.extern.slf4j.Slf4j;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Map;

import static com.xzymon.sylar.config.SylarLogs.IMAGE_PIXELS;

@Slf4j
public class BufferedImageHelper {

	public static int getPixel(int x, int y, BufferedImage image) {
		return image.getRGB(x, y);
	}

	public static int[] extractPixelsFromFrame(FrameCoords frameCoords, BufferedImage image) throws IOException {
		BufferedImage subimage = image.getSubimage(frameCoords.getLeft(), frameCoords.getTop(), frameCoords.getRight() - frameCoords.getLeft(), frameCoords.getBottom() - frameCoords.getTop());
		return subimage.getRGB(0, 0, subimage.getWidth(), subimage.getHeight(), null, 0, subimage.getWidth());
	}

	public static int[] scanVerticallyRemappingToMonochromaticComparingToTopLeftPixel(TextPixelFlattenedArea tpfArea) {
		return scanVerticallyRemappingToMonochromaticComparingToTopLeftPixel(tpfArea.getPixelArea(), tpfArea.getXLength(), tpfArea.getYLength());
	}

	/**
	 * Scans a 2D pixel array vertically and remaps the data to a monochromatic representation,
	 * comparing each pixel's value to the top-left pixel value. The result is an array where
	 * each element represents the count of differing pixels in each column.
	 *
	 * @param pixelArray an array of pixel values representing a 2D image in row-major order
	 * @param arrWidth the width of the 2D pixel grid
	 * @param arrHeight the height of the 2D pixel grid
	 * @return an integer array representing the count of pixels in each column that differ
	 *         from the top-left pixel value
	 */
	private static int[] scanVerticallyRemappingToMonochromaticComparingToTopLeftPixel(int[] pixelArray, int arrWidth, int arrHeight) {
		int result[] = new int[arrWidth];
		int topLeftColor = pixelArray[0];
		for (int i = 0; i < arrHeight; i++) {
			for (int j = 0; j < arrWidth; j++) {
				if (pixelArray[i*arrWidth + j] != topLeftColor) {
					result[j]++;
				}
			}
		}
		return result;
	}

	public static String detectTrimmedCharsAndRun(int[] scannedVertically, TextPixelFlattenedArea tpfArea, Map<Integer, Integer> colorsReplacementMap, DetectedTrimmedShapePredicate predicate) {
		IMAGE_PIXELS.info("detectTrimmedCharsAndRun: [{}]; [{}x{}] with {}", scannedVertically.length, tpfArea.getXLength(), tpfArea.getYLength(), predicate.getClass());
		return detectTrimmedCharsAndRun(scannedVertically, tpfArea.getPixelArea(), tpfArea.getXLength(), tpfArea.getYLength(), colorsReplacementMap,  predicate);
	}

	// jak sama nazwa wskazuje - ta metoda maksymalnie przycina (horyzontalnie) tablicę - a potem zbiera znaki
	private static String detectTrimmedCharsAndRun(int[] scannedVertically, int[] pixelArray, int arrWidth, int arrHeight, Map<Integer, Integer> colorsReplacementMap, DetectedTrimmedShapePredicate predicate) {
		boolean detected = false;
		int startPointer = 0;
		int charactersCount = 0;
		int gapWhiteSpaceInsertMinLen = 5;
		int gapLength = 0;
		StringBuilder sharedSB = new StringBuilder();
		for (int i = 0; i < scannedVertically.length; i++) {
			if (!detected) {
				if (scannedVertically[i] > 0) {
					if (gapLength >= gapWhiteSpaceInsertMinLen && sharedSB.length() > 0) {
						log.info("Injecting whitespace " + sharedSB);
						sharedSB.append(" ");
					}
					startPointer = i;
					detected = true;
					gapLength = 0;
				} else {
					gapLength++;
				}
				continue;
			}
			if (detected && scannedVertically[i] == 0) {
				charactersCount++;
				detected = false;
				//printArea(new PixelSubarea(startPointer, i-startPointer, pixelArray, arrWidth, arrHeight, "Character " + charactersCount));

				boolean predicateResult = predicate.test(new PixelShapeContainer(startPointer, i-startPointer, pixelArray, arrWidth, arrHeight, "Character " + charactersCount, sharedSB, colorsReplacementMap));
				if (!predicateResult) {
					throw new RuntimeException("While processing detected trimmed character " + charactersCount + " at " + startPointer + " to " + (i-startPointer));
				}
				continue;
			}
			if (detected && i ==  scannedVertically.length - 1) {
				charactersCount++;
				detected = false;
				//new PrintTrimmedMonoShapePredicate().test(new PixelShapeContainer(startPointer, i-startPointer+1, pixelArray, arrWidth, arrHeight, "Character " + charactersCount, sharedSB, colorsReplacementMap));
				boolean predicateResult = predicate.test(new PixelShapeContainer(startPointer, i-startPointer+1, pixelArray, arrWidth, arrHeight, "Character " + charactersCount, sharedSB, colorsReplacementMap));
				if (!predicateResult) {
					throw new RuntimeException("While processing detected trimmed character " + charactersCount + " at " + startPointer + " to " + (i-startPointer+1));
				}
			}
		}
		if (sharedSB.length() > 0) {
			log.info("Detected shared string in brackets: [" + sharedSB + "]");
		}
		return sharedSB.toString();
	}

	public static int[] recolorAllWithMap(Map<Integer, Integer> recolorMap, int[] pixelArea) {
		int[] recoloredArray = new int[pixelArea.length];
		System.arraycopy(pixelArea, 0, recoloredArray, 0, pixelArea.length);
		for (Map.Entry<Integer, Integer> entry : recolorMap.entrySet()) {
			int colorToReplace = entry.getKey();
			int colorToReplaceWith = entry.getValue();
			for (int i = 0; i < recoloredArray.length; i++) {
				if (recoloredArray[i] == colorToReplace) {
					recoloredArray[i] = colorToReplaceWith;
				}
			}
		}
		return recoloredArray;
	}
}
