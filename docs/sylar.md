# SYLAR - jak to działa
(do przeniesienia do resources/md)

## Jak to działa
Klasa MainScheduler stanowi punkt wejścia do aplikacji. Co 15s umożliwia zainicjowanie wykonania 2 procesów:
1. Przetwarzania plików z serwisu stooq.pl -> do czego wykorzystywana jest klasa StqProcessFilesConsumer.
2. Przetwarzania plików z CMC Markets -> do czego wykorzystywana jest klasa CmcProcessFilesConsumer.

### Przetwarzanie dla stooq.pl

### Przetwarzanie dla CMC Markets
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
6. [PREPARE_SINGLE_CSV_OUTPUT] Zapakować wszystkie dane odczytane z pliku PNG - w jeden obiekt programowy (umożliwiający późniejsze łatwe przetwarzanie).
7. [SAFE_SINGLE_CSV] Umożliwić zapisanie danych obiektu programowego do pliku CSV.
8. [LOAD_MANY_CSV] Umożliwić załadowanie danych z pliku CSV - dla wielu plików.
9. [MERGE_CSVS] Dokonać scalenia danych z wielu plików CSV tak by móc utworzyć spójny plik CSV zawierające wszystkie zebrane dane dotyczące danego dnia.
10. [SAFE_DAILY_CSV] Umożliwić zapisanie danych scalonych - do pliku CSV.

Dodatkowa trudność jest taka, że graficzny interface w CMC nieco się zmienia w czasie - w związku z tym rozpoznawane są 
jego różne wersje - które potencjalnie mogą się różnić w kolejności ekstrakcji danych. Na chwilę obecną zidentyfikowano 
5 wersji.

Gdyby chcieć rozbić proces na minimalne sensowne etapy - chyba należałoby podzielić go na następujące etapy:
1. PREPROCESSING - realizujący fazy 1-3. Ten etap produkuje nowe pliki PNG - ale to tylko pliki ze zmienioną nazwą.
2. EXTRACT_CHART_TO_JSON - realizujący fazy 4-7. Ten etap produkuje plik JSON - który zawiera wszystkie dane zebrane z pliku PNG.
3. MERGE_JSON_FILES_FOR_DAY - realizujący fazy 8-9. Ten etap produkuje plik CSV - który zawiera wszystkie zebrane dane dotyczące danego dnia.

Do zrobienia:
1. Rozbić CmcProcessFilesConsumer - de facto na 3 klasy realizujące odpowiednie etapy (wyszczególnione powyżej).