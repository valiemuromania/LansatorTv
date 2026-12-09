# Lansator TV

Un launcher Android TV deliberat simplu, în română, cu navigare gândită pentru telecomandă.

## Ce include

- interfață curată, doar cu iconițe și săgeți, fără texte pe ecran;
- fundal gradient închis, discret;
- iconiță **Setări** în dreapta sus;
- listă orizontală cu aplicațiile favorite instalate și săgeți de derulare;
- iconiță **+** pentru a adăuga alte aplicații instalate la favorite;
- panou centrat **Toate aplicațiile**, cu grilă completă și derulare D-pad;
- iconuri reale mai mici, încărcate din sistem, și lansare efectivă a aplicațiilor;
- selector rotunjit care se luminează și pulsoară discret pe iconița focalizată;
- navigare D-pad: sus/jos, stânga/dreapta, `OK` și `Înapoi`;
- setări exclusiv vizuale pentru animația selectorului, modul compact, alegerea launcherului implicit și resetarea favoritelor;
- favoritele și preferințele sunt salvate local, fără cont și fără permisiune de internet.

Aplicația poate fi folosită și ca ecran principal: deschide iconița cu rotiță din dreapta sus, apoi iconița casă, și selectează **Lansator TV**.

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
  AppTileView.kt           iconițele de pe ecranul principal
  PickerAppView.kt         iconițele din grila de aplicații
  SettingIconView.kt       iconițele de setări
  ArrowButtonView.kt       săgețile de navigare
  GradientBackgroundView.kt fundalul gradient
```

Proiectul este implementat nativ cu Kotlin și Android Framework views, fără biblioteci UI externe.
