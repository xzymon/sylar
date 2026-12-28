01. naprawa testu BarStockPngPaletteImageProcessingService_GST_V_20241019_Test - NullPointerException, nie wykryto lewej krawędzi ramki wykresu (FrameCoords.getLeft() == null)
02. naprawa testu BarStockPngPaletteImageProcessingService_JPYUSD20240930_Test - test oczekuje 23:59:00 dla zamknięcia poprzedniego dnia, a kod zwraca 24:00:00
03. wyłączenie schedulera w testach (@SpringBootTest startuje z mainScheduler.enabled=true i może przetworzyć prawdziwe pliki z ~/Downloads)
