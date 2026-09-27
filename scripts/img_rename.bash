#!/bin/bash

# Ten skrypt zmienia nazwy plików w bieżącym katalogu.
# Przetwarzane są pliki o nazwach postaci IMG_WXYZ.PNG, gdzie WXYZ to dokładnie 4 cyfry.
# Prefix IMG zostaje zastąpiony przez podaną (opcją -i) liczbę składającą się z 3 cyfr.
# Przykładowo, dla -i 123 plik IMG_5678.PNG zostanie przemianowany na 123_5678.PNG
# Pliki o nazwach niepasujących do wzorca są pomijane.
# Jeśli plik docelowy już istnieje - plik źródłowy nie jest ruszany (nic nie zostaje nadpisane).

usage() {
    echo "Użycie: $0 -i <liczba_3_cyfrowa>"
    # Przykładowo:
    # $ cd /srv/http/resources/png/iPad/raw
    # $ cd 56 && bash $SYLAR_PROJECT_SCRIPTS_DIR/img_rename.bash -i 056 && cd ..
}

number=""

while getopts ":i:" opt; do
    case "$opt" in
        i) number="$OPTARG" ;;
        :) echo "Opcja -$OPTARG wymaga argumentu." >&2; usage >&2; exit 1 ;;
        *) echo "Nieznana opcja: -$OPTARG" >&2; usage >&2; exit 1 ;;
    esac
done

# Sprawdzenie, czy podano numer i czy składa się dokładnie z 3 cyfr
if [ -z "$number" ]; then
    echo "Nie podano wymaganej opcji -i." >&2
    usage >&2
    exit 1
fi

if [[ ! "$number" =~ ^[0-9]{3}$ ]]; then
    echo "Argument opcji -i musi składać się dokładnie z 3 cyfr (podano: '$number')." >&2
    usage >&2
    exit 1
fi

# Pliki niepasujące do wzorca nie mogą trafić do pętli jako dosłowny wzorzec
shopt -s nullglob

renamed=0
skipped=0

for file in IMG_[0-9][0-9][0-9][0-9].PNG; do
    digits="${file:4:4}"
    target="${number}_${digits}.PNG"

    if [ -e "$target" ]; then
        echo "Pomijam $file - plik $target już istnieje." >&2
        skipped=$((skipped + 1))
        continue
    fi

    mv -- "$file" "$target"
    echo "$file -> $target"
    renamed=$((renamed + 1))
done

echo "Przemianowano: $renamed, pominięto: $skipped"
