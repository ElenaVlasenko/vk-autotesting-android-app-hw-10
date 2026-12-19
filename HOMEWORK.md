# ДЗ 10. Инструментальные тесты Now in Android

База — [android/nowinandroid, 2982e63](https://github.com/android/nowinandroid/tree/2982e63cb691ad49cd009aab43dc206fee6699c2), версия 0.1.2. Вариант `demoDebug` читает новости и темы из JSON в `core/network/src/main/assets`. Для проверки изображения из сети не нужны.

## Сценарии

| Метод ReadingTest | Что проверяет |
| --- | --- |
| choosingTopicUnlocksFeed | До выбора темы кнопка недоступна. После выбора Headlines открывается лента со статьёй Introducing Compose Camp |
| savedArticleAppearsInBookmarks | В закладках появляется нужная статья с включённым переключателем. Тест сохраняет PNG |
| removingLastBookmarkShowsEmptyState | После удаления единственной статьи появляется пустое состояние и исчезает карточка |
| bookmarkSurvivesHome | После Home и возврата в приложение можно открыть закладки и найти сохранённую статью |

В [каталоге тестов](app/src/androidTest/kotlin/com/google/samples/apps/nowinandroid/homework) находятся сценарии JUnit 4, объекты экранов Compose, данные и правило диагностики. Матчеры связывают переключатель с карточкой по ID статьи и тегу ленты. Разрешение на уведомления выдаётся до старта Activity через GrantPostNotificationsPermissionRule. Для Home и возврата используется UI Automator. Android Test Orchestrator очищает данные приложения между тестами. Запускайте на отдельном тестовом эмуляторе.

## Локальный запуск

Нужны JDK 21, Android SDK Command-line Tools, переменная ANDROID_HOME и доступ к репозиториям Gradle и Maven. Пример для Linux с KVM и x86_64 из корня проекта приложения.

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
export PATH="$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
sdkmanager "platform-tools" "platforms;android-37.0" "build-tools;37.0.0" "emulator" "system-images;android-34;default;x86_64"
echo no | avdmanager create avd -n hw10 -k "system-images;android-34;default;x86_64"
emulator -avd hw10 -no-window -no-audio -no-snapshot &
adb wait-for-device
adb shell 'until [ "$(getprop sys.boot_completed)" = 1 ]; do sleep 1; done'
for scale in window_animation_scale transition_animation_scale animator_duration_scale; do
  adb shell settings put global "$scale" 0
done
./tools/android-ui.sh
```

Повторный запуск на уже загруженном эмуляторе выполняется командой `./tools/android-ui.sh`. Для одного метода передайте его имя, например `./tools/android-ui.sh bookmarkSurvivesHome`. Скрипт вызывает `:app:connectedDemoDebugAndroidTest` с фильтром класса или метода. Подключите только один эмулятор.

## CI и диагностика

[Android UI homework](.github/workflows/android-ui.yml) запускается при push в ветку `hw-10`, при pull request или вручную через Actions. Корень Git-репозитория должен содержать `gradlew` и `.github`. В Actions откройте запуск и скачайте артефакт `android-ui-reports`.

- HTML-отчёт Gradle находится в `app/build/reports/androidTests/`, результаты JUnit XML в `app/build/outputs/androidTest-results/`.
- В `build/homework/<идентификатор запуска>/` скрипт собирает Logcat и снимки экрана. При ошибке в сценарии правило также сохраняет XML дерева окна до закрытия Activity. При сбое сборки тестовая диагностика ещё не создаётся.
- Для проверки обработки ошибок временно замените ожидаемый заголовок в `fixtures/Demo.kt`, выполните один тест и проверьте ненулевой статус, PNG, XML и запись FAIL. Восстановите заголовок и запустите весь набор.
