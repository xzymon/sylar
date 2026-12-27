01. sprawdzenie obrazów dla v04 - z tego powodu że font24 prawdopodobnie był tu błędnie podstawiony - prawdopodobnie powinien być font27
02. wykonanie szerszych testów dla v05
03. wykonanie szerszych testów dla v06 - conajmniej dla nich powinny być wyłapane przykłady dla wszystkich 6 30s wykresów (dla walut)

04. naprawa testu BarStockPngPaletteImageProcessingService_GST_V_20241019_Test - NullPointerException, nie wykryto lewej krawędzi ramki wykresu (FrameCoords.getLeft() == null)
05. naprawa testu BarStockPngPaletteImageProcessingService_JPYUSD20240930_Test - test oczekuje 23:59:00 dla zamknięcia poprzedniego dnia, a kod zwraca 24:00:00
06. wyłączenie schedulera w testach (@SpringBootTest startuje z mainScheduler.enabled=true i może przetworzyć prawdziwe pliki z ~/Downloads)
