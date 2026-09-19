package com.xzymon.sylar.constants;

public enum CmcProcessingMaiorPhase {
	RECOGNIZE_RAW_PNG("recognize raw png"),
	PREPARE_RENAMED_PNG("prepare renamed png"),
	RENAME_PNG("rename png"),
	LOAD_RENAMED_PNG("load renamed png"),
	READ_CHART("read chart"),
	PREPARE_SINGLE_CSV_OUTPUT("prepare single csv output"),
	SAFE_SINGLE_CSV("safe single csv"),
	LOAD_SINGLE_CSV("load single csv"),
	LOAD_MANY_CSV("load many csv"),
	MERGE_CSVS("merge csvs"),
	SAFE_DAILY_CSV("safe daily csv")
	;

	private String name;

	CmcProcessingMaiorPhase(String name) {
		this.name = name;
	}

	public String getName() {
		return name;
	}

	@Override
	public String toString() {
		return name;
	}

	public static CmcProcessingMaiorPhase fromString(String name) {
		for (CmcProcessingMaiorPhase phase : values()) {
			if (phase.getName().equalsIgnoreCase(name)) {
				return phase;
			}
		}
		throw new IllegalArgumentException("Invalid CmcProcessingMaiorPhase: " + name);
	}

}
