#!/bin/bash
# iPad-cmc-extractor_v03

# Stałe określające parametry
EXPECTED_WIDTH=2732
EXPECTED_HEIGHT=2048

CROP_WIDTH=1728
CROP_HEIGHT=1475

CROP_X=10
CROP_Y=414

IMGC_DEFAULT_DIR=$HOME/Images/imgc/iPad/cmc-extr/v03

OUTPUT_SUFFIX="_narrow_values"

FULL_SUBSTITUTION="_1728x1475"

# Sprawdzenie czy podano argument help
if [ "$1" = "-h" ]; then
    echo "Skrypt do wycinania z obrazu o wymiarach ${EXPECTED_WIDTH}x${EXPECTED_HEIGHT} fragmentu ${CROP_WIDTH}x${CROP_HEIGHT}+${CROP_X}+${CROP_Y}"
    echo "Czyli wycinany jest obraz o wymiarach ${CROP_WIDTH}x${CROP_HEIGHT} mającego lewy górny róg w ${CROP_X}x${CROP_Y}"
    echo "Użycie: $0 nazwa_pliku"
    echo "Parameters:"
    echo "  -h     Display this help message"
    echo "Script requires ImageMagick to be installed"
    exit 0
fi

# Sprawdzenie czy podano argument
if [ $# -ne 1 ]; then
    echo "Użycie: $0 nazwa_pliku"
    exit 1
fi

INPUT_FILE="$1"

# Sprawdzenie czy plik istnieje
if [ ! -f "$INPUT_FILE" ]; then
    echo "Błąd: Plik $INPUT_FILE nie istnieje!"
    exit 2
fi

# Pobranie wymiarów obrazu używając identify
DIMENSIONS=$(identify -format "%wx%h" "$INPUT_FILE")
ACTUAL_WIDTH=$(echo $DIMENSIONS | cut -d'x' -f1)
ACTUAL_HEIGHT=$(echo $DIMENSIONS | cut -d'x' -f2)

# Sprawdzenie wymiarów
if [ "$ACTUAL_WIDTH" -ne "$EXPECTED_WIDTH" ] || [ "$ACTUAL_HEIGHT" -ne "$EXPECTED_HEIGHT" ]; then
    echo "Błąd: Nieprawidłowe wymiary obrazu!"
    echo "Oczekiwano: ${EXPECTED_WIDTH}x${EXPECTED_HEIGHT}"
    echo "Otrzymano: ${ACTUAL_WIDTH}x${ACTUAL_HEIGHT}"
    exit 3
fi

# Sprawdzenie i utworzenie katalogu docelowego
if [ ! -d "$IMGC_DEFAULT_DIR" ]; then
    echo "Tworzenie katalogu ${IMGC_DEFAULT_DIR} - ponieważ jeszcze nie istnieje"
    mkdir -p "$IMGC_DEFAULT_DIR"
fi

# Przygotowanie nazwy katalogu wyjściowego
FILENAME=$(basename "$INPUT_FILE")       # wyciąga samą nazwę pliku (bez ścieżki) z $INPUT_FILE
EXTENSION="${FILENAME##*.}"              # wyodrębnia rozszerzenie (część po ostatniej kropce)
FILENAME_WITHOUT_EXT="${FILENAME%.*}"    # wyodrębnia nazwę bez rozszerzenia

DATE_TIMESTAMP=$(date +%Y%m%dT%H%M%S)
echo "Data: ${DATE_TIMESTAMP}"
OUTPUT_DIR_NAME="${FILENAME_WITHOUT_EXT}_${DATE_TIMESTAMP}"
OUTPUT_DIR_PATH="${IMGC_DEFAULT_DIR}/${OUTPUT_DIR_NAME}"

echo "Tworzenie katalogu ${OUTPUT_DIR_PATH}"
mkdir -p "${OUTPUT_DIR_PATH}"

# Funkcja wycinająca fragment obrazu
crop_image() {
    local OUT_DIR="$1"
    local OUT_FILENAME="$2"
    local C_WIDTH=$(( $4 - $6 + 1 ))
    local C_HEIGHT=$(( $5 - $3 + 1 ))
    local C_X="$6"
    local C_Y="$3"
    local STEP_ID="$7"

    local OUT_PATH="${OUT_DIR}/${OUT_FILENAME}"

    if magick "$INPUT_FILE" -crop "${C_WIDTH}x${C_HEIGHT}+${C_X}+${C_Y}" "$OUT_PATH"; then
        echo "Sukces (${STEP_ID}): Utworzono plik $OUT_PATH"
        return 0
    else
        echo "Błąd (${STEP_ID}): Nie udało się przetworzyć obrazu!"
        exit "$STEP_ID"
    fi
}

# STANDARD_FULL_IMAGE
#           $1                   $2                                 $3 $4  $5   $6 $7
crop_image "${OUTPUT_DIR_PATH}" "00_standardFullImage.${EXTENSION}" 0 2732 2048 0 1000

# SNAPSHOT_DATETIME      C_X=33    C_Y=9    C_W=268    C_H=29
#           $1                   $2                                $3 $4 $5 $6 $7     - OK
crop_image "${OUTPUT_DIR_PATH}" "01_snapshotDateTime.${EXTENSION}" 9 300 37 33 1001

# CHART_MARKER      C_X=35    C_Y=77    C_W=130    C_H=44   : if chart : napis to "Gotowe"
#           $1                   $2                              $3 $4 $5  $6 $7
crop_image "${OUTPUT_DIR_PATH}" "02_chartMarker.${EXTENSION}" 77 164 120 35 1002

# APP_NOT_CHART_MARKER      C_X=570    C_Y=86    C_W=56    C_H=44   : if app_not_chart : symbol aplikacji (okienko z menu po lewej - ale inne niż dla v03)
#           $1                   $2                              $3 $4 $5  $6 $7
crop_image "${OUTPUT_DIR_PATH}" "03_appNotChartMarker.${EXTENSION}" 86 625 129 570 1003

# VALOR_NAME      C_X=30    C_Y=165    C_W=153    C_H=37
#           $1                   $2                         $3  $4  $5  $6 $7
crop_image "${OUTPUT_DIR_PATH}" "10_valorName.${EXTENSION}" 165 182 201 30 1010

# NARROW_TOOLBOX_MARKER      C_X=89    C_Y=1934    C_W=31    C_H=31
#           $1                   $2                                   $3   $4  $5   $6 $7
crop_image "${OUTPUT_DIR_PATH}" "11_narrowToolboxMarker.${EXTENSION}" 1934 119 1964 89 1011

# WIDE_TOOLBOX_MARKER      C_X=    C_Y=    C_W=    C_H=
#           $1                   $2                                 $3   $4  $5   $6  $7
crop_image "${OUTPUT_DIR_PATH}" "20_wideToolboxMarker.${EXTENSION}" 1910 163 1940 133 1020

# ANALYSIS_DRAWING_MARKER      C_X=198    C_Y=1811    C_W=54    C_H=42
#           $1                   $2                                     $3   $4  $5   $6  $7
crop_image "${OUTPUT_DIR_PATH}" "21_analysisDrawingMarker.${EXTENSION}" 1811 251 1852 198 1021

# INTERVAL_LINE_1      C_X=66    C_Y=1965    C_W=36    C_H=23
#           $1                   $2                             $3   $4  $5   $6 $7
crop_image "${OUTPUT_DIR_PATH}" "30_intervalLine1.${EXTENSION}" 1965 101 1987 66 1030

# INTERVAL_LINE_2      C_X=66    C_Y=1998    C_W=48    C_H=18
#           $1                   $2                             $3   $4  $5   $6 $7
crop_image "${OUTPUT_DIR_PATH}" "31_intervalLine2.${EXTENSION}" 1998 113 2015 66 1031

# INTERVAL_OPTIONS      C_X=22    C_Y=1930    C_W=60    C_H=21
#           $1                   $2                               $3   $4 $5   $6 $7
crop_image "${OUTPUT_DIR_PATH}" "40_intervalOptions.${EXTENSION}" 1930 81 1950 22 1040

# DEFAULT_NARROW_TOOLBOX_VALUES_FRAME      C_X=    C_Y=    C_W=    C_H=
#           $1                   $2                                               $3  $4   $5   $6 $7
crop_image "${OUTPUT_DIR_PATH}" "50_defaultNarrowToolboxValuesFrame.${EXTENSION}" 414 1738 1889 10 1050

# DEFAULT_WIDE_TOOLBOX_VALUES_FRAME      C_X=    C_Y=    C_W=    C_H=
#           $1                   $2                                             $3  $4   $5   $6 $7
crop_image "${OUTPUT_DIR_PATH}" "51_defaultWideToolboxValuesFrame.${EXTENSION}" 414 2618 1889 10 1051

# DEFAULT_NARROW_VALUES_FRAME      C_X=    C_Y=    C_W=    C_H=
#           $1                   $2                                        $3  $4   $5   $6 $7
crop_image "${OUTPUT_DIR_PATH}" "60_defaultNarrowValuesFrame.${EXTENSION}" 414 1738 1989 10 1060

# DEFAULT_WIDE_VALUES_FRAME      C_X=    C_Y=    C_W=    C_H=
#           $1                   $2                                      $3  $4   $5   $6 $7
crop_image "${OUTPUT_DIR_PATH}" "61_defaultWideValuesFrame.${EXTENSION}" 414 2618 1989 10 1061
