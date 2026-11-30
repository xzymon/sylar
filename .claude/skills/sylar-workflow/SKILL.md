---
name: sylar-workflow
description: Procedury dla zadań w projekcie Sylar (ekstrakcja OHLC ze zrzutów wykresów CMC/STQ). Użyj przy dodawaniu wersji UI (UIVersion, FrameCoordsProvider, skrypty imgc), wzorców znaków (fontsizeXX) i faz CMC.
---

# Sylar – zasady pracy

<!--
Jak to działa:
- Claude widzi zawsze tylko `name` i `description` z nagłówka powyżej. Na tej podstawie decyduje,
  czy wczytać resztę pliku - więc w `description` opisz KIEDY skill ma być użyty (słowa kluczowe, sytuacje).
- Treść poniżej wczytuje się dopiero po uruchomieniu skilla (automatycznie albo przez /sylar-workflow).
- Pisz konkretne polecenia ("zawsze X", "nigdy Y", "przed Z sprawdź W"), a przy nieoczywistych regułach
  dopisz krótko DLACZEGO - wtedy Claude lepiej radzi sobie z przypadkami granicznymi.
- Długie materiały (tabele, przykłady) przenieś do osobnych plików obok SKILL.md i podlinkuj je z sekcji "Materiały".
-->

Ogólne zasady pracy (commity, akceptacja zmian, pliki w `worklog/`) są w `CLAUDE.md` - obowiązują zawsze.
Ten skill zawiera procedury dla konkretnych zadań.

## Procedura: <nazwa zadania, np. "Dodanie nowej wersji UI">

Kiedy: TODO (np. pojawiają się zrzuty z nowym layoutem aplikacji CMC)

1. TODO krok
2. TODO krok
3. TODO krok

## Procedura: <nazwa kolejnego zadania, np. "Dodanie wzorca znaku">

Kiedy: TODO

1. TODO krok
2. TODO krok

## Weryfikacja

Przed zgłoszeniem, że zadanie jest skończone:

- [ ] TODO: np. `./gradlew test` przechodzi
- [ ] TODO: np. skrypt `scripts/imgc/iPad-cmc-extractor_vXX.bash` zgodny z `CmcVersionXXFrameCoordsProvider`
- [ ] TODO: np. zaktualizowane `docs/sylar.md`

## Czego unikać

- TODO: np. błędy, które już się zdarzyły i nie powinny się powtórzyć

## Materiały

- `docs/sylar.md` – opis wersji UI CMC
- `docs/sylar-scripts.md` – skrypty i konwencje katalogów
