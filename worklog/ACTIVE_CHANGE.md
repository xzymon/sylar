# ACTIVE_CHANGE

<!--
Każda aktywna zmiana jako osobna sekcja:

## SYLAR-<yyMMdd>_<nr>

### Intencja
Do czego dążymy - zwięźle.

### Opis
Szczegóły - może być długi.
-->
## SYLAR-261228_1

### Intencja
wprowadzenie UIVersion v07, v08 i v09

### Opis
Zdiagnozowano, że należy wprowadzić nową wersję - tzn. v06 kończy się wraz z końcem transferOrdinalNumber == 66.
Zatem należy dodać i skonfigurować nową wersję: v07.
W trakcie przetwarzania obrazków okazało się, że konieczna jest też wersja v08: obowiązuje od transferOrdinalNumber == 67 i snapshotOrdinalNumber == 230.
Wersja v07 obejmuje zatem tylko początek transferu 67: zdjęcia 9852-9999 i (po przewinięciu licznika) 0001-0229.
Wersja v08 kończy się na transferOrdinalNumber == 69 i snapshotOrdinalNumber == 1097 - od 069_1098 obowiązuje v09.
