package com.xzymon.sylar.constants.framecoords;

import com.xzymon.sylar.model.FrameCoords;

import java.util.Map;

public interface FrameCoordsProvider {
	FrameCoords getFrameCoords(String name);
	boolean containsFrameCoords(String name);
	Map<String, FrameCoords> getFrameCoordsMap();
}
