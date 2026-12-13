# TriPin — matica požiadaviek, implementácie a overenia

Tento dokument prepája požiadavky z [SPEC.md](./SPEC.md) a user stories z
[Product_Backlog.md](./Product_Backlog.md) s konkrétnymi časťami zdrojového
kódu, rozhodnutiami `D-01` až `D-10` z [DESIGN.md](./DESIGN.md) a testami.
Opakovateľný postup overenia je v
[TEST_PLAN.md](./TEST_PLAN.md). Aktuálny stav je zosúladený s
[IMPLEMENTATION_STATUS.md](./IMPLEMENTATION_STATUS.md).

## Legenda stavov

- **Hotové** — implementácia existuje a má relevantné overenie.
- **Čiastočne** — časť správania existuje, ale chýba implementácia alebo test.
- **Naplánované** — požiadavka je v návrhu alebo backlogu, ale nie je hotová.

## Dizajnové rozhodnutia a testovacie scenáre

| Rozhodnutie | Primárny scenár | Ďalšie overenie |
|---|---|---|
| D-01 | T-01, T-02 | T-07 |
| D-02 | T-01 | T-09 |
| D-03 | T-01 | T-08, test rollbacku v `PhotoRepositoryTest.kt` |
| D-04 | T-06, T-07 | T-01 |
| D-05 | T-03, T-04 | T-10 |
| D-06 | T-05 | `PlaceTagRecommendationTest.kt` |
| D-07 | T-09 | manuálny export na zariadení |
| D-08 | T-08 | potvrdenie mazania v UI |
| D-09 | T-01, T-04 | unit/repository testy |
| D-10 | T-04, T-10 | scenáre budúcej mapy po implementácii |

Scenáre `T-01` až `T-10` sú definované v časti 11 dokumentu
[DESIGN.md](./DESIGN.md). Ak scenár ešte nie je automatizovaný, stav musí byť
uvedený ako manuálny alebo naplánovaný; nesmie sa označiť ako úspešne overený
iba na základe existencie návrhu.

## MVP — fotografovanie a ukladanie

| ID | Požiadavka | Implementácia | Overenie | Stav |
|---|---|---|---|---|
| TRI-1 | Odfotografovať a skontrolovať snímku | `App/app/src/main/java/com/photoorganizer/ui/screens/camera/CameraScreen.kt` | `App/app/src/androidTest/java/com/photoorganizer/ui/screens/camera/PlaceTagRecommendationTest.kt` | Čiastočne |
| TRI-2 | Uložiť snímku do vybraného priečinka | `CameraScreen.kt`, `PhotoRepository.kt` | `PhotoRepositoryTest.kt` | Čiastočne |
| TRI-3 | Pridať značky pri ukladaní | `CameraScreen.kt`, `PhotoRepository.kt`, `TagDao.kt` | `PhotoRepositoryTest.kt` | Čiastočne |
| TRI-4 | Uložiť súradnice so súhlasom používateľa | `CameraScreen.kt`, `LocationResolver.kt`, `PhotoRepository.kt` | Repository testy GPS; odmietnutie oprávnenia vyžaduje zariadenie | Čiastočne |

## MVP — priečinky a organizácia

| ID | Požiadavka | Implementácia | Overenie | Stav |
|---|---|---|---|---|
| TRI-5 | Vytvoriť koreňový alebo vnorený priečinok | `HomeScreen.kt`, `FolderDao.kt`, `PhotoRepository.kt` | `HomeScreenTest.kt`, `PhotoRepositoryTest.kt` overuje prázdny názov | Čiastočne |
| TRI-6 | Premenovať priečinok | `HomeScreen.kt`, `FolderDao.kt` | UI test premenovania je potrebné doplniť | Čiastočne |
| TRI-7 | Odstrániť priečinok s obsahom | `PhotoRepository.kt`, `FolderDao.kt` | `PhotoRepositoryTest.kt` overuje rekurziu a ochranu systémového priečinka | Čiastočne |
| TRI-8 | Presunúť fotografiu do iného priečinka | `PhotoDao.kt`, `PhotoRepository.kt` | `PhotoRepositoryTest.kt` overuje zachovanie tagov, metadát a odmietnutie neznámeho cieľa; UI tok chýba | Čiastočne |

## MVP — značky a vyhľadávanie

| ID | Požiadavka | Implementácia | Overenie | Stav |
|---|---|---|---|---|
| TRI-9 | Vytvárať a premenovávať značky | `TagsScreen.kt`, `TagDao.kt`, `PhotoRepository.kt` | Test správy značiek je potrebné doplniť | Čiastočne |
| TRI-10 | Priraďovať a odoberať viac značiek | `PhotoDetailScreen.kt`, `PhotoRepository.kt` | Repository testy väzieb tagov | Čiastočne |
| TRI-11 | Vyhľadávať v režimoch AND a OR | `PhotoDao.kt` obsahuje dotazy pre AND/OR | UI tok a automatizovaný test chýbajú | Čiastočne |

## MVP — galéria a fotografie

| ID | Požiadavka | Implementácia | Overenie | Stav |
|---|---|---|---|---|
| TRI-12 | Zobraziť fotografie v galérii a detaile | `HomeScreen.kt`, `PhotoDetailScreen.kt` | `HomeScreenTest.kt` | Čiastočne |
| TRI-13 | Triediť fotografie podľa dátumu | `PhotoDao.kt` používa základné zoradenie podľa `createdAt` | Test oboch smerov a UI prepínač chýbajú | Čiastočne |
| TRI-14 | Zobraziť dostupné informácie o fotografii | `PhotoDetailScreen.kt`, `PhotoModels.kt` | Test chýbajúcich metadát je potrebné doplniť | Čiastočne |
| TRI-15 | Odstrániť fotografiu po potvrdení | `PhotoDetailScreen.kt`, `PhotoRepository.kt` | `PhotoRepositoryTest.kt` | Čiastočne |

## MVP — export

| ID | Požiadavka | Implementácia | Overenie | Stav |
|---|---|---|---|---|
| TRI-16 | Exportovať jednu alebo viac fotografií bez zmeny originálu | `PhotoShare.kt`, `file_paths.xml` | UI test exportu je potrebné spustiť na zariadení | Čiastočne |

## Rozšírenie mimo základného MVP

| ID | Požiadavka | Implementácia | Overenie | Stav |
|---|---|---|---|---|
| TRI-17 | Vytvoriť výlet z fotografií | — | — | Naplánované |
| TRI-18 | Zobraziť zhrnutie výletu | — | — | Naplánované |
| TRI-19 | Zobraziť miesta fotografií na mape | — | — | Naplánované |
| TRI-20 | Uložiť súradnice bez závislosti od siete | `CameraScreen.kt`, `PhotoRepository.kt` | Repository test GPS; offline test treba doplniť | Čiastočne |
| TRI-21 | Potvrdiť mesto alebo blízke miesto | `PlaceSearch.kt`, `CameraScreen.kt` | `PlaceTagRecommendationTest.kt` | Čiastočne |
| TRI-22 | Spracovať lokalitu po obnovení siete | — | — | Naplánované |

## Kritické scenáre na doplnenie

Nasledujúce scenáre majú prednosť, pretože overujú integritu dát a bezpečné
správanie pri zlyhaní:

1. Uloženie fotografie po odmietnutí location permission.
2. Uloženie fotografie bez sieťového pripojenia.
3. Zlyhanie odstránenia súboru počas mazania fotografie.
4. Zlyhanie uprostred rekurzívneho mazania priečinka.
5. Vyhľadávanie viacerých značiek v režimoch AND aj OR.
6. Export viacerých fotografií bez zmeny originálnych súborov.
7. Spustenie Compose UI testov na Android emulátore alebo fyzickom zariadení.

Pri dokončení požiadavky treba aktualizovať stav v tejto matici,
[IMPLEMENTATION_STATUS.md](./IMPLEMENTATION_STATUS.md) a príslušný test.
