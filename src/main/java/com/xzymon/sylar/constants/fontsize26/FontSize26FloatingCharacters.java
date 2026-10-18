package com.xzymon.sylar.constants.fontsize26;

import java.util.HashMap;
import java.util.Map;

public class FontSize26FloatingCharacters {

	public static final int LINE_HEIGHT = 35; //?
	public static final int LETTER_HEIGHT = 26;

	public static final Map<int[], String> WIDTH_10_MAP = new HashMap<>();
	public static final Map<int[], String> WIDTH_18_MAP = new HashMap<>();
	public static final Map<int[], String> WIDTH_22_MAP = new HashMap<>();
	public static final Map<int[], String> WIDTH_42_MAP = new HashMap<>();

	public static final Map<Integer, Map<int[], String>> WIDTHS_MAP = new HashMap<>();

	static {
		WIDTHS_MAP.put(10, WIDTH_10_MAP);
		WIDTHS_MAP.put(18, WIDTH_18_MAP);
		WIDTHS_MAP.put(22, WIDTH_22_MAP);
		WIDTHS_MAP.put(42, WIDTH_42_MAP);

		WIDTH_10_MAP.put(FontSize26Width10.MONO_LETTER_LOWER_T_W10_A, "t");

		WIDTH_18_MAP.put(FontSize26Width18.MONO_LETTER_LOWER_O_W18_A, "o");

		WIDTH_22_MAP.put(FontSize26Width22.MONO_LETTER_UPPER_G_W22_A, "G");

		WIDTH_42_MAP.put(FontSize26Width42.MONO_GLUED_LETTER_LOWER_W_AND_E_W42_A, "we");
	}
}
