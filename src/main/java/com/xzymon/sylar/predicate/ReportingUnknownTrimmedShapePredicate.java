package com.xzymon.sylar.predicate;

import com.xzymon.sylar.model.PixelShapeContainer;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Slf4j
public abstract class ReportingUnknownTrimmedShapePredicate extends PrintTrimmedMonoShapePredicate {

    @Override
    public boolean test(PixelShapeContainer pixelShapeContainer) {
        refineArea(pixelShapeContainer);
        return true;
    }

    private void refineArea(PixelShapeContainer pixelShapeContainer) {
        int offset = pixelShapeContainer.getOffset() ;
        int areaWidth = pixelShapeContainer.getAreaWidth();
        int[] pixelArray = pixelShapeContainer.getPixelArray();
        int arrWidth = pixelShapeContainer.getArrWidth();
        int arrHeight = pixelShapeContainer.getArrHeight();
        String message = pixelShapeContainer.getMessage();
        Map<Integer, Integer> replaceColorsMap = pixelShapeContainer.getReplaceColors();

        checkAndLogMessage(pixelShapeContainer, log);

        int[] backupOfPixelArray = new int[pixelArray.length];
        System.arraycopy(pixelArray, 0, backupOfPixelArray, 0, pixelArray.length);
        if (replaceColorsMap != null && !replaceColorsMap.isEmpty()) {
            for (Map.Entry<Integer, Integer> replaceColor : replaceColorsMap.entrySet()) {
                for (int i = 0; i < pixelArray.length; i++) {
                    if (pixelArray[i] == replaceColor.getKey()) {
                        pixelArray[i] = replaceColor.getValue();
                    }
                }
            }
        }
        if (hasAdvancedRecoloring()) {
            for (int i = 0; i < pixelArray.length; i++) {
                pixelArray[i] = performAdvancedRecoloring(pixelArray[i]);
            }
        }
        /**
         * ponieważ położenie shape (czyli utworzenie pixelShapeContainer) jest ustalane jeszcze zanim zostanie wykonane
         * przemapowywanie kolorów (bo pixelShapeContainer jest argumentem metody, a przemapowywanie jest już w metodzie)
         * w związku z tym może się okazać że shape zostanie "wygumkowany" w całości przy przemapowywaniu
         * w rezultacie czego mogą się pojawić dziwolągi (niewidzialne znaki) które będą wymagały dostarczenia w odpowiednim FontSizeXX
         * pomimo że będą tak naprawdę puste.
         * Cóż - takie koszty podążania przyjętym algorytmem - może on wymagać małego hackowania - ale nie jest to wielki problem.
         */
        int[] foregroundShape = getForegroundShape(areaWidth, arrHeight, offset, pixelArray, arrWidth);
        String foundShape = findShapeInFontOrRaise(foregroundShape, pixelShapeContainer);
        pixelShapeContainer.setPixelArray(backupOfPixelArray); //przywrócenie stanu sprzed modyfikacji z replaceColorsMap
        pixelShapeContainer.getExtractedText().append(foundShape);
    }

    private String findShapeInFontOrRaise(int[] foregroundShape, PixelShapeContainer pixelShapeContainer) {
        Map<int[], String> widthMap = getWidthsMap().get(pixelShapeContainer.getAreaWidth());
        if (widthMap == null) {
            throw new RuntimeException("Atypical trimmed shape found. There is no map for such width: " + pixelShapeContainer.getAreaWidth());
        }
        boolean matchWithinTolerance = false;
        String matchWithinToleranceChar = null;
        for (Map.Entry<int[], String> consideredChar : widthMap.entrySet() ) {
            if (consideredChar.getKey().length == foregroundShape.length) {
                int compliantEntirely = foregroundShape.length;
                int compliantWithinTolerance = (int) (foregroundShape.length * getToleranceThresholdPercent());
                int maxToleranceDifference = compliantEntirely - compliantWithinTolerance;
                int toleranceDifference = 0;
                for (int i = 0; i < consideredChar.getKey().length; i++) {
                    if (consideredChar.getKey()[i] != translateToMonoBinaryPixel(foregroundShape[i], foregroundShape[0])) {
                        toleranceDifference++;
                    }
                    if (toleranceDifference > maxToleranceDifference) {
                        break;
                    }
                }
                if (toleranceDifference == 0) {
                    log.debug("Exact match - Found char {} with width {}", consideredChar.getValue(), pixelShapeContainer.getAreaWidth());
                    return consideredChar.getValue();
                }
                if (toleranceDifference <= maxToleranceDifference) {
                    log.debug("Match within tolerance - Found char [{}] with width {}. toleranceDifference / compliantEntirely = {} / {}", consideredChar.getValue(), pixelShapeContainer.getAreaWidth(), toleranceDifference, foregroundShape.length);
                    log.debug("Matched char: {}", consideredChar.getValue());
                    log.debug("Will continue to find even better match...");
                    matchWithinTolerance = true;
                    matchWithinToleranceChar = consideredChar.getValue();
                }
            } else {
                log.debug("Shape length: {}, Considered char length: {}", foregroundShape.length, consideredChar.getKey().length);
                throw new RuntimeException("Atypical trimmed shape found. Shape length is not equal to considered char font width. Problem with shape - or with considered char? Considered char: " + consideredChar.getValue());
            }
        }
        if (matchWithinTolerance) {
            log.debug("No exact match. Found match within tolerance - Found char [{}] with width {}", matchWithinToleranceChar, pixelShapeContainer.getAreaWidth());
            return matchWithinToleranceChar;
        }
        log.error("No match found for shape {} with width {}", foregroundShape, pixelShapeContainer.getAreaWidth());
        printShapeHumanReadable(pixelShapeContainer.getAreaWidth(), pixelShapeContainer.getArrHeight(), foregroundShape);
        printShapeFlatenedMonoBinary(pixelShapeContainer.getAreaWidth(), pixelShapeContainer.getArrHeight(), foregroundShape);
        throw new RuntimeException("No match found for shape. See the logs above. Can't continue.");
    }

    int translateToMonoBinaryPixel(int pixel, int backgroundColor) {
        return pixel == backgroundColor ? 0 : 1;
    }

    abstract double getToleranceThresholdPercent();

    abstract Map<Integer, Map<int[], String>> getWidthsMap();

    protected int performAdvancedRecoloring(int pixel) {
        return pixel;
    }

    protected boolean hasAdvancedRecoloring() {
        return false;
    }
}
