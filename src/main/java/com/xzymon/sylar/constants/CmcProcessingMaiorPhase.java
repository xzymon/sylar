package com.xzymon.sylar.constants;

public enum CmcProcessingMaiorPhase {
	RECOGNIZE_RAW_PNG("recognize raw png"),
	PREPARE_RENAMED_PNG("prepare renamed png"),
	RENAME_PNG("rename png"),
	LOAD_RENAMED_PNG("load renamed png"),
	READ_CHART("read chart"),
	PREPARE_FRAGMENT_CSV_OUTPUT("prepare fragment csv output"),
	PRODUCE_FRAGMENT_CSV("produce fragment csv"),
	LOAD_FRAGMENT_CSV("load fragment csv"),
	LOAD_MANY_CSVS("load many csvs"),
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
