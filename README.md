# Lansator TV

Un launcher Android TV deliberat simplu, în română, cu navigare gândită pentru telecomandă.

## Ce include

- fundal gradient închis, discret;
- tab **Setări** în dreapta sus;
- listă orizontală cu aplicațiile favorite instalate;
- tab **+** pentru a adăuga alte aplicații instalate la favorite;
- tab final **Toate aplicațiile**, care deschide un panou tip dropdown cu grila completă;
- iconuri reale încărcate din sistem și lansarea efectivă a aplicațiilor;
- selector rotunjit care se luminează și pulsoară discret pe aplicația focalizată;
- navigare D-pad: sus/jos, stânga/dreapta, `OK` și `Înapoi`;
- setări pentru animația selectorului, modul compact, alegerea launcherului implicit și resetarea favoritelor;
- favoritele și preferințele sunt salvate local, fără cont și fără permisiune de internet.

Aplicația poate fi folosită și ca ecran principal: deschide **Setări → Ecran principal → Alege** și selectează **Lansator TV**.

## Cerințe

- Android 5.0+ (`minSdk 21`);
- Android TV / Google TV sau emulator TV în mod landscape;
- JDK 17 pentru build;
- Android SDK 35.

## Build

```bash
./gradlew :app:assembleDebug
```

APK-ul debug este generat aici:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Instalare pe televizor/emulator:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Verificare rapidă pe TV

1. Pornește aplicația și navighează printre favorite cu D-pad.
2. Apasă `OK` pe o aplicație pentru a o deschide.
3. Mergi la **+**, alege o aplicație și apasă `OK`; favoritele se actualizează imediat.
4. Deschide **Toate aplicațiile** pentru a vedea grila completă.
5. Deschide **Setări** pentru a dezactiva pulsația, activa modul compact sau alege aplicația ca launcher.
6. Apasă `Înapoi` pentru a închide panourile.

## Structură

```text
app/src/main/java/com/lansatortv/app/
  MainActivity.kt          navigare, ecran principal, panouri, lansare aplicații
  AppEntry.kt              citirea aplicațiilor instalate
  FavoriteStore.kt         persistire locală a favoritelor și setărilor
  RoundedFocusView.kt      selectorul rotunjit și animația de puls
  AppTileView.kt           cardurile de pe ecranul principal
  PickerAppView.kt         cardurile din grila de aplicații
  SettingRow.kt            rândurile din setări
  GradientBackgroundView.kt fundalul gradient
```

Proiectul este implementat nativ cu Kotlin și Android Framework views, fără biblioteci UI externe.
