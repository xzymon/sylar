package com.xzymon.sylar.predicate;

import com.xzymon.sylar.constants.fontsize26.FontSize26FloatingCharacters;

import java.util.Map;

public class FontSize26ReportingUnknownTrimmedShapePredicate extends ReportingUnknownTrimmedShapePredicate {
	public static final double TOLERANCE_THRESHOLD_PERCENT = 0.95;
	public static final Map<Integer, Map<int[], String>> WIDTHS_MAP  = FontSize26FloatingCharacters.WIDTHS_MAP;

	double getToleranceThresholdPercent() {
		return TOLERANCE_THRESHOLD_PERCENT;
	}

	Map<Integer, Map<int[], String>> getWidthsMap() {
		return WIDTHS_MAP;
	}
}