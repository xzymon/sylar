# CHANGELOG

## Lista zmian (od najnowszej)

<!-- SYLAR-<yyMMdd>_<nr> - skrótowy opis; nowe wpisy dodawane na górę listy -->

- SYLAR-261228_1 – wprowadzenie UIVersion v07, v08 i v09, uzgodnienie skryptów imgc i dokumentacji z kodem Javy, skrypt reverse_na_rename.bash
- SYLAR-261227_1 – uzupełnienie kodu do przetworzenia wszystkich oczekujących plików w ramach wersji do v06 włącznie
- SYLAR-261225_1 – upgrade do Spring Boot 4.2.1, Gradle 9.9.4 i Javy 25, aktualizacja bibliotek
- SYLAR-261201_1 – zasady pracy z Claude Code w CLAUDE.md, katalog worklog/, dokumentacja w docs/

## Opisy zmian (od najstarszej)

<!-- pełne opisy przeniesione z ACTIVE_CHANGE.md; nowe dopisywane na koniec pliku -->

## SYLAR-261201_1

### Intencja
Ustalenie zasad współpracy z Claude Code i miejsc, w których śledzimy pracę oraz trzymamy dokumentację.

### Opis
- `CLAUDE.md`: nowa sekcja "Zasady pracy" - czysta gałąź przed zmianami, jawna akceptacja zmian w kodzie i dokumentacji, brak samodzielnych commitów, język i format commitów (`SYLAR-<yyMMdd>_<nr> <xyz> <opis>`), zasady prowadzenia `ACTIVE_CHANGE.md` i zamykania zmian w `CHANGELOG.md`, lista plików, których nie wolno ruszać bez pytania.
- Katalog `worklog/` z plikami `ACTIVE_CHANGE.md`, `CHANGELOG.md` (szkielet z listą zmian i pełnymi opisami) oraz `TODO.md` (lista TODO przeniesiona z `README.md`).
- Dokumentacja zebrana w `docs/`: `Readme.markdown` (biblioteka `io.nayuki.png`) przeniesiony do `docs/nayuki-png.md`, odnośnik w `README.md` poprawiony. W katalogu głównym zostają `README.md`, `CLAUDE.md` i `LICENSE`.
- Skill `.claude/skills/sylar-workflow/SKILL.md`: szkielet na procedury dla konkretnych zadań (do uzupełnienia).

## SYLAR-261225_1

### Intencja
Upgrade technologiczny

### Opis
Podnieść wersję Spring Boot do najaktualniejszej - na dzień 20261225 .
Podnieść wersje wszystkich powiązanych bibliotek do najaktualniejszej.
Podnieść wersję Javy z 21 do 25 (LTS).

## SYLAR-261227_1

### Intencja
Uzupełnienie kodu tak by móc przetworzyć wszystkie pliki oczekujące na przetworzenie

### Opis
Przetworzono - i dzięki przetworzeniu ustalono, że od 67 jest potrzeba wprowadzenia v07.
Tzn. v06 obowiązuje do końca 66.

## SYLAR-261228_1

### Intencja
wprowadzenie UIVersion v07, v08 i v09

### Opis
Zdiagnozowano, że należy wprowadzić nową wersję - tzn. v06 kończy się wraz z końcem transferOrdinalNumber == 66.
Zatem należy dodać i skonfigurować nową wersję: v07.
W trakcie przetwarzania obrazków okazało się, że konieczna jest też wersja v08: obowiązuje od transferOrdinalNumber == 67 i snapshotOrdinalNumber == 230.
Wersja v07 obejmuje zatem tylko początek transferu 67: zdjęcia 9852-9999 i (po przewinięciu licznika) 0001-0229.
Wersja v08 kończy się na transferOrdinalNumber == 69 i snapshotOrdinalNumber == 1097 - od 069_1098 obowiązuje v09.
