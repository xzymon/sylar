package com.xzymon.sylar.service;

import com.xzymon.sylar.model.CmcRawDataContainer;
import com.xzymon.sylar.model.CsvOutput;

public interface CsvOutputService {
	CsvOutput toCsvOutput(CmcRawDataContainer container);
}
