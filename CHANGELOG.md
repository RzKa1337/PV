# Changelog

Wszystkie istotne zmiany w projekcie Solar Tracker PRO.
Format oparty na [Keep a Changelog](https://keepachangelog.com/), wersjonowanie [SemVer](https://semver.org/).

## [Unreleased]
### Fixed
- Poprawna odmiana liczby dni w ręcznych odczytach („brakuje jeszcze 1 dnia”, „1 dzień” zamiast „1 dni”), także po angielsku („1 day”).
- Wartości z częścią dziesiętną: „8,5 roku” i „około 2,5 dnia autonomii” zamiast „8,5 lat” i „2,5 dni”.
- Ręczne odczyty bez pogody historycznej liczą doby w strefie czasowej lokalizacji instalacji (z zapisanej prognozy), a nie telefonu.
- Gałąź główna repozytorium zawiera znów wydania v0.23.0 i v0.24.0 (wcześniej były tylko w znacznikach wydań).

## [v0.24.0] - 2026-12-21
- Pulpit i Na żywo pokazują bieżącą moc z oznaczeniem źródła. Wykres dnia pozwala wybrać godzinę.
- Poprawiono prognozę od chwili obecnej, obsługę północy, odczyty symulatora, zapis pogody i pobieranie aktualizacji.
- [Raport audytu](https://github.com/RzKa1337/PV/blob/v0.24.0/docs/AUDYT_2026-12-21.md)

## [v0.23.0] - 2026-12-21
### Fixed
- Prognoza produkcji wykorzystuje dane co 15 minut również przy brakach w danych godzinnych.
- Obliczenia cienia uwzględniają przeszkody przy skrajnych panelach. Straty energii na ekranie zacienienia są przeliczane po zmianie pogody.
- Po odrzuceniu tokena przez GitHub (HTTP 401) aplikacja ponawia próbę pobrania publicznej aktualizacji bez tokena.
- Ręczne odczyty obsługują daty z dopiskiem „r.” i informują o błędzie zapisu.

### Added
- **Narzędzia → Produkcja: ręczne odczyty rzeczywistej produkcji.** Wpisujesz energię z falownika lub licznika za zakończony dzień albo okres (do 366 dni), a aplikacja porównuje ją z modelem dla tych samych dni. Model liczy na godzinowej pogodzie historycznej Open-Meteo (archiwum, bez klucza, z pamięcią podręczną); dni bez niej są porównywane z typowym miesiącem albo bezchmurnym niebem i wyraźnie tak opisane. Współczynnik instalacji (rzeczywista / model) pojawia się dopiero od 14 dni z pogodą historyczną i tylko gdy mieści się w 0,4–1,6; aplikacja nie stosuje go jeszcze w prognozach. Odrzucane są odczyty niemożliwe (np. Wh wpisane jako kWh), nakładające się okresy i dzień dzisiejszy. Stan: testy JVM (rdzeń i repozytorium, w tym prawdziwa odpowiedź archiwum), build i lint; ekran nie był jeszcze oglądany na telefonie.

## [v0.22.0] - 2026-10-12
### Added – prognoza probabilistyczna
- **Zakres 80 % produkcji z ~40 scenariuszy pogody** (Open-Meteo Ensemble, DWD ICON-EPS; awaryjnie ECMWF ENS), 7 dni:
  - każdy scenariusz przechodzi przez ten sam silnik PV co prognoza główna (kalibracja, zacienienie, limit falownika);
  - godziny: P10–P90 na wykresie Radaru (jasne pasmo) i w szczegółach godziny;
  - dni: zakres kWh pod każdym dniem; dziś/jutro w Centrum energii („Zakres 80%” zamiast min./maks. z reguł);
  - energia dnia liczona osobno dla każdego scenariusza, dopiero potem zakres (bez sztucznego poszerzania);
  - pewność dnia ze zgodności scenariuszy zamiast reguł „horyzont” i „zmienne zachmurzenie”.
- **Sprawdzanie zakresu na pomiarach:** prognoza „dzień naprzód” zapisuje swój zakres; w „Trafności prognozy” widać,
  w ilu godzinach pomiar z falownika mieścił się w zakresie (cel ok. 80 %).
- **Nasłonecznienie co 15 minut na 48 h** (ICON-D2 / AROME w Europie Środkowej): przelotne chmury trafiają we właściwy
  kwadrans zamiast rozmywać się na całą godzinę.

### Notes
- Ensemble pobierany najwyżej co 3 h (~0,2–0,4 MB), kopia do 24 h. Bez niego (offline, > 7 dni) – zakres jak dotąd.
- Baza danych v6 (kolumny zakresu w tabeli prognoz); dotychczasowe dane zostają.
- Szczegóły: [docs/RADAR_FORECAST.md](docs/RADAR_FORECAST.md), [docs/PV_MODEL.md](docs/PV_MODEL.md).

## [v0.21.1] - 2026-10-12
### Fixed
- Pasek nawigacji: nazwa wybranej zakładki nie jest już ucinana („Pulpi” → „Pulpit”). Przy 9 zakładkach długie nazwy rysowane są mniejszą czcionką, aby się zmieściły (najwyżej o 30% mniejszą).

## [v0.21.0] - 2026-10-10
### Added – wygląd premium i tła ze zdjęciami
- **Zdjęcia słonecznych miejsc w tle każdej zakładki:**
  - źródło: Wikimedia Commons, bez klucza API, tylko kategoria „Quality images”;
  - licencje CC0, domena publiczna, CC BY lub CC BY-SA; autor i licencja w pasku u góry, dotknięcie otwiera stronę zdjęcia;
  - miejsca: Santorini, Amalfi, Didim/Altınkum, Wyspy Kanaryjskie, Andaluzja, Palermo, Atakama, farmy PV i inne;
  - jeden zestaw na wszystkie zakładki: przełączanie zakładek nie losuje ponownie, a **„Zmień scenerię”** losuje nowy zestaw;
  - zdjęcie dobierane do pory dnia w wybranej lokalizacji (świt, dzień, popołudnie, zachód, noc). To tylko dekoracja, nie informacja o pogodzie;
  - pamięć podręczna na telefonie (do 40 MB), działa też offline; na sieci komórkowej mniejsze zdjęcia;
  - bez sieci i przy pierwszym uruchomieniu – wbudowane ilustracje;
  - zdjęcia można wyłączyć w Ustawieniach → Tło aplikacji.
- **Nowy wygląd:**
  - paleta granat, petrol, turkus i złoto;
  - półprzezroczyste karty z delikatną ramką;
  - półprzezroczysty pasek nawigacji ze złotym podświetleniem aktywnej zakładki;
  - nagłówki ekranów na bieżącym zdjęciu;
  - status aktualizacji pogody w pasku u góry.
- **Pulpit:** aktualna moc w W na zdjęciu, łuk z procentem mocy nominalnej i poświata proporcjonalna do mocy (w nocy brak); do tego energia dziś, prognoza dnia i moc za 1, 2 i 3 h. Wszystko oznaczone jako szacunek.
- **Animacje:**
  - jednorazowe, powolne przybliżenie zdjęcia;
  - płynne przejścia zdjęć i zakładek;
  - pojawianie się kart;
  - rysowanie wykresów;
  - płynna zmiana wartości mocy.

  Wszystkie są wyłączone przy systemowym „Usuń animacje”.
- Szczegóły: [docs/SCENERY.md](docs/SCENERY.md).

### Added
- Zakładka Miesiące: kolumna **Temp.** w tabeli – średnia temperatura powietrza w każdym miesiącu (i średnia roczna) dla wybranej lokalizacji, z wieloletnich danych archiwalnych Open-Meteo (ERA5); bez danych dla lokalizacji – przybliżone średnie dla Polski centralnej, wyraźnie opisane. To średnie z lat ubiegłych, nie prognoza.

### Fixed
- Miesiąc bez temperatury w danych archiwalnych nie dostaje już zmyślonej wartości 10 °C – zostaje pusty („–”), a model używa wtedy temperatury z prognozy, a bez niej przyjmuje typową stratę temperaturową zawartą w PR.

## [v0.20.0] - 2026-10-09
### Fixed – półkula południowa
- Gdy panele są skierowane od równika (np. domyślne 180° = południe w Chile czy Australii), zakładka Miesiące wyjaśnia, dlaczego najlepszy kąt wychodzi 0° (słońce świeci z drugiej strony), pokazuje wynik dla paneli zwróconych do równika (najlepszy stały kąt, kWh, zysk %) i ma przycisk ustawienia azymutu; Ustawienia pokazują ostrzeżenie i przyciski N/NE/NW. Porównanie z trackerem było poprawne – tracker nie zależy od kierunku paneli stałych.

## [v0.19.0] - 2026-10-09
### Changed – wyszukiwanie miejsc „jak w mapach”
- Podpowiedzi bez klucza z **Photon / OpenStreetMap**: pustynie, góry, jeziora, regiony, ulice, adresy i obiekty (np. „atacama” → Desierto de Atacama, Chile), wyniki bliżej obecnej lokalizacji wyżej; gdy Photon nic nie znajdzie – Open-Meteo.
- **Szukaj dokładniej** (przycisk pod wynikami i przy braku wyników, oraz „Szukaj” na klawiaturze): pełne zapytanie w Nominatim w języku aplikacji („Atakama, Chile”, „Pustynia Atakama”, adresy, kody pocztowe) połączone z podpowiedziami.
- **Współrzędne i linki do map** wpisane w pole: „52.23, 21.01”, „24.5S 69.25W”, stopnie-minuty-sekundy, `geo:`, wklejony link Google Maps / OpenStreetMap.

## [v0.18.0] - 2026-10-09
### Changed – dokładniejszy model produkcji PV (`docs/PV_MODEL.md`)
- Rozproszona z nieba: Hay–Davies (składowa okołosłoneczna) zamiast izotropowej – wyższa, realistyczna POA paneli zwróconych do słońca w pogodne dni; ta sama funkcja w estymatorze i w silniku strat.
- Prognoza godzinowa w obrębie godziny: interpolacja indeksu czystego nieba i udziału rozproszonej między środkami godzin, zastosowana do irradiancji czystego nieba danej chwili – bez skoków co pełną godzinę i bez wiązki „na złym kącie” o wschodzie/zachodzie; energia godziny zachowana; temperatura i wiatr interpolowane; indeks ograniczony do 1,2.
- Temperatura ogniw: Faiman z wiatrem z prognozy (NOCT bez wiatru); współczynnik γ z karty katalogowej; straty kąta padania (ASHRAE IAM) dla wiązki. Typowe straty temperaturowe i kątowe są wyjęte z rocznego PR, więc suma roczna (i kalibracja) się nie zmienia. Wiatr liczony raz (usunięty drugi mnożnik w prognozie krótkoterminowej).
- Limit falownika (clipping) w ustawieniach: Ustawienia → Moduły i falownik (γ, limit AC).
- Na żywo: karta „Najbliższa godzina i dziś” – moc +5/+15/+30/+60 min, maksimum dziś z godziną, energia od północy i do końca dnia (całka mocy, krok 5 min; odświeżane co minutę w tle), temperatura ogniw i powietrza, GHI/DNI/DHI, czas pobrania prognozy i ostrzeżenie o nieaktualnych danych (> 3 h).
- Testy: `PvPhysicsTest` (wartość referencyjna Hay–Davies liczona ręcznie, noc / wschód / południe / zachód, orientacje, temperatura, wiatr, γ, clipping, IAM, jednostki W→kWh, DST 23/25 h, ciągłość na granicy godzin), `LiveOutlookTest`, zapis γ i limitu.
### Added – wyszukiwanie miast z podpowiedziami
- Ustawienia → Lokalizacja: podpowiedzi podczas pisania (po ~300 ms przerwy, od 2 znaków), nazwa z regionem i krajem, pogrubiony dopasowany fragment (bez względu na polskie znaki), stany ładowania / brak wyników / brak internetu / limit z „Spróbuj ponownie”, anulowanie nieaktualnych zapytań i pamięć wyników (10 min). Współrzędne zawsze od dostawcy.
- Dostawcy: Google Places API (New) – Autocomplete + Place Details (`location,formattedAddress`, sesje) gdy skonfigurowano klucz (zaszyfrowany w Android Keystore albo `MAPS_API_KEY` przy budowaniu; nagłówki ograniczenia do aplikacji Android); bez klucza i zapasowo Open-Meteo Geocoding; Nominatim tylko po „Szukaj” (adresy, kody). Dokumentacja: `docs/GOOGLE_PLACES_SETUP.md`.
- „Ostatnio wybrane” miejsca (do 6, z usuwaniem), karta aktualnej lokalizacji (nazwa, region, współrzędne, wysokość, źródło); ręczne współrzędne zwinięte jako opcja awaryjna. Pulpit pokazuje region/kraj przy lokalizacji.

### Changed – wygląd
- Pełny zestaw kolorów motywu jasnego i ciemnego (ciemny grafitowo-granatowy z bursztynowym akcentem; wszystkie odcienie kart ustawione – wcześniej część brała fioletowe wartości domyślne Material), skala typografii (pogrubione nagłówki i wartości).
- Ikony Material zamiast emoji: pogoda (Pulpit, Radar – jeden zestaw `WeatherIcon`), schemat przepływu energii i nagłówek LIVE, statusy diagnostyki i ostrzeżenia (`StatusLabel`: ikona + tekst + kolor, kolor nigdy jedynym sygnałem), nagłówki kart (`SectionHeader`).
- Pulpit: najpierw produkcja – karta z aktualną mocą (duża wartość, pasek udziału w mocy szczytowej), dziś i prognozą dnia; potem pogoda, wykres mocy, słońce (zamiast czterech osobnych kafelków).

## [v0.17.0] - 2026-10-09
### Added – wygląd: słoneczne miejsca
- Nagłówki zakładek na ilustracjach słonecznych miejsc (wektorowe, rysowane w aplikacji – bez pobierania zdjęć, ostre na każdym ekranie, kilka kB): **Kąty** – Dolomity, **Miesiące** – lawendowe pola Prowansji, **Energia** – Toskania, **Narzędzia** – pustynia Atakama z panelami, **Ustawienia** – Santorini, **Analiza zacienienia** – Algarve. Tytuł i podtytuł zostają zwykłym tekstem (czytniki ekranu, tłumaczenia), podpis „Ilustracja · …” mówi, że to grafika, a nie zdjęcie.
- Nowa ikona aplikacji: słońce z poświatą nad panelem PV na tle wschodu słońca (ikona monochromatyczna Androida 13+ bez zmian).

### Added – porównanie z trackerem
- Zakładka **Miesiące**: karta „A gdyby był tracker?” – te same panele na obecnej stałej konstrukcji, przy zmianie kąta co miesiąc, na trackerze 1-osiowym (pozioma oś N–S, ±60°) i 2-osiowym: energia roczna i miesięczna, zysk w kWh i %. Ten sam model co reszta aplikacji (`PvEstimator.trackerComparison`, geometria trackera wspólna z `PvSimulationEngine` – `trackerSurfaceOrientation`). Szacunek bez zużycia silników, pozycji wiatrowej i cieni między rzędami.

## [v0.16.0] - 2026-10-09
### Added – kąt zmieniany co miesiąc
- Zakładka **Miesiące**: najlepszy kąt paneli na każdy miesiąc (co 1°, 0–90°), energia w każdym miesiącu, roczna suma przy zmianie kąta co miesiąc w porównaniu z obecnym stałym kątem i z najlepszym stałym kątem na cały rok (zysk w kWh i %). Ten sam model co reszta aplikacji (`PvEstimator`: orientacja, moc, pogoda/klimat) – szacunek, nie pomiar.

## [v0.15.2] - 2026-10-08
### Changed – wygląd zakładki Radar
- Karta „teraz” z gradientem zależnym od nieba (słońce, chmury, opady, noc) i dobranym kontrastem tekstu.
- Wykres PV: oś mocy z wartościami, etykiety godzin/dni w dokładnych miejscach, zacieniona noc, wypełnienie pod krzywą oczekiwaną, punkty pomiarów, wyraźny znacznik „teraz” i wybranej godziny.
- Lista godzinowa: pasek produkcji względem najlepszej godziny dnia.

## [v0.15.1] - 2026-10-08
### Changed – zakładka Radar
- Nowy wygląd: karta „teraz” (pogoda + PV teraz vs oczekiwane + jakość danych), alerty jako kolorowe paski, kafelki „Dziś”, mapa radaru z zaokrągleniem, godziną klatki na mapie, odtwarzaniem i legendą skali, wykres z osią czasu i znacznikiem „teraz”, lista godzinowa dzień po dniu z ikonami pogody, karty kolejnych dni, trafność zwinięta.
- Szybkość: raport godzinowy przeliczany najwyżej co 5 min (lub po nowej pogodzie / zmianie zakresu, którego nie obejmuje), bez podwójnych obliczeń; trafność z bazy czytana najwyżej co godzinę; zmiana zakresu 24 h / 48 h / 4 dni bez przeliczania; warstwy radaru trzymane dla każdej klatki (przełączanie bez przeładowania i migania); lista godzinowa pokazuje jeden dzień (zamiast setek wierszy).

## [v0.15.0] - 2026-10-08
### Added – Radar i prognoza PV
- Zakładka **🌦️ Radar**: radar opadów RainViewer na mapie OSM (klatki, odtwarzanie, wiek danych, NA ŻYWO / DANE NIEAKTUALNE / Z PAMIĘCI / NIEDOSTĘPNY), link do Windy, pogoda teraz, dzisiejsza prognoza PV (kWh, szczyt, wschód/zachód, wyprodukowano/oczekiwano do teraz, wydajność), najlepsze i najgorsze godziny, nadchodzące opady z wpływem na PV, alerty, wykres PV oczekiwanej vs rzeczywistej ze szczegółami godziny, wilgotność i temperatura, lista godzinowa 24 h / 48 h / 7 / 14 dni, kolejne dni z pewnością, trafność prognozy.
- Open-Meteo: punkt rosy, temperatura odczuwalna, prawdopodobieństwo opadu, deszcz, śnieg, kierunek wiatru, kod pogody; strefa czasowa lokalizacji (`timezone=auto`).
- `Psychrometrics` (punkt rosy, wzór Magnusa), `HourlyPvForecastEngine` (godzina po godzinie z pochodzeniem danych), `RadarProvider` / `RainViewer`.

## [v0.14.1] - 2026-10-08
### Fixed
- Pogoda: nagłówek „zachmurzenie 100%” przy niebie z cienkimi chmurami wysokimi (cirrus). Open-Meteo `cloud_cover` liczy każdą chmurę w każdej warstwie; nagłówek i ikona opisują teraz niebo według prognozowanego nasłonecznienia (indeks czystego nieba, którego i tak używa model PV), a zachmurzenie całkowite jest pokazane obok warstw chmur.
- Diagnostyka (porównanie model–pomiar, „Co się stało?”, „Dlaczego…?”): chmury oceniane po zasłonięciu słońca (1 − indeks czystego nieba), nie po zachmurzeniu całkowitym – cienkie chmury wysokie nie są już podawane jako przyczyna niskiej produkcji.

## [v0.14.0] - 2026-10-08
### Added – Anenji Forensic Analyzer v2 (tylko odczyt)
- Pochodzenie surowe każdej próbki (`RawRef`: plik, linia, pola, czas surowy, rejestry), `TelemetrySample` ze źródłem/jakością/pewnością, `TimeSeriesEngine` 1 min…90 dni bez interpolacji.
- Tryb walidacji rejestrów (`ValidationMode`, `ReferenceCodec`): porównanie z wyświetlaczem falownika; VERIFIED tylko po ≥ 3 zgodnych odczytach z urządzenia przy różnych wartościach.
- `SystemBaselineEngine`, `ForensicAnomalyDetector` (PV, bateria, falownik, sieć z zanikiem sieci, komunikacja), `AnenjiCorrelationEngine`, `EvidenceGraph`, `RootCauseAnalyzer`, `ConfidenceEngine`, `EnergyImpactCalculator`, `ForensicDiagnosisBuilder` (osobna pewność zdarzenia i przyczyny).
- `IncidentReconstructor` (−60…+60 min), `ForensicPeriodAnalyzer` (24 h/7/30/90 dni/własny, ranking), `LongTrendAnalyzer` (90 dni), `ConfigurationForensics`, „Dlaczego…?” o restart i wyższe zużycie.
- Ekran **Centrum → Co się stało?** z drążeniem Diagnoza → Dowody → Dane → Surowe → Rejestry → Źródło; eksport `ANENJI_FORENSIC_PACKAGE.zip`.
- 9 scenariuszy SYMULOWANYCH z oczekiwanymi diagnozami; `ANENJI_REAL_DEVICE_VALIDATION.md` (testy 1–10).
### Changed
- Centrum: przycisk „Co się stało?” pod sekcją LIVE (odczyty na żywo zostają na pierwszym ekranie).
### Fixed
- Import: separator CSV z linią komentarza na początku; numery linii liczone od oryginału.

## [v0.13.0] - 2026-10-08
### Added – Anenji Deep Analyzer (tylko odczyt)
- `core/anenji`: import logów CSV/JSON/TXT (`LogImporter` – format, kolumny, jednostki, znaczniki czasu, duplikaty, brakujące dane, podejrzenie kW), snapshot ustawień (`AnenjiSettingsSnapshot`, NOT_AVAILABLE bez zweryfikowanych rejestrów, UNVERIFIED z logu/aplikacji) i porównanie w czasie (`AnenjiSettingsDiff`), dziennik zdarzeń z analizą powtarzalności i przyczyn (`AnenjiEventLog`), komunikacja (`AnenjiCommunicationAnalyzer`), trendy 1 h…1 rok (`TrendAnalyzer`), doradca konfiguracji (`AnenjiConfigurationAdvisor`), „co się stało?” (`IncidentAnalyzer`), „dlaczego?” (`WhyAnalyzer`, deterministyczny), `SystemHealthEngine` (wyjaśnialne potrącenia), raport `ANENJI_FULL_DIAGNOSTIC_REPORT` (JSON/CSV/PDF).
- Ekran **Centrum → Analiza Anenji**; snapshoty przechowywane w telefonie; historia v5 oznacza wiersze z symulatora (dane REAL/SIMULATED rozdzielone w analizie).
### Fixed
- Wykrywanie separatora CSV liczyło przecinki w cudzysłowach (log rejestrów z nazwą „Kod błędu (u32, …)”).
### Added
- PV Reality & Diagnostics (`core/diagnostics`): `PvRealityEngine` (teoretyczna → straty → oczekiwana → rzeczywista + niewyjaśniona, pewność), `PvDiagnosticEngine` (PV Doctor: 14 typów diagnoz z ważnością, pewnością, dowodami, wpływem i zaleceniem), `SoilingDetector` (dni pogodne + poprawa po deszczu), `DegradationAnalyzer` (metoda rok-do-roku), `MpptAnalyzer` (porównanie z modelem i z pozostałymi MPPT), `ConversionEfficiency`.
- Łańcuch strat: krok AOI (ASHRAE IAM, b₀ = 0,05) i MPPT (`LossProfile.mpptEfficiency`).
- `DataKind.SIMULATED` – dane symulatora nie są już oznaczane jako pomiar.
- Jakość każdego rejestru (VERIFIED/UNVERIFIED/SUSPECTED/INVALID, zakresy fizyczne) i log surowych rejestrów z każdego odczytu (także przekroczeń czasu) z eksportem CSV/JSON – tylko odczyt.
- PV Radar (`PvRadarBuilder`): TERAZ, +5, +15, +30 min, +1, +2, +3, +6 h z pewnością, wpływem chmur i energią; wykrywanie spadków przez chmury (bez mylenia z zachodem), z jawną rozdzielczością godzinową.
- Misje energetyczne (`EnergyMissionPlanner`) na scenariuszach bezpieczeństwa energetycznego: przetrwaj noc, autokonsumpcja, ochrona baterii, chłodnia, agregat, koszt sieci.
- Rdzeń + testy (bez ekranu): optymalizator rozmieszczenia paneli na dachu (`PanelLayoutOptimizer`), harmonogram kąta z ograniczeniami (`TiltScheduleOptimizer`), bezpieczeństwo wiatrowe (`PvWindSafetyEngine`), symulator „co jeśli” (`WhatIfSimulator`); porywy wiatru z Open-Meteo.
- Ekran **Centrum → Diagnostyka PV**; baza historii v4 (miesięczny wskaźnik wydajności do analizy degradacji).
### Fixed
- `PvPerformanceAnalyzer`: małe straty (< 0,05%) były pomijane, przez co suma rozkładu nie równała się różnicy (test regresyjny).
- Reguła śniegu zduplikowana w `WeatherEffects` i `PvSimulationEngine` – jedna wspólna funkcja.

## [v0.12.0] - 2026-10-07
### Security
- Audyt bezpieczeństwa (`docs/SECURITY_AUDIT.md`): CI z minimalnymi uprawnieniami (zapis tylko w zadaniu `build`), akcja emulatora przypięta do SHA, generator klucza podpisu blokowany w publicznym repozytorium, test regresyjny odrzucania poleceń zapisu do falownika (Modbus i PI30).
### Changed
- Pulpit: przebudowana karta pogody – nagłówek z dużą temperaturą, kompaktowe „pigułki” (wiatr, wilgotność, opady, UV w kolorach WHO z nazwą poziomu), pasek „Słońce wg prognozy”, warstwy chmur i paski produkcji dziś/jutro względem czystego nieba; czas prognozy i atrybucja w jednej stopce.
- Pulpit: gdy falownik nie jest podłączony, zamiast sześciu pustych kafelków pokazywana jest jedna podpowiedź konfiguracji + szacunki modelu; karta bezpieczeństwa energetycznego tylko przy skonfigurowanej baterii lub falowniku.

## [v0.11.0] - 2026-10-07

### Added
- Dashboard: cloud impact on today's and tomorrow's production ("X kWh zamiast Y kWh przy czystym niebie, chmury −Z%")
- SOC estimated from the resting battery voltage (± uncertainty) when the inverter does not report SOC; used by energy security with reduced confidence
- Cold-room power schedule editor in Konfiguracja
- **English UI** (Ustawienia → Język / Language: Polski – default, English, Systemowy): bottom navigation, all screen titles, Pulpit, Live, Kąty, Miesiące, Energia, Centrum energii (main page, Analizy, Konfiguracja, main labels of Analiza zacienienia), Narzędzia, Ustawienia, Aktualizacje and the home-screen widget. Texts live in `res/values` (Polish) and `res/values-en`; numbers, months and dates follow the chosen language. The choice applies immediately (the screen is rebuilt)
- **System Back button no longer closes the app**: it first closes an open sub-page (Centrum → Zacienienie/Konfiguracja/Analizy, map drawing/picking, a non-default tool) and then returns to the previously visited tab; on Pulpit with no history a second press within 2 s exits

### Known gaps (English UI)
- Still Polish in English mode: texts generated in `:core` (Solar Advisor questions/answers, alerts and their details, health/EMS/daily-report explanations, forecast bases, telemetry issue and link-error names, inverter link/protocol names, feature-lock reasons, SOC milestone and 72 h day labels), the obstacle editor dialog, detailed data lines of Analiza zacienienia, notifications (updates, daily report) and the PDF/CSV export
- Currency stays "zł" (PLN)

### Changed
- CI runners pinned to ubuntu-24.04 (ubuntu-latest moves to Ubuntu 26 on 2026-10-19)

## [v0.10.0] - 2026-10-06

### Added
- **Anenji read-only telemetry validation**: physical ranges, P≈U×I consistency, SOC/voltage jump detection, zero PV in sunshine, stale and frozen data; rejected values shown as BŁĘDNE (INVALID) and kept out of history, calibration and forecasts; link error classes (timeout, CRC/frame, device rejected, connection), reconnects and read statistics; SMG register catalogue (REAL_DEVICE_VALIDATION_REQUIRED) with raw register checks
- **AutoCalibration 3.0**: learned per sky condition (clear/partly/overcast/rain/snow), sun elevation, hour and month with shrinkage and confidence; excludes faults, link loss, invalid data, clipping, PV off, low sun, heavy shading; MAE/RMSE/bias before vs after on held-out days; used by the PV forecast
- **Forecast vs actual**: 5 min / 15 min / 1 h / day-ahead and day/week/month aggregation, R², today's accuracy, live forecast/actual/error
- **Energy security** ("czy wystarczy energii?"): SOC at 21:00, 00:00, 03:00, 06:00, 08:00 with range, time to minimum SOC, security %, risk and shortage warning
- **72 h outlook**: today/tomorrow/+2/+3 with PV, load, battery, balance, SOC min/max, risk and confidence
- **Cold room** (cooling load) model with compressor duty cycle; added to the load forecast until measured history exists
- **Mobile PV**: vehicle dimensions, panel layout validation, energy for headings 0–359°, best parking heading, tilt × heading
- **Tilt optimizer** (Narzędzia → Kąt paneli): best static, daily and monthly tilt; movable-rack model (no actuator control)
- **PV performance**: expected vs actual with estimated loss shares
- **Predictive alerts**: battery depletion, over-temperature, communication loss, forecast deterioration, unexpected load, clipping, charging and voltage anomalies, unusually low PV
- **Daily report** (Analizy + evening notification) and **digital twin**
- Dashboard: energy security, PV now/today, load, SOC, forecast accuracy, Anenji status
- Synthetic fixtures for Anenji registers and day profiles

## [v0.9.0] - 2026-10-05

### Added
- EMS settings (Centrum → Konfiguracja): flexible loads (power, run time, time window, surplus only) and generator (power, start/stop SOC, minimum run, fuel use); Analizy shows start times per load and generator runs with fuel estimate. Recommendations only – nothing is switched
- Weather: wind, humidity, precipitation, snow depth and visibility from Open-Meteo; forecasts include wind cooling and drop to zero under forecast snow on the panels; dashboard shows the extra fields and a snow warning
- Forecast accuracy: hour-ahead and day-ahead PV forecasts are stored and compared with measured production (30 days: MAE, RMSE, MAPE, bias); hours with data gaps and night hours are excluded

## [v0.8.0] - 2026-10-05

### Added
- **PV loss chain** (`PvSimulationEngine`): POA (+bifacial rear), Faiman cell temperature with wind, snow cover, soiling, shading, mismatch, degradation, DC wiring, inverter efficiency/self-consumption, clipping, AC wiring; fixed, 1-axis and 2-axis trackers; performance ratio
- Forecast accuracy (MAE, RMSE, MAPE, bias) and **AutoCalibration 2.0** (yield, temperature coefficient, soiling trend, forecast bias, clipping) with change history and rollback
- **PV Health Score** 0–100 with deductions backed by evidence and an explicit "not assessed" list; **predictive warnings** (efficiency drop, PV voltage drift, inverter temperature, night load, recurring fault codes, link quality, string imbalance) labelled ANOMALY vs FAULT
- **Battery chemistry** (LiFePO4, Li-ion, AGM, GEL, lead acid, custom): resting-voltage SOC (ESTIMATED, UNKNOWN under load), Peukert and cold capacity, charge temperature limits, cycle life vs DoD, ageing/SOH, time to full/minimum, capacity estimate from history
- **Economics**: payback (simple and discounted), NPV, ROI, LCOE, storage cost, generator savings
- **EMS** (recommendations only, no device control): battery-first dispatch with grid/off-grid/generator, surplus and deficit windows, flexible load scheduling, rest-of-day and 7-day balance
- **Tools tab**: PV designer (string sizing from datasheet values), clear-sky yield and optimal tilt, location comparison, vehicle mode (energy, range, best parking heading)
- **Energy Center → Analizy**: health, warnings, EMS decisions, history day/week/month/year/lifetime with self-consumption, autarky and data completeness
- Export to CSV, JSON and PDF via the system file picker
- FREE/PRO feature access layer (`FeatureAccessManager`) separate from UI; no billing in this build, all features unlocked and stated as such
- Docs: ARCHITECTURE, CALCULATIONS, TESTING, ROADMAP, API

### Changed
- CI: GitHub Actions updated to Node 24 versions (checkout v6, setup-java v5, setup-gradle v5, upload-artifact v6)

## [v0.7.0] - 2026-10-05

### Added
- Home-screen widget: model PV power now (estimate/forecast label), today's expected and remaining production, last inverter reading (shown as current only when < 15 min old), sunrise/sunset; cached weather only, refresh every 30 min, when leaving the app and with ⟳

## [v0.6.1] - 2026-10-05

### Added
- Settings → Lokalizacja: search a city, address or postcode and pick the result (coordinates and elevation filled in automatically)

## [v0.6.0] - 2026-10-05

### Added
- **Anenji 6.2 kW 48 V integration** (ANJ-6200W-48V, RS232): Modbus RTU with the community-documented SMG register map and the PI30 ASCII variant, over a TCP RS232 bridge, a Modbus TCP gateway or a USB-RS232 cable (OTG); simulator clearly labelled as test data. REAL DEVICE VALIDATION REQUIRED – see `ANENJI_INTEGRATION.md`
- Brand-independent inverter architecture: `InverterProvider`, `InverterRepository`, `InverterConnectionManager` (polling, back-off, OFFLINE after failures, STALE/LAST KNOWN data never shown as live, duplicate/out-of-order rejection), `InverterDataMapper`, `InverterTelemetry`, read-only `InverterCommandService`
- Data quality labels everywhere: MEASURED, CALCULATED, ESTIMATED, FORECAST, STALE, LAST KNOWN, N/A (with reason), UNKNOWN
- **Energy Center** tab: connection status, LIVE telemetry, real energy flows (PV→load/battery/grid, battery→load, grid→load/battery), production vs model with likely causes, gradual model calibration (median, outlier rejection, confidence), short-term (+5 min … +6 h) and today/tomorrow forecasts with ranges, SOC prediction (1 h, 3 h, 21:00, midnight, 07:00, charging start/end, minimum SOC time), shading summary, grouped alerts with notifications, rule-based Solar Advisor answering only from data
- Local telemetry history (SQLite): 30 s rows, 15 min summaries, calibration samples, automatic pruning; energy integrated from power without bridging link gaps
- **Shading analysis** (`SHADING_ANALYSIS.md`): location by city/address/postcode or map tap with accuracy and confirmation; OpenStreetMap buildings/trees/chimneys/masts/walls (Overpass) with height source (map tag, storeys estimate, user measured/estimated, UNKNOWN – never invented); Copernicus DEM terrain horizon; ray-traced shade per panel and bypass group with string/MPPT model; shadow start/end, obstacle, panels, energy loss; 360° horizon chart, hourly chart, map layers with current and selected-time shadows, time slider, obstacle editor with history, monthly/yearly losses, confidence score and missing-data list; offline cache
- Shading is included in the PV model, forecasts, model comparison and anomaly detection (PV underperformance, possible PV fault, expected shading, unexpected load, abnormal SOC, inverter offline, battery/inverter limits, inverter faults)

### Changed
- Update check: HTTP 403/429 now shows GitHub's reason (e.g. token without Contents permission, with instructions) instead of a generic message
- The updater's GitHub token is stored encrypted with an Android Keystore key (plaintext from v0.5.0 is migrated)

## [v0.5.0] - 2026-10-05

### Added
- Automatic updates from GitHub releases (Settings → Aktualizacje): configurable repository, stable/beta channel, check interval (6 h – weekly or manual), auto-download, Wi-Fi only, optional auto-install (Android 12+), optional read-only token for private repositories (stored only on the phone, excluded from backups)
- Downloads resume after interruptions (HTTP Range), show progress and retry with exponential back-off; can be cancelled, snoozed (24 h) or skipped
- Verification before installation: SHA-256 from the release's `SHA256SUMS`, package name, newer versionCode, version matching the release and signing certificate identical to the installed app; unverified files are deleted
- Installation through the system PackageInstaller (atomic), restart notification after the update
- Settings backup before installing; restored automatically when the new version crash-loops or loses them; such versions are marked bad and not offered again
- Persistent update log viewable in the app
- CI: release APK signed with a key from GitHub Secrets (`docs/RELEASE_SIGNING.md`, one-time key generation workflow); releases publish `SolarTrackerPRO-<tag>-universal.apk`, `SHA256SUMS` and the certificate digest

### Fixed
- Live Solar emulator test no longer fails on a single late tick of a busy emulator (all seconds are still required)

## [v0.4.0] - 2026-10-05

### Added
- Live Solar tab: sun position and all dependent values recomputed locally every second while the screen is visible (clock synchronised to the system second, no drift)
- Azimuth, elevation, zenith, hour angle, declination, air mass (elevation-corrected), angle of incidence, geometric utilisation, POA/GHI/DNI/DHI, cell temperature, time to sunrise/sunset
- Modelled PV power ("Szacowana moc PV", never presented as a measurement), irradiance source label
- Sun position compass, today's sun path chart, LIVE card, "Energia teraz" with battery flow/SOC and animated energy flow
- Optional elevation above sea level (GPS altitude or manual)
- Instrumented test watching the Live screen for 3 minutes on an Android emulator in CI (state stream + screen via UiAutomator)
- `SecondTicker` back-fills seconds missed during a short stall (≤ 5 s)

### Changed
- `SolarCalculator.position` now derives from `details`; clear-sky air mass and flow-step rules shared with the live calculations

## [v0.3.0] - 2026-10-05

### Added
- Weather: hourly Open-Meteo forecast (16 days: direct/diffuse irradiance, temperature, cloud cover) and monthly climate from the Open-Meteo archive (last 3 years), cached for offline use; built-in approximate climate for Poland as offline fallback
- `WeatherAwareIrradianceModel` used by the shared PV estimator: forecast → climate (two-state clear/overcast sky) → clear sky
- Panel temperature losses from air temperature (NOCT model, −0.4%/°C)
- Weather card on the dashboard, "Pogoda" settings section (on/off, refresh, status), data source shown under every estimate

### Changed
- All estimates (dashboard, angles, monthly, energy balance, battery, costs) now follow the weather data when enabled

## [v0.2.0] - 2026-10-04

### Added
- Battery energy storage: capacity, usable %, initial/min/max SOC, charge/discharge power and efficiency, battery type (LiFePO4, Li-ion, AGM, GEL, other) with validation
- Consumption profile: constant load or hourly periods
- `EnergyFlowSimulator` (15-minute steps) using the existing PV estimator: PV → loads → battery → grid/generator, surplus and losses
- Multi-day simulation (today, tomorrow, 7 days, month, year) carrying SOC over to the next day
- "Energia" tab: energy balance, with/without battery comparison, flow chart, SOC chart, battery statistics, autonomy calculator, yearly costs and payback
- Battery card on the dashboard (SOC, stored energy, charge/discharge power)
- Optional energy prices (grid, generator, feed-in, battery cost)

## [v0.1.0] - 2026-10-04

- Created Android project (Kotlin, Jetpack Compose, Material 3)
- Added pure Kotlin `:core` module for calculations
- Added solar position calculations (elevation, azimuth, sunrise, sunset, day length)
- Added PV production estimator (clear-sky model), angle comparison and monthly estimates
- Added settings storage (DataStore): kWp, tilt 0–90°, azimuth 0–359°, location, theme
- Added manual location and optional GPS location (no GPS required)
- Added main dashboard: sun elevation/azimuth, sunrise/sunset, day length, PV power, energy today, daily forecast
- Added hour → PV power chart
- Added panel angle comparison (0–90°)
- Added monthly production for 0°, 30°, 45°, 60°, 90°
- Added Material 3 light/dark theme
- Added unit tests (solar position, sunrise/sunset, PV production, angles, locations, extreme values, settings, ViewModel)
- Added GitHub Actions CI (unit tests, lint, debug APK, APK attached to releases)

### Fixed
- Avoid `LocalDate.ofInstant` (API 34) – would crash on Android 8–13
