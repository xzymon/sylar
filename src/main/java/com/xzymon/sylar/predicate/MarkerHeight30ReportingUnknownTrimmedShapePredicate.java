package com.xzymon.sylar.predicate;

import com.xzymon.sylar.constants.marker.MarkerHeight30Character;

import java.util.Map;

public class MarkerHeight30ReportingUnknownTrimmedShapePredicate extends ReportingUnknownTrimmedShapePredicate {
	public static final double TOLERANCE_THRESHOLD_PERCENT = 0.95;
	public static final Map<Integer, Map<int[], String>> WIDTHS_MAP  = MarkerHeight30Character.WIDTHS_MAP;

	double getToleranceThresholdPercent() {
		return TOLERANCE_THRESHOLD_PERCENT;
	}

	Map<Integer, Map<int[], String>> getWidthsMap() {
		return WIDTHS_MAP;
	}
}
