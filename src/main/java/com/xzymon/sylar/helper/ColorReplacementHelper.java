package com.xzymon.sylar.helper;

import java.util.Map;

public class ColorReplacementHelper {
	public static final int BLACK_000000 = -16777216; // 0xff000000 = #000000

	public static final int GRAY_363636 = -13224394; // 0xff363636 = #363636
	public static final int GRAY_5B5B5B = -10790053; // 0xff5b5b5b = #5b5b5b
	public static final int GRAY_CACACA = -3487030;  // 0xffcacaca = #cacaca
	public static final int GRAY_1F1F1F = -14737633; // 0xff1f1f1f = #1f1f1f
	public static final int GRAY_1F1F20 = -14737632; // 0xff1f1f20 = #1f1f20
	public static final int GRAY_1F201F = -14737377; // 0xff1f201f = #1f201f
	public static final int GRAY_1F2020 = -14737376; // 0xff1f2020 = #1f2020
	public static final int GRAY_201F1F = -14672097; // 0xff201f1f = #201f1f
	public static final int GRAY_201F20 = -14672096; // 0xff201f20 = #201f20
	public static final int GRAY_20201F = -14671841; // 0xff20201f = #20201f
	public static final int GRAY_202020 = -14671840; // 0xff202020 = #202020
	public static final int GRAY_202021 = -14671839; // 0xff202021 = #202021
	public static final int GRAY_202120 = -14671584; // 0xff202120 = #202120
	public static final int GRAY_202121 = -14671583; // 0xff202121 = #202121
	public static final int GRAY_212020 = -14606304; // 0xff212020 = #212020
	public static final int GRAY_212021 = -14606303; // 0xff212021 = #212021
	public static final int GRAY_212120 = -14606048; // 0xff212120 = #212120
	public static final int GRAY_212121 = -14606047; // 0xff212121 = #202121

	public static final int BARELY_BLACK_121212 = -15592942; // 0xff121212 = #121212
	public static final int BARELY_BLACK_PLUS_B_121213 = -15592941; // 0xff121213 = #121213
	public static final int BARELY_BLACK_PLUS_G_121312 = -15592686; // 0xff121312 = #121312
	public static final int BARELY_BLACK_PLUS_GB_121313 = -15592685; // 0xff121313 = #121313
	public static final int BARELY_BLACK_PLUS_R_131212 = -15527406; // 0xff131212 = #131212
	public static final int BARELY_BLACK_PLUS_RB_131213 = -15527405; // 0xff131213 = #131213
	public static final int BARELY_BLACK_PLUS_RG_131312 = -15527150; // 0xff131312 = #131312
	public static final int BARELY_BLACK_PLUS_RGB_131313 = -15527149; // 0xff131313 = #131313

	public static final Map<Integer, Integer> NO_REPLACEMENTS = Map.of();

	public static final Map<Integer, Integer> CURRENT_LEVEL_LINE_ERASER = Map.of(
			GRAY_CACACA, BLACK_000000	// #cacaca -> #000
	);

	public static final Map<Integer, Integer> INTERVAL_OPTIONS = Map.of(
			GRAY_363636, BLACK_000000,   // #363636 -> #000
			GRAY_5B5B5B, BLACK_000000,   // #5b5b5b -> #000
			GRAY_CACACA, BLACK_000000    // #cacaca -> #000
	);

	public static final Map<Integer, Integer> BARELY_BLACK_DEVIATIONS = Map.of(
			BARELY_BLACK_PLUS_B_121213, BARELY_BLACK_121212, // #121213 -> #121212
			BARELY_BLACK_PLUS_G_121312, BARELY_BLACK_121212, // #121312 -> #121212
			BARELY_BLACK_PLUS_GB_121313, BARELY_BLACK_121212, // #121313 -> #121212
			BARELY_BLACK_PLUS_R_131212, BARELY_BLACK_121212, // #131212 -> #121212
			BARELY_BLACK_PLUS_RB_131213, BARELY_BLACK_121212, // #131213 -> #121212
			BARELY_BLACK_PLUS_RG_131312, BARELY_BLACK_121212, // #131312 -> #121212
			BARELY_BLACK_PLUS_RGB_131313, BARELY_BLACK_121212 // #131313 -> #121212
	);

	public static final Map<Integer, Integer> CHART_X_GRAY_DEVIATIONS = Map.ofEntries(
			Map.entry(GRAY_1F1F1F, GRAY_1F1F1F), // #1f1f1f -> #1f1f1f
			Map.entry(GRAY_1F1F20, GRAY_1F1F1F), // #1f1f20 -> #1f1f1f
			Map.entry(GRAY_1F201F, GRAY_1F1F1F), // #1f201f -> #1f1f1f
			Map.entry(GRAY_1F2020, GRAY_1F1F1F), // #1f2020 -> #1f1f1f
			Map.entry(GRAY_201F1F, GRAY_1F1F1F), // #201f1f -> #1f1f1f
			Map.entry(GRAY_201F20, GRAY_1F1F1F), // #201f20 -> #1f1f1f
			Map.entry(GRAY_20201F, GRAY_1F1F1F), // #20201f -> #1f1f1f
			Map.entry(GRAY_202020, GRAY_1F1F1F), // #202020 -> #1f1f1f
			Map.entry(GRAY_202021, GRAY_1F1F1F), // #202021 -> #1f1f1f
			Map.entry(GRAY_202120, GRAY_1F1F1F), // #202120 -> #1f1f1f
			Map.entry(GRAY_202121, GRAY_1F1F1F), // #202121 -> #1f1f1f
			Map.entry(GRAY_212020, GRAY_1F1F1F), // #212020 -> #1f1f1f
			Map.entry(GRAY_212021, GRAY_1F1F1F), // #212021 -> #1f1f1f
			Map.entry(GRAY_212120, GRAY_1F1F1F), // #212120 -> #1f1f1f
			Map.entry(GRAY_212121, GRAY_1F1F1F) // #212121 -> #1f1f1f
	);
}
