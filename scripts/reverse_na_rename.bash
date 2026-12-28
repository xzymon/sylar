#!/bin/bash

# Ten skrypt zmienia nazwy plików w bieżącym katalogu - przywraca nazwy plików oznaczonych przez aplikację jako 'na'.
# Przetwarzane są pliki, których nazwa zaczyna się na 'na', kończy na '.png' i ma dokładnie 35 znaków.
# Z nazwy wycinane są początkowe 23 znaki - zostaje tylko ostatnich 12 znaków, a rozszerzenie .png jest zamieniane na .PNG.
# Przykładowo, plik na_v07_20261207T093752_067_9903.png zostanie przemianowany na 067_9903.PNG
# Pliki o nazwach niepasujących do wzorca są pomijane.
# Jeśli plik docelowy już istnieje - plik źródłowy nie jest ruszany (nic nie zostaje nadpisane).
#
# Użycie (w katalogu z plikami):
# $ bash $SYLAR_PROJECT_SCRIPTS_DIR/reverse_na_rename.bash

NAME_LENGTH=35
PREFIX_LENGTH=23

# Pliki niepasujące do wzorca nie mogą trafić do pętli jako dosłowny wzorzec
shopt -s nullglob

renamed=0
skipped=0

for file in na*.png; do
    if [ ! -f "$file" ] || [ "${#file}" -ne "$NAME_LENGTH" ]; then
        continue
    fi

    target="${file:PREFIX_LENGTH}"
    target="${target%.png}.PNG"

    if [ -e "$target" ]; then
        echo "Pomijam $file - plik $target już istnieje." >&2
        skipped=$((skipped + 1))
        continue
    fi

    if mv -- "$file" "$target"; then
        echo "$file -> $target"
        renamed=$((renamed + 1))
    else
        skipped=$((skipped + 1))
    fi
done

echo "Przemianowano: $renamed, pominięto: $skipped"
