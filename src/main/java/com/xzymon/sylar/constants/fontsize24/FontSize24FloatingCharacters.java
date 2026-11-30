package com.xzymon.sylar.constants.fontsize24;

import java.util.HashMap;
import java.util.Map;

public class FontSize24FloatingCharacters {

	public static final int LINE_HEIGHT = 32;
	public static final int LETTER_HEIGHT = 24;

	public static final Map<int[], String> WIDTH_18_MAP = new HashMap<>();
	public static final Map<int[], String> WIDTH_19_MAP = new HashMap<>();
	public static final Map<int[], String> WIDTH_30_MAP = new HashMap<>();
	public static final Map<int[], String> WIDTH_37_MAP = new HashMap<>();
	public static final Map<int[], String> WIDTH_42_MAP = new HashMap<>();

	public static final Map<Integer, Map<int[], String>> WIDTHS_MAP = new HashMap<>();

	static {
		WIDTHS_MAP.put(18, WIDTH_18_MAP);
		WIDTHS_MAP.put(19, WIDTH_19_MAP);
		WIDTHS_MAP.put(30, WIDTH_30_MAP);
		WIDTHS_MAP.put(37, WIDTH_37_MAP);
		WIDTHS_MAP.put(42, WIDTH_42_MAP);

		WIDTH_18_MAP.put(FontSize24Width18.MONO_LETTER_UPPER_S_W18_A, "S");

		WIDTH_19_MAP.put(FontSize24Width19.MONO_LETTER_UPPER_A_W19_A, "A");
		WIDTH_19_MAP.put(FontSize24Width19.MONO_LETTER_UPPER_D_W19_A, "D");
		WIDTH_19_MAP.put(FontSize24Width19.MONO_LETTER_UPPER_U_W19_A, "U");

		WIDTH_30_MAP.put(FontSize24Width30.MONO_GLUED_LETTER_UPPER_D_AND_FORWARD_SLASH_W30_A, "D/");
		WIDTH_37_MAP.put(FontSize24Width37.MONO_GLUED_LETTER_UPPER_P_AND_Y_W37_A, "PY");

		WIDTH_42_MAP.put(FontSize24Width42.MONO_GLUED_LETTER_UPPER_D_FORWARD_SLASH_AND_J_W42_A, "D/J");

	}
}
