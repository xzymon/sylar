# ACTIVE_CHANGE

<!--
Każda aktywna zmiana jako osobna sekcja:

## SYLAR-<yyMMdd>_<nr>

### Intencja
Do czego dążymy - zwięźle.

### Opis
Szczegóły - może być długi.
-->

## SYLAR-261201_1

### Intencja
Ustalenie zasad współpracy z Claude Code i miejsc, w których śledzimy pracę oraz trzymamy dokumentację.

### Opis
- `CLAUDE.md`: nowa sekcja "Zasady pracy" - czysta gałąź przed zmianami, jawna akceptacja zmian w kodzie i dokumentacji, brak samodzielnych commitów, język i format commitów (`SYLAR-<yyMMdd>_<nr> <xyz> <opis>`), zasady prowadzenia `ACTIVE_CHANGE.md` i zamykania zmian w `CHANGELOG.md`, lista plików, których nie wolno ruszać bez pytania.
- Katalog `worklog/` z plikami `ACTIVE_CHANGE.md`, `CHANGELOG.md` (szkielet z listą zmian i pełnymi opisami) oraz `TODO.md` (lista TODO przeniesiona z `README.md`).
- Dokumentacja zebrana w `docs/`: `Readme.markdown` (biblioteka `io.nayuki.png`) przeniesiony do `docs/nayuki-png.md`, odnośnik w `README.md` poprawiony. W katalogu głównym zostają `README.md`, `CLAUDE.md` i `LICENSE`.
- Skill `.claude/skills/sylar-workflow/SKILL.md`: szkielet na procedury dla konkretnych zadań (do uzupełnienia).
