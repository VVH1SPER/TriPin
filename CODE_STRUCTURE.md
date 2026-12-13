# TriPin — štruktúra kódu

Tento dokument opisuje aktuálnu štruktúru zdrojového kódu Android aplikácie
TriPin a účel jej hlavných súborov. Build výstupy, IDE cache a lokálne
nastavenia (`build/`, `.gradle/`, `.idea/`, `.kotlin/`, `local.properties`)
nie sú súčasťou zdrojovej štruktúry.

## Gradle vstupný bod

Autoritatívnym Gradle projektom je koreň repozitára. Jeho
`settings.gradle.kts` pripája Android modul z `App/app`, preto sa build a testy
spúšťajú z koreňa pomocou koreňového `gradlew.bat`.

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebugAndroidTest
```

Adresár `App/app` obsahuje zdrojový modul. Súbory Gradle na úrovni `App/` sú
historická samostatná konfigurácia a nie sú vstupným bodom pre overenie tohto
repozitára. Pri ďalšom upratovaní štruktúry ich treba buď odstrániť, alebo
explicitne zjednotiť s koreňovým projektom.

## Koreň projektu

```text
TriPin/
├── App/                                  # Android Studio/Gradle projekt
│   ├── app/                              # Android aplikácia (modul :app)
│   ├── gradle/                           # Gradle wrapper konfigurácia
│   ├── build.gradle.kts                  # Pluginy a ich verzie
│   ├── gradle.properties                 # Nastavenia Gradle
│   ├── gradlew, gradlew.bat              # Gradle wrapper pre Unix/Windows
│   ├── settings.gradle.kts               # Názov projektu a zahrnuté moduly
│   ├── README.md                         # Pokyny k Android aplikácii
│   └── Photo_Organizer_Technical_Specification.txt
├── gradle/                               # Wrapper konfigurácia v koreňovom projekte
├── build.gradle.kts                      # Koreňová Gradle konfigurácia
├── gradle.properties                     # Koreňové nastavenia Gradle
├── gradlew, gradlew.bat                  # Koreňový Gradle wrapper
├── settings.gradle.kts                   # Koreňový Gradle projekt
├── logo.png                              # Originálny zdroj loga
├── CODE_STRUCTURE.md                     # Tento dokument
├── README.md                             # Stručný prehľad projektu
├── DESIGN.md                             # Návrh a pravidlá dizajnu
├── SPEC.md                               # Funkčná špecifikácia
├── TRACEABILITY.md                        # Požiadavky, kód, testy a stav
├── TEST_PLAN.md                            # Opakovateľný plán overenia
├── Product_Backlog.md                    # Produktový backlog
├── project.md                            # Produktový prehľad a MVP
├── project_prompt.md                     # Pôvodné zadanie projektu
└── IMPLEMENTATION_STATUS.md              # Aktuálny stav implementácie a známe problémy
```

## Aktuálna zodpovednosť dátovej vrstvy

`PhotoRepository` koordinuje Room transakcie a interné súbory fotografií.
Používa dočasné súbory pri ukladaní, čistí neúspešné operácie a pri mazaní
spracúva aj súvisiace súbory v stromoch priečinkov.

`HomeScreen` zobrazuje aktuálnu úroveň stromu priečinkov a spracúva vytvorenie
podpriečinka, premenovanie a potvrdené odstránenie používateľských priečinkov.

## Android modul `App/app`

```text
app/
├── build.gradle.kts                      # Android konfigurácia a závislosti
└── src/main/
    ├── AndroidManifest.xml               # Aplikácia, launcher activity,
    │                                     # oprávnenia a FileProvider
    ├── java/com/photoorganizer/
    │   ├── MainActivity.kt               # Android vstupný bod; Compose content
    │   ├── model/
    │   │   └── PhotoModels.kt            # Room entity a modely fotografií,
    │   │                                 # priečinkov a tagov
    │   ├── location/
    │   │   ├── LocationResolver.kt       # Reverse geocoding GPS polohy
    │   │   └── PlaceSearch.kt            # Vyhľadávanie miest cez Photon
    │   ├── data/
    │   │   ├── database/
    │   │   │   ├── PhotoOrganizerDatabase.kt # Room databáza a singleton
    │   │   │   ├── FolderDao.kt          # Dopyty pre priečinky
    │   │   │   ├── PhotoDao.kt           # Dopyty pre fotografie a tag väzby
    │   │   │   └── TagDao.kt             # Dopyty pre tagy
    │   │   └── repository/
    │   │       └── PhotoRepository.kt    # Prístup k Room a súborom fotografií
    │   └── ui/
    │       ├── navigation/
    │       │   └── AppNavHost.kt         # Navigácia medzi obrazovkami
    │       ├── screens/
    │       │   ├── home/HomeScreen.kt    # Domov, priečinky a galéria
    │       │   ├── camera/CameraScreen.kt # Fotografovanie cez CameraX
    │       │   ├── photo/PhotoDetailScreen.kt # Detail, tagy a akcie fotografie
    │       │   └── tags/TagsScreen.kt    # Zoznam a správa tagov
    │       ├── theme/
    │       │   ├── Theme.kt              # Compose Material theme
    │       │   └── Typography.kt         # Typografia
    │       ├── viewmodel/
    │       │   └── PhotoViewModel.kt     # Stav UI a operácie cez repository
    │       └── share/
    │           └── PhotoShare.kt         # Bezpečné zdieľanie jednej alebo viacerých fotografií
    └── res/
        ├── drawable/
        │   ├── ic_launcher_background.xml # Pôvodné pozadie adaptívnej ikony
        │   └── ic_launcher_foreground.xml # Pôvodný vektor popredia ikony
        ├── drawable-nodpi/
        │   └── tripin_logo.png            # Logo používané v aplikácii a ikone
        ├── mipmap-anydpi-v26/
        │   ├── ic_launcher.xml             # Pôvodná adaptívna ikona
        │   └── ic_launcher_round.xml       # Pôvodná okrúhla adaptívna ikona
        ├── values/
        │   ├── strings.xml                 # Používateľsky viditeľný názov „TriPin“
        │   └── themes.xml                  # Android window/theme nastavenia
        └── xml/
            └── file_paths.xml              # Zdieľanie súborov cez FileProvider
```

## Zodpovednosti a tok dát

- **UI:** `MainActivity` spúšťa tému a `AppNavHost` prepína medzi domovskou,
  kamerovou, detailovou a tag obrazovkou.
- **Stav:** obrazovky čítajú `StateFlow` a vyvolávajú akcie vo
  `PhotoViewModel`; ViewModel spúšťa databázové operácie v coroutine scope.
- **Dáta:** `PhotoRepository` koordinuje DAO vrstvy a ukladanie obrazových
  súborov do interného úložiska aplikácie.
- **Zdieľanie:** `PhotoShare` vytvára `FileProvider` URI iba pre existujúce súbory
  v internom úložisku a používa Android Sharesheet pre jednu alebo viac fotografií.
- **Perzistencia:** `PhotoOrganizerDatabase` poskytuje Room databázu; entity
  a DAO definujú tabuľky a operácie pre priečinky, fotografie, tagy a ich väzby.
- **Branding:** zdroj loga je v `TriPin/logo.png`; Android resource kópia je
  `App/app/src/main/res/drawable-nodpi/tripin_logo.png`. Zobrazovaný názov
  aplikácie je v `strings.xml`.
- **Gradle:** `App/settings.gradle.kts` určuje názov projektu a moduly;
  `App/build.gradle.kts` nastavuje verzie Gradle pluginov. Android Gradle
  Plugin je aktualizovaný na verziu `8.7.3`, aby sa odstránili deprecated
  dependency warnings z Gradle problems reportu.
  `App/app/build.gradle.kts` nastavuje Android aplikáciu a závislosti.

## Pravidlo aktualizácie

Pri každom pridaní, odstránení alebo premenovaní modulu, zdrojového súboru,
balíka alebo dôležitého adresára aktualizuj príslušnú časť tohto dokumentu
v tej istej zmene. Ak sa zmení zodpovednosť komponentu bez zmeny cesty, oprav
aj jeho opis vyššie. Build výstupy a cache sem nepridávaj.
