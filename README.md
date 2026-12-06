# Świąteczny śnieg (Fabric 1.21.4)

Mod kliencki: wokół ciebie spada śnieg (tylko tam, gdzie niebo jest odkryte - pod dachem i w jaskiniach nie sypie, w Netherze i Endzie też nie).

* Domyślny klawisz: **[** - otwiera okno ustawień (ten sam klawisz je zamyka).
* Klawisz zmienisz w: Opcje > Sterowanie > Klawisze > **Świąteczny śnieg**.
* W oknie: włącz/wyłącz śnieg oraz ilość: **Mało / Średnio / Dużo**.
* Ustawienia zapisują się w `config/xmassnow.json`.

## Budowanie

Repo ma gotowy GitHub Actions (`.github/workflows/build.yml`). Wrzuć całość do repo na GitHubie, wejdź w zakładkę **Actions**, otwórz ostatni przebieg `build` i pobierz **Artifacts** - w środku jest plik `.jar`
(bierz `xmassnow-1.0.0.jar`, bez `-sources`). Wrzuć go do folderu `mods` razem z Fabric API.
