package com.xzymon.sylar.helper;

public class ColorDifferenceChecker {

	// porównuje kanały R, G, B (kanał A jest pomijany) - true jeżeli na każdym kanale |value - referenceARGB| <= maxAcceptableDiff
	public static boolean test(int value, int referenceARGB, int maxAcceptableDiff) {
		int redDiff = Math.abs(((value >> 16) & 0xFF) - ((referenceARGB >> 16) & 0xFF));
		int greenDiff = Math.abs(((value >> 8) & 0xFF) - ((referenceARGB >> 8) & 0xFF));
		int blueDiff = Math.abs((value & 0xFF) - (referenceARGB & 0xFF));
		return redDiff <= maxAcceptableDiff && greenDiff <= maxAcceptableDiff && blueDiff <= maxAcceptableDiff;
	}
}
