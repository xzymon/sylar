package com.xzymon.sylar.helper;

public class PrintHelper {

	public static void printShapeHumanReadable(int areaWidth, int arrHeight, int[] subArea) {
		for (int i = 0; i < arrHeight; i++) {
			for (int j = 0; j < areaWidth; j++) {
				printMonoPixel(subArea[i* areaWidth + j], subArea[0]);
			}
			System.out.println();
		}
	}

	public static void printShapeFlattenedMonoBinary(int areaWidth, int arrHeight, int[] subArea) {
		System.out.println("width: " + areaWidth);
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < arrHeight; i++) {
			for (int j = 0; j < areaWidth; j++) {
				sb.append(getMonoBinaryChar(subArea[i* areaWidth + j], subArea[0])).append(",");
			}
		}
		System.out.println("public static final int[] CHAR_1 = {" + sb + "};");
	}

	static void printMonoPixel(int pixel, int backgroundColor) {
		char color = pixel == backgroundColor ? ' ' : '#';
		System.out.print(color);
	}

	public static char getMonoBinaryChar(int pixel, int backgroundColor) {
		return pixel == backgroundColor ? '0' : '1';
	}
}
