package com.xzymon.sylar.predicate;

import com.xzymon.sylar.helper.PrintHelper;
import com.xzymon.sylar.model.PixelShapeContainer;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class PrintTrimmedMonoShapePredicate implements DetectedTrimmedShapePredicate {
    @Override
    public boolean test(PixelShapeContainer pixelShapeContainer) {
        printArea(pixelShapeContainer);
        return true;
    }

    private void printArea(PixelShapeContainer pixelShapeContainer) {
        int offset = pixelShapeContainer.getOffset() ;
        int areaWidth = pixelShapeContainer.getAreaWidth();
        int[] pixelArray = pixelShapeContainer.getPixelArray();
        int arrWidth = pixelShapeContainer.getArrWidth();
        int arrHeight = pixelShapeContainer.getArrHeight();
        String message = pixelShapeContainer.getMessage();

        checkAndLogMessage(pixelShapeContainer, log);
        int[] foregroundShape = getForegroundShape(areaWidth, arrHeight, offset, pixelArray, arrWidth);
        printShapeHumanReadable(areaWidth, arrHeight, foregroundShape);
        printShapeFlatenedMonoBinary(areaWidth, arrHeight, foregroundShape);
    }

    static void printShapeHumanReadable(int areaWidth, int arrHeight, int[] subArea) {
        PrintHelper.printShapeHumanReadable(areaWidth, arrHeight, subArea);
    }

    static void printShapeFlatenedMonoBinary(int areaWidth, int arrHeight, int[] subArea) {
        PrintHelper.printShapeFlattenedMonoBinary(areaWidth, arrHeight, subArea);
    }
}
