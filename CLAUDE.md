# Vreme

Временска прогноза по узору на The Weather Channel premium.
Репо: `ludwize/kravos-weather` (јаван). Пакет: `net.kravos.weather`. Грана: `main`.

## Правила рада
- Разговарај на српском, ћирилицом, екавицом, кратко и опуштено. Језик интерфејса задржи какав је у апликацији.
- Модел: ради на Sonnet-у. Планирање и тражење багова ради на Opus-у (subagent са `model: opus`). Ако не може, затражи да се модел пребаци.
- Репо је јаван: у фајлове, commit поруке и логове не уписуј ништа лично, ни кључеве ни лозинке.
- Ако се ово разликује од кода, важи код; јави разлику и исправи овај фајл.
- Пре испоруке провери build и екране на емулатору, па реци шта је проверено, а шта није.

## Одлуке о апликацији
- GPS и сачуване локације, 16 дана и дугорочна прогноза, квалитет ваздуха и полен, радар, упозорења, widget и обавештења, тамна/светла тема.
- Бесплатни извори без API кључа.

## Структура (`app/src/main/java/net/kravos/weather/`)
- `data/` `OpenMeteo`, `Meteoalarm`, `Repository`, `MapData`, `Translit`
- `location/`, `util/`
- `ui/screens/`, `ui/radar/`; `widget/`, `work/`

## Build и издања
- Kotlin / Compose, minSdk 26, compileSdk и targetSdk 35. Build ради GitHub Actions (`.github/workflows/build.yml`); облачно окружење без приступа Google Maven-у не може да гради Android.
- **Сваки push на `main` прави ново издање** (release `build-N`, верзија `1.0.N`) које апликација сама нуди за ажурирање. За измене без издања користи `[skip ci]`.
- Потписивање: `signing/release.jks.enc` + secret `KP_SIGNING_PASS`. Не комитуј откључан keystore и не мењај кључ, јер ажурирање престаје да ради.
- Самоажурирање: `update/Updater.kt` чита `releases/latest`, па репо мора да остане јаван.
- APK се објављује и на грану `ci-logs/apk`.
- Веб: `web/index.html`, `web.yml` на GitHub Pages. `keepalive.yml` дневно проверава сајт и изворе.

## Тестирање
- Smoke тест на емулатору (`.github/scripts/smoke.sh`): отвара екране, снима их и хвата падове. Резултати иду на грану `ci-logs/smoke`; погледај слике.
- Лог неуспелог build-а: грана `ci-logs/build`.
