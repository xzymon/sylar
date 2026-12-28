# SYLAR - jak to działa
(do przeniesienia do resources/md)

## Jak to działa
Klasa MainScheduler stanowi punkt wejścia do aplikacji. Co 15s umożliwia zainicjowanie wykonania 2 procesów:
1. Przetwarzania plików z serwisu stooq.pl -> do czego wykorzystywana jest klasa StqProcessFilesConsumer.
2. Przetwarzania plików z CMC Markets -> do czego wykorzystywana jest klasa CmcProcessFilesConsumer.

## Przetwarzanie dla stooq.pl

## Przetwarzanie dla CMC Markets
To przetwarzanie jest obecnie przeprojektowywane tak by realizować zestaw działań składających się z faz.
Fazy zostają roboczo wprowadzone dlatego, że przetwarzanie jest skomplikowane - i prawdopodobnie najsensowniej jest 
umożliwić wskakiwanie przetwarzania do określonej fazy - możliwie elastycznie. Oczywiście to trochę wyidealizowana
wizja (bo najpewniej fazy będą powiązane w "pakiety" występujące razem) - jeszcze dopiero do przemyślenia.
Generalne potrzeby są takie:
1. [RECOGNIZE_RAW_PNG] Załadować plik PNG (z CMC).
2. [PREPARE_RENAMED_PNG] Rozpoznać plik, zczytać podstawowe zawarte w nim dane - i na ich bazie przygotować nową nazwę pliku - umożliwiającą późniejsze łatwe przetwarzanie (bez powielania już wykonanej pracy).
3. [RENAME_PNG] Umożliwić zapisanie pliku PNG pod nową nazwą.
4. [LOAD_RENAMED_PNG] Umożliwić wczytanie pliku PNG - ładując wcześniej odczytane dane - z nazwy pliku (a nie przez samo odczytanie pliku).
5. [READ_CHART] Odczytać dane "wykresowe" z pliku PNG.
6. [PREPARE_FRAGMENT_CSV_OUTPUT] Zapakować wszystkie dane odczytane z pliku PNG - w jeden obiekt programowy (umożliwiający późniejsze łatwe przetwarzanie).
7. [PRODUCE_FRAGMENT_CSV] Umożliwić zapisanie danych obiektu programowego do pliku CSV.
8. [LOAD_MANY_CSVS] Umożliwić załadowanie danych z pliku CSV - dla wielu plików.
9. [MERGE_CSVS] Dokonać scalenia danych z wielu plików CSV tak by móc utworzyć spójny plik CSV zawierające wszystkie zebrane dane dotyczące danego dnia.
10. [SAFE_DAILY_CSV] Umożliwić zapisanie danych scalonych - do pliku CSV.

Dodatkowa trudność jest taka, że graficzny interface w CMC nieco się zmienia w czasie - w związku z tym rozpoznawane są 
jego różne wersje - które potencjalnie mogą się różnić w kolejności ekstrakcji danych. Na chwilę obecną zidentyfikowano 
9 wersji.

Gdyby chcieć rozbić proces na minimalne sensowne etapy - chyba należałoby podzielić go na następujące etapy:
1. PREPROCESSING - realizujący fazy 1-3. Ten etap produkuje nowe pliki PNG - ale to tylko pliki ze zmienioną nazwą.
2. EXTRACT_CHART_AS_FRAGMENT_CSV - realizujący fazy 4-7. Ten etap produkuje plik(i) CSV - które zawierają wszystkie dane zebrane z pliku PNG.
3. MERGE_CSVS_FILES_FOR_DAY - realizujący fazy 8-9. Ten etap produkuje plik CSV - który zawiera wszystkie zebrane dane dotyczące danego dnia.

Do zrobienia:
1. Rozbić CmcProcessFilesConsumer - de facto na 3 klasy realizujące odpowiednie etapy (wyszczególnione powyżej). Rozbijane na:
- PreprocessingCmcProcessFilesConsumer
- ExtractChartAsFragmentCsvCmcProcessFilesConsumer
- MergeCsvsFilesForDayCmcProcessFilesConsumer

### Wersjonowanie dla CMC
Wiadomo już, że to trzeba wersjonować - bo layout w aplikacji (i zresztą chyba tak w ogóle to systemowy też) się zmienia.
Konieczne jest ustalanie punktów odcięcia - kiedy doszło do zmiany (post factum).

Pliki trafiają do aplikacji pod nazwą `TTT_NNNN.PNG`, gdzie `TTT` to numer transferu, a `NNNN` numer zdjęcia z iPada.
Nazwy nadaje `scripts/img_rename.bash`: `IMG_9189.PNG` z katalogu `raw/34` staje się `034_9189.PNG`. Na podstawie obu numerów aplikacja ustala wersję UI.
Numer zdjęcia przewija się po 9999, więc sam nie jest unikalny ani nie wyznacza kolejności. Np. transfer 67 zaczyna się od `067_9852.PNG`, a kończy na `067_0464.PNG`.

#### v01: 2025-03-07 001_0496.PNG | 2025-05-30 004_2209.PNG
Cechy wersji:
- kolorystyka - szara,
- systemowa data/godzina - wąskie,
- trzy kropki w układzie poziomym - pośrodku belki na wysokości systemowej daty/godziny,
- napis: "G...we" pod datą/godziną <--- to jest chyba  najbardziej własna cecha tej wersji.

#### v02: 2025-05-30 004_2210.PNG | 2025-10-17 020_5230.PNG
Cechy wersji:
- kolorystyka - czarna,
- systemowa data/godzina - wąskie,
- napis: "G...we" pod datą/godziną - jak w v01.
- można wstępnie zaryzykować, że to będzie to samo co v01 - tylko kolorystyka jest inna.

#### v03: 2025-10-19 021_5231.PNG | 2025-12-07 024_6203.PNG
  Cechy wersji:
- kolorystyka - czarna,
- systemowa data/godzina - wąskie,
- napis: "Gotowe" pod datą/godziną

#### v04: 2025-12-15 025_6351.PNG | 2026-01-20 026_6917.PNG
  Cechy wersji:
- napis: "Gotowe" pod datą/godziną - jak w v03,
- pozostałe różnice względem v03 - do uzupełnienia.

#### v05: 2026-01-21 026_6918.PNG | 2026-04-17 034_9188.PNG
  Cechy wersji:
- kolorystyka - czarna,
- systemowa data/godzina - odsunięte i większe,
- pod systemową datą/godziną nie ma napisu tylko jest wielki krzyżyk w obramowaniu oraz nad wykresem po prawej lista i zegarek również w obramowaniu - i mają szerszą belkę niż do v04.

#### v06: 2026-04-17 034_9189.PNG | 2026-12-04 066_9851.PNG
  Cechy wersji:
- kolorystyka - czarna,
- systemowa data/godzina - odsunięte i większe,
- pod systemową datą/godziną nie ma napisu tylko jest wielki krzyżyk w obramowaniu oraz nad wykresem po prawej lista i zegarek również w obramowaniu - i mają szerszą belkę niż do v04,
- nad panelem na prawo od wykresu jest info o saldzie konta - i ten panel zaczyna się nieco niżej niż do v05.

#### v07: 2026-12-07 067_9852.PNG | 2026-12-10 067_0229.PNG
  Cechy wersji:
- piksel startowy markera wykresu ma kolor #1f1f1f (w v05 i v06: #121212),
- marker aplikacji bez wykresu (appnc) jest przesunięty o 22 piksele w lewo względem v06,
- pozostałe różnice względem v06 - do uzupełnienia.

#### v08: 2026-12-10 067_0230.PNG | 2026-12-22 069_1097.PNG
  Cechy wersji:
- marker aplikacji bez wykresu (appnc) jest przesunięty o 62 piksele w lewo względem v07,
- pozostałe różnice względem v07 - do uzupełnienia.

#### v09: 2026-12-23 069_1098.PNG | nadal obowiązuje
  Cechy wersji:
- marker aplikacji bez wykresu (appnc) jest przesunięty o 18 pikseli w lewo względem v08,
- pozostałe różnice względem v08 - do uzupełnienia.

Opracowano metodę pobrania daty i godziny zrzutu - i nie jest to wydobywane z pikseli obrazka, tylko z metadanych pliku PNG. 
Dzięki temu zawsze dokładnie znany jest rok oraz czas co do sekundy zrobienia zrzutu - czego nie da się wywnioskować zbierając tekst z pikseli obrazka.

### Problemy do rozwiązania
#### Położenie różnych elementów na zrzucie z aplikacji różni się pomiędzy wersjami 
To dotyczy prawdopodobie wielu elementów - i trzeba by wprowadzić konfigurację zależną od wykrytej wersji. Taka konfiguracja powinna być wstrzykiwana w algorytm - tak by poszukiwał on elementów w miejscu właściwym dla danej wersji.
Znane problemy dla wersji konkretnych wersji:
1. Położenie Toolbox (i możliwe też, że również sama ikonka)