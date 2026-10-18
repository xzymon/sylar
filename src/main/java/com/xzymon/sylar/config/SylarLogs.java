package com.xzymon.sylar.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SylarLogs {
	public static final Logger PHASE = LoggerFactory.getLogger("sylar.phase");
	public static final Logger TEXT_DETECT = LoggerFactory.getLogger("sylar.text-detect");
	public static final Logger IMAGE_PIXELS = LoggerFactory.getLogger("sylar.image-pixels");
	public static final Logger PROCESS_CONTROL = LoggerFactory.getLogger("sylar.process-control");

	private SylarLogs() {}
}
