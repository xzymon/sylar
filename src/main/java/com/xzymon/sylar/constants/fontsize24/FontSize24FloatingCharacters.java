package com.xzymon.sylar.constants.fontsize24;

import java.util.HashMap;
import java.util.Map;

public class FontSize24FloatingCharacters {

	public static final int LINE_HEIGHT = 32;
	public static final int LETTER_HEIGHT = 24;

	public static final Map<int[], String> WIDTH_7_MAP = new HashMap<>();
	public static final Map<int[], String> WIDTH_11_MAP = new HashMap<>();
	public static final Map<int[], String> WIDTH_15_MAP = new HashMap<>();
	public static final Map<int[], String> WIDTH_16_MAP = new HashMap<>();
	public static final Map<int[], String> WIDTH_17_MAP = new HashMap<>();
	public static final Map<int[], String> WIDTH_18_MAP = new HashMap<>();
	public static final Map<int[], String> WIDTH_19_MAP = new HashMap<>();
	public static final Map<int[], String> WIDTH_20_MAP = new HashMap<>();
	public static final Map<int[], String> WIDTH_24_MAP = new HashMap<>();
	public static final Map<int[], String> WIDTH_26_MAP = new HashMap<>();
	public static final Map<int[], String> WIDTH_29_MAP = new HashMap<>();
	public static final Map<int[], String> WIDTH_30_MAP = new HashMap<>();
	public static final Map<int[], String> WIDTH_37_MAP = new HashMap<>();
	public static final Map<int[], String> WIDTH_42_MAP = new HashMap<>();

	public static final Map<Integer, Map<int[], String>> WIDTHS_MAP = new HashMap<>();

	static {
		WIDTHS_MAP.put(7, WIDTH_7_MAP);
		WIDTHS_MAP.put(11, WIDTH_11_MAP);
		WIDTHS_MAP.put(15, WIDTH_15_MAP);
		WIDTHS_MAP.put(16, WIDTH_16_MAP);
		WIDTHS_MAP.put(17, WIDTH_17_MAP);
		WIDTHS_MAP.put(18, WIDTH_18_MAP);
		WIDTHS_MAP.put(19, WIDTH_19_MAP);
		WIDTHS_MAP.put(20, WIDTH_20_MAP);
		WIDTHS_MAP.put(24, WIDTH_24_MAP);
		WIDTHS_MAP.put(26, WIDTH_26_MAP);
		WIDTHS_MAP.put(29, WIDTH_29_MAP);
		WIDTHS_MAP.put(30, WIDTH_30_MAP);
		WIDTHS_MAP.put(37, WIDTH_37_MAP);
		WIDTHS_MAP.put(42, WIDTH_42_MAP);

		WIDTH_7_MAP.put(FontSize24Width07.MONO_SPECIAL_CHARACTER_LEFT_PARENTHESIS_W07_A, "(");
		WIDTH_7_MAP.put(FontSize24Width07.MONO_SPECIAL_CHARACTER_RIGHT_PARENTHESIS_W07_A, ")");

		WIDTH_11_MAP.put(FontSize24Width11.MONO_LETTER_LOWER_T_W11_A, "t");

		WIDTH_15_MAP.put(FontSize24Width15.MONO_LETTER_LOWER_H_W15_A, "h");
		WIDTH_15_MAP.put(FontSize24Width15.MONO_LETTER_LOWER_U_W15_A, "u");
		WIDTH_15_MAP.put(FontSize24Width15.MONO_LETTER_UPPER_E_W15_A, "E");
		WIDTH_15_MAP.put(FontSize24Width15.MONO_LETTER_UPPER_F_W15_A, "F");

		WIDTH_16_MAP.put(FontSize24Width16.MONO_LETTER_LOWER_E_W16_A, "e");

		WIDTH_17_MAP.put(FontSize24Width17.MONO_LETTER_UPPER_P_W17_A, "P");

		WIDTH_18_MAP.put(FontSize24Width18.MONO_LETTER_UPPER_B_W18_A, "B");
		WIDTH_18_MAP.put(FontSize24Width18.MONO_LETTER_UPPER_S_W18_A, "S");
		WIDTH_18_MAP.put(FontSize24Width18.MONO_LETTER_UPPER_S_W18_B, "S");

		WIDTH_19_MAP.put(FontSize24Width19.MONO_LETTER_UPPER_A_W19_A, "A");
		WIDTH_19_MAP.put(FontSize24Width19.MONO_LETTER_UPPER_D_W19_A, "D");
		WIDTH_19_MAP.put(FontSize24Width19.MONO_LETTER_UPPER_H_W19_A, "H");
		WIDTH_19_MAP.put(FontSize24Width19.MONO_LETTER_UPPER_N_W19_A, "N");
		WIDTH_19_MAP.put(FontSize24Width19.MONO_LETTER_UPPER_U_W19_A, "U");
		WIDTH_19_MAP.put(FontSize24Width19.MONO_LETTER_UPPER_U_W19_B, "U");
		WIDTH_19_MAP.put(FontSize24Width19.MONO_LETTER_UPPER_Y_W19_A, "Y");

		WIDTH_20_MAP.put(FontSize24Width20.MONO_LETTER_UPPER_C_W20_A, "C");
		WIDTH_20_MAP.put(FontSize24Width20.MONO_LETTER_UPPER_D_W20_A, "D");
		WIDTH_20_MAP.put(FontSize24Width20.MONO_LETTER_UPPER_G_W20_A, "G");

		WIDTH_24_MAP.put(FontSize24Width24.MONO_LETTER_LOWER_M_W24_A, "m");

		WIDTH_26_MAP.put(FontSize24Width26.MONO_GLUED_LETTER_LOWER_R_AND_E_W26_A, "re");
		WIDTH_26_MAP.put(FontSize24Width26.MONO_GLUED_LETTER_UPPER_P_AND_FORWARD_SLASH_W26_A, "P/");

		WIDTH_29_MAP.put(FontSize24Width29.MONO_GLUED_LETTER_UPPER_D_AND_FORWARD_SLASH_W29_A, "D/");
		WIDTH_29_MAP.put(FontSize24Width29.MONO_GLUED_LETTER_UPPER_R_AND_FORWARD_SLASH_W29_A, "R/");

		WIDTH_30_MAP.put(FontSize24Width30.MONO_GLUED_LETTER_UPPER_D_AND_FORWARD_SLASH_W30_A, "D/");

		WIDTH_37_MAP.put(FontSize24Width37.MONO_GLUED_LETTER_UPPER_F_FORWARD_SLASH_AND_J_W37_A, "F/J");
		WIDTH_37_MAP.put(FontSize24Width37.MONO_GLUED_LETTER_UPPER_P_AND_Y_W37_A, "PY");
		WIDTH_37_MAP.put(FontSize24Width37.MONO_GLUED_LETTER_UPPER_P_AND_Y_W37_B, "PY");

		WIDTH_42_MAP.put(FontSize24Width42.MONO_GLUED_LETTER_UPPER_D_FORWARD_SLASH_AND_J_W42_A, "D/J");
		WIDTH_42_MAP.put(FontSize24Width42.MONO_GLUED_LETTER_UPPER_D_FORWARD_SLASH_AND_J_W42_B, "D/J");

	}
}
