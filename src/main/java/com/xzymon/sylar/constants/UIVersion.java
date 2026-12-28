package com.xzymon.sylar.constants;

import com.xzymon.sylar.helper.AcceptableColors;
import com.xzymon.sylar.predicate.FontSize24ReportingUnknownTrimmedShapePredicate;
import com.xzymon.sylar.predicate.FontSize27ReportingUnknownTrimmedShapePredicate;
import com.xzymon.sylar.predicate.ReportingUnknownTrimmedShapePredicate;

public enum UIVersion {
	V00("00", 0, 0, new FontSize27ReportingUnknownTrimmedShapePredicate()),	// when can't detect version
	V01("01", AcceptableColors.CHART_MARKER_START_PIXEL_UI_VERSION_01, 1, new FontSize27ReportingUnknownTrimmedShapePredicate()),
	V02("02", AcceptableColors.FULL_BLACK, 0, new FontSize27ReportingUnknownTrimmedShapePredicate()),
	V03("03", AcceptableColors.FULL_BLACK, 0, new FontSize27ReportingUnknownTrimmedShapePredicate()),
	V04("04", AcceptableColors.FULL_BLACK, 0, new FontSize24ReportingUnknownTrimmedShapePredicate()),
	V05("05", AcceptableColors.CHART_MARKER_START_PIXEL_UI_VERSION_05_06, 0, new FontSize24ReportingUnknownTrimmedShapePredicate()),
	V06("06", AcceptableColors.CHART_MARKER_START_PIXEL_UI_VERSION_05_06, 0, new FontSize24ReportingUnknownTrimmedShapePredicate()),
	V07("07", AcceptableColors.CHART_MARKER_START_PIXEL_UI_VERSION_07, 0, new FontSize24ReportingUnknownTrimmedShapePredicate()),
	V08("08", AcceptableColors.CHART_MARKER_START_PIXEL_UI_VERSION_07, 0, new FontSize24ReportingUnknownTrimmedShapePredicate()),
	V09("09", AcceptableColors.CHART_MARKER_START_PIXEL_UI_VERSION_07, 0, new FontSize24ReportingUnknownTrimmedShapePredicate());

	public final String versionNumber;
	public final int chartMarkerStartPixelAcceptableCentralColor;
	public final int chartMarkerStartPixelMaxAcceptableDiff;
	public final ReportingUnknownTrimmedShapePredicate valorNameFontShapePredicate;

	UIVersion(String versionNumber, int chartMarkerStartPixelAcceptableCentralColor, int chartMarkerStartPixelMaxAcceptableDiff, ReportingUnknownTrimmedShapePredicate valorNameFontShapePredicate) {
		this.versionNumber = versionNumber;
		this.chartMarkerStartPixelAcceptableCentralColor = chartMarkerStartPixelAcceptableCentralColor;
		this.chartMarkerStartPixelMaxAcceptableDiff = chartMarkerStartPixelMaxAcceptableDiff;
		this.valorNameFontShapePredicate = valorNameFontShapePredicate;
	}

	@Override
	public String toString() {
		return versionNumber;
	}

	public static UIVersion fromString(String version) {
		for (UIVersion v : UIVersion.values()) {
			if (v.versionNumber.equals(version)) {
				return v;
			}
		}
		throw new IllegalArgumentException("Invalid UI version: " + version);
	}

	public int getChartMarkerStartPixelAcceptableCentralColor() {
		return chartMarkerStartPixelAcceptableCentralColor;
	}

	public int getChartMarkerStartPixelMaxAcceptableDiff() {
		return chartMarkerStartPixelMaxAcceptableDiff;
	}

	public ReportingUnknownTrimmedShapePredicate getValorNameFontShapePredicate() {
		return valorNameFontShapePredicate;
	}
}
