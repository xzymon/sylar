package com.xzymon.sylar.model;

import com.xzymon.sylar.constants.Interval;
import com.xzymon.sylar.constants.UIVersion;
import com.xzymon.sylar.constants.framecoords.FrameCoordsProvider;
import com.xzymon.sylar.helper.CmcPartialCandlePresenceRegister;
import com.xzymon.sylar.helper.ExtractedTagObject;
import lombok.Data;

import java.math.BigDecimal;
import java.util.*;

@Data
public class CmcRawDataContainer {
    private String sourceFileName;

    private Map<String, ExtractedTagObject> extractedMetadataMap;

    private FrameCoords valuesFrame;                     //granice wykresu notowań
    private boolean valuesFrameFlag;
    private FrameCoords valueSeriesExtremalPoints;       //typ nie do końca pasuje, sama obecność tego jest dla celów optymalizacji
    private List<RawValueInBuckets> valuesPerHorizontal; //notowania (liczone kubełkmi)
    private List<VerticalLineBucket> valueVLBuckets;     //kubełki (odpowiadające liniom) dla notowań

    private FrameCoords snapshotDateTimeFC;
    private TextPixelFlattenedArea snapshotDateTimeArea;

    private FrameCoords chartMarkerFC;                   //obszar po którym sprawdzam czy to jest wykres
    private TextPixelFlattenedArea chartMarkerArea;
    private boolean isChart;                             //flaga informująca czy obraz jest wykresem

    private FrameCoords appNotChartMarkerFC;             //obszar po którym sprawdzam czy to jest apka ale nie wykres
    private TextPixelFlattenedArea appNotChartMarkerArea;
    private boolean isAppNotChart;                       //flaga informująca czy obraz jest z apki ale nie jest wykresem

    private FrameCoords toolboxMarkerFC;                 //obszar po którym sprawdzam czy wykres ma wyświetlone narzędzia rysowania
    private TextPixelFlattenedArea toolboxMarkerArea;
    private boolean toolboxFlag;

    private boolean narrowFlag;
    private boolean wideFlag;

    private FrameCoords analysisDrawingMarkerFC;         //obszar po którym sprawdzam czy wykres ma wyświetlone narzędzia analizy technicznej
    private TextPixelFlattenedArea analysisDrawingMarkerArea;
    private boolean analysisDrawingFlag;

    private UIVersion uiVersion = UIVersion.V00;
    private FrameCoordsProvider frameCoordsProvider;

    private String dateTimePartForPNGFileRenamingMode;
    private Interval interval;
    private String snapshotDateTimeBasedFileNameForPNGFileRenamingMode;

    private String transferOrdinalNumber;
    private String snapshotOrdinalNumber;

    private FrameCoords valorNameFC;
    private TextPixelFlattenedArea valorNameArea;        //nazwa waloru - obszar obrazu do ekstrakcji tekstu
    private FrameCoords intervalLine1FC;                 //interval - 1 linia - cyferki
    private TextPixelFlattenedArea intervalLine1Area;
    private FrameCoords intervalLine2FC;                 //interval - 2 linia - sek. / m.
    private TextPixelFlattenedArea intervalLine2Area;
    private FrameCoords singleIntervalLineFC;            //single interval - sek. / m.
    private TextPixelFlattenedArea singleIntervalLineArea;

    private FrameCoords intervalOptionsFC;               //interval - gdy wyświetlony jest tekst "Opcje"
    private TextPixelFlattenedArea intervalOptionsArea;

    private Map<Integer, TextPixelFlattenedArea> horizontalGauges;//mapa dla prowadnic poziomych - obszar obrazu do ekstrakcji tekstu
    private Map<Integer, TextPixelFlattenedArea> verticalGauges;  //mapa dla prowadnic pionowych - obszar obrazu do ekstrakcji tekstu

    private Map<Integer, BigDecimal> horizontalValuesMap;//mapowanie położenia na wykresie na wartość

    private FrameCoords timeAxisFC;
    private TextPixelFlattenedArea timeAxisArea;
    private Map<Integer, TextPixelFlattenedArea> timeAxisTextAreaMap;

    private Map<Integer, CmcPartialCandle> ascCoreMap;
    private Map<Integer, CmcPartialCandle> ascExtremalMap;
    private Map<Integer, CmcPartialCandle> descCoreMap;
    private Map<Integer, CmcPartialCandle> descExtremalMap;

    private CmcPartialCandlePresenceRegister partialCandlePresenceRegister;

    private List<CmcPartialCandlesCollector> partialCandlesCollectorList;

    private List<RawDataNipponCandle> candles;

    public CmcRawDataContainer() {
        this.valuesFrame = new FrameCoords();
        this.valueSeriesExtremalPoints = new FrameCoords();
        this.valuesPerHorizontal = new ArrayList<>();
        this.valueVLBuckets = new ArrayList<>();
        this.snapshotDateTimeFC = new FrameCoords();
        this.snapshotDateTimeArea = new TextPixelFlattenedArea();
        this.chartMarkerFC = new FrameCoords();
        this.chartMarkerArea = new TextPixelFlattenedArea();
        this.isChart = false;
        this.appNotChartMarkerFC = new FrameCoords();
        this.appNotChartMarkerArea = new TextPixelFlattenedArea();
        this.isAppNotChart = false;

        this.toolboxMarkerFC = new FrameCoords();
        this.toolboxMarkerArea = new TextPixelFlattenedArea();
        this.toolboxFlag = false;

        this.narrowFlag = false;
        this.wideFlag = false;

        this.analysisDrawingMarkerFC = new FrameCoords();
        this.analysisDrawingMarkerArea = new TextPixelFlattenedArea();
        this.analysisDrawingFlag = false;

        this.snapshotDateTimeBasedFileNameForPNGFileRenamingMode = null;                     //bieda kod - ale niech będzie jawne że domyślnie null
        this.valorNameFC = new FrameCoords();
        this.valorNameArea = new TextPixelFlattenedArea();
        this.intervalLine1FC = new FrameCoords();
        this.intervalLine1Area = new TextPixelFlattenedArea();
        this.intervalLine2FC = new FrameCoords();
        this.intervalLine2Area = new TextPixelFlattenedArea();
        this.singleIntervalLineFC = new FrameCoords();
        this.singleIntervalLineArea = new TextPixelFlattenedArea();
        this.intervalOptionsFC = new FrameCoords();
        this.intervalOptionsArea = new TextPixelFlattenedArea();
        this.horizontalGauges = new HashMap<>();
        this.verticalGauges = new HashMap<>();
        this.horizontalValuesMap = new HashMap<>();
        this.timeAxisFC = null;
        this.timeAxisArea = new TextPixelFlattenedArea();
        this.timeAxisTextAreaMap = new HashMap<>();
        this.ascCoreMap = new HashMap<>();
        this.ascExtremalMap = new HashMap<>();
        this.descCoreMap = new HashMap<>();
        this.descExtremalMap = new HashMap<>();
        this.candles = new ArrayList<>();
    }

    public boolean isUiVersion01() {
        return UIVersion.V01 == this.uiVersion;
    }

    public boolean isUiVersion02() {
        return UIVersion.V02 == this.uiVersion;
    }

    public boolean isUiVersion03() {
        return UIVersion.V03 == this.uiVersion;
    }

    public boolean isUiVersion04() {
        return UIVersion.V04 == this.uiVersion;
    }

    public boolean isUiBeforeVersion05() {
        return UIVersion.V01 == this.uiVersion || UIVersion.V02 == this.uiVersion
                || UIVersion.V03 == this.uiVersion || UIVersion.V04 == this.uiVersion;
    }

    public boolean isUiVersion05() {
        return UIVersion.V05 == this.uiVersion;
    }

    public boolean isUiVersion06() {
        return UIVersion.V06 == this.uiVersion;
    }

    public boolean isUiBeforeVersion07() {
        return UIVersion.V01 == this.uiVersion || UIVersion.V02 == this.uiVersion
                || UIVersion.V03 == this.uiVersion || UIVersion.V04 == this.uiVersion
                || UIVersion.V05 == this.uiVersion || UIVersion.V06 == this.uiVersion;
    }

    public boolean isUiVersion07() {
        return UIVersion.V07 == this.uiVersion;
    }

    public boolean isUiVersion08() {
        return UIVersion.V08 == this.uiVersion;
    }

    public boolean isUiVersion09() {
        return UIVersion.V09 == this.uiVersion;
    }
}
