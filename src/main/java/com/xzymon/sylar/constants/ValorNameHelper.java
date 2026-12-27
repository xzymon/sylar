package com.xzymon.sylar.constants;

import java.util.HashMap;
import java.util.Map;

public class ValorNameHelper {
    public static final Map<String, String> VALOR_NAME_MAP = new HashMap<String, String>();

    static {
        VALOR_NAME_MAP.put("AUD/USD", "AUDUSD");
        VALOR_NAME_MAP.put("CHF/JPY", "CHFJPY");
        VALOR_NAME_MAP.put("EUR/USD", "EURUSD");
        VALOR_NAME_MAP.put("GBP/USD", "GBPUSD");
        VALOR_NAME_MAP.put("USD/CHF", "USDCHF");
        VALOR_NAME_MAP.put("USD/CNH", "USDCNY");    //tak, stooq stosuje CNY, cmc stosuje CNH
        VALOR_NAME_MAP.put("USD/JPY", "USDJPY");
        VALOR_NAME_MAP.put("USD/PLN", "USDPLN");

        VALOR_NAME_MAP.put("Ethereum (USD)", "ETH.V");
    }
}
