# TriPin — plán overenia

Tento dokument opisuje opakovateľný spôsob overenia projektu. Všetky príkazy
sa spúšťajú z koreňového priečinka repozitára. Požiadavky sú
prepojené so zdrojovým kódom a testami v
[TRACEABILITY.md](./TRACEABILITY.md). Aktuálny výsledok posledného overenia je
vedený v [IMPLEMENTATION_STATUS.md](./IMPLEMENTATION_STATUS.md).

## 1. Predpoklady

- Windows PowerShell.
- Android SDK a Java 17.
- Projekt sa zostavuje z koreňového priečinka repozitára.
- Unit testy nevyžadujú fyzické Android zariadenie.
- Instrumentované Compose testy vyžadujú Android emulátor alebo fyzické
  zariadenie s Androidom 10 alebo novším.

## 2. Automatizované overenie

### 2.1 Kontrola whitespace

```powershell
git diff --check
```

Očakávaný výsledok: príkaz skončí bez výstupu a s návratovým kódom `0`.

### 2.2 Zostavenie debug aplikácie

```powershell
.\gradlew.bat :app:assembleDebug
```

Očakávaný výsledok: vznikne debug APK bez chýb kompilácie.

### 2.3 Unit a repository testy

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Očakávaný výsledok: všetky testy v `App/app/src/test/` prejdú.

### 2.4 Kompilácia instrumentovaných testov

```powershell
.\gradlew.bat :app:assembleDebugAndroidTest
```

Očakávaný výsledok: testovací APK sa skompiluje. Táto kontrola ešte
nepotvrdzuje beh testov na zariadení.

### 2.5 Beh instrumentovaných testov

Po spustení emulátora alebo pripojení zariadenia:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

Očakávaný výsledok: Compose testy z `App/app/src/androidTest/` prejdú.

## 3. Automatizované testy podľa súboru

| Testovací súbor | Oblasť | Stav overenia |
|---|---|---|
| `App/app/src/test/java/com/photoorganizer/data/repository/PhotoRepositoryTest.kt` | fotografie, priečinky, značky, GPS, rollback a chýbajúce súbory | Unit/repository test |
| `App/app/src/androidTest/java/com/photoorganizer/ui/screens/home/HomeScreenTest.kt` | vytvorenie priečinka, vnorená navigácia a návrat | Vyžaduje zariadenie |
| `App/app/src/androidTest/java/com/photoorganizer/ui/screens/camera/PlaceTagRecommendationTest.kt` | odporúčanie lokalizačnej značky | Vyžaduje zariadenie |

## 4. Manuálne scenáre na emulátore

| ID | Scenár | Očakávaný výsledok |
|---|---|---|
| M-01 | Otvoriť kameru, odfotiť snímku, potvrdiť ju a uložiť | Fotografia sa zobrazí v aktuálnom priečinku |
| M-02 | Odfotiť snímku a zvoliť „odfotiť znova“ | Dočasný predchádzajúci záber sa nepoužije ako uložená fotografia |
| M-03 | Fotografovať z vnoreného priečinka | Tento priečinok je predvoleným cieľom uloženia |
| M-04 | Odmietnuť location permission a uložiť fotografiu | Fotografia sa uloží aj bez súradníc |
| M-05 | Povoliť polohu a uložiť fotografiu | Súradnice sa zobrazia v detaile fotografie |
| M-06 | Vytvoriť priečinok a podpriečinok | Podpriečinok sa zobrazí na správnej úrovni |
| M-07 | Premenovať a odstrániť používateľský priečinok | Zmena sa zobrazí; odstránenie vyžaduje potvrdenie |
| M-08 | Odstrániť priečinok s vnoreným obsahom | Odstránia sa príslušné záznamy aj obrazové súbory |
| M-09 | Pridať, premenovať a odobrať značku | Väzby na fotografie zostanú konzistentné |
| M-10 | Potvrdiť miesto z návrhov Photon | Vytvorí sa lokalizačná značka až po potvrdení |
| M-11 | Zdieľať jednu a viac fotografií | Zdieľajú sa kópie; originály v TriPin zostanú nezmenené |
| M-12 | Otvoriť fotografiu s chýbajúcim súborom alebo metadátami | UI zobrazí chýbajúci údaj bez vymyslenej hodnoty |

## 5. Integritné a chybové prípady

Tieto prípady treba doplniť do automatizovaných alebo instrumentovaných testov,
keďže overujú najdôležitejšie pravidlá dátovej konzistencie:

1. Zlyhanie kopírovania fotografie odstráni dočasný súbor.
2. Zlyhanie zápisu väzieb tagov neuloží neúplnú fotografiu.
3. Zlyhanie odstránenia súboru počas mazania fotografie oznámi chybu.
4. Zlyhanie uprostred mazania priečinka nezobrazí nepravdivý úspech.
5. Odmietnutie povolenia polohy neblokuje uloženie fotografie.
6. Nedostupná sieť neblokuje uloženie fotografie so súradnicami.
7. AND vyhľadávanie vráti fotografie so všetkými vybranými značkami.
8. OR vyhľadávanie vráti fotografie aspoň s jednou vybranou značkou.

## 6. Pravidlá zaznamenania výsledku

Po každom významnom overení treba v
[IMPLEMENTATION_STATUS.md](./IMPLEMENTATION_STATUS.md) aktualizovať:

- dátum kontroly;
- presne spustené príkazy;
- počet úspešných a neúspešných testov;
- informáciu, či bol dostupný emulátor alebo zariadenie;
- známe obmedzenia a ďalšie kroky.

Test, ktorý sa iba skompiloval pomocou `assembleDebugAndroidTest`, nesmie byť
označený ako úspešne spustený UI test.
