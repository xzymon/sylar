package com.xzymon.sylar.constants.fontsize30;

import java.util.HashMap;
import java.util.Map;

public class FontSize30FloatingCharacters {

	public static final int LINE_HEIGHT = 40;
	public static final int LETTER_HEIGHT = 30;

	public static final Map<int[], String> WIDTH_5_MAP = new HashMap<>();
	public static final Map<int[], String> WIDTH_6_MAP = new HashMap<>();
	public static final Map<int[], String> WIDTH_26_MAP = new HashMap<>();
	public static final Map<int[], String> WIDTH_49_MAP = new HashMap<>();
	public static final Map<int[], String> WIDTH_109_MAP = new HashMap<>();

	public static final Map<Integer, Map<int[], String>> WIDTHS_MAP = new HashMap<>();

	static {
		WIDTHS_MAP.put(5, WIDTH_5_MAP);
		WIDTHS_MAP.put(6, WIDTH_6_MAP);
		WIDTHS_MAP.put(26, WIDTH_26_MAP);
		WIDTHS_MAP.put(49, WIDTH_49_MAP);
		WIDTHS_MAP.put(109, WIDTH_109_MAP);

		WIDTH_5_MAP.put(FontSize30Width05.MONO_SPECIAL_CHARACTER_DOT_W5_A, ".");

		WIDTH_6_MAP.put(FontSize30Width06.MONO_SPECIAL_CHARACTER_DOT_W6_A, ".");

		WIDTH_26_MAP.put(FontSize30Width26.MONO_LETTER_UPPER_G_W26_A, "G");
		WIDTH_49_MAP.put(FontSize30Width49.MONO_GLUED_LETTER_LOWER_W_AND_E_W49_A, "we");
	}
}
