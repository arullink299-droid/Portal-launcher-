Готовый Gradle-проект. Два способа получить APK:

А) Android Studio: File -> Open -> эта папка -> Build -> Build APK(s).
   Файл: app/build/outputs/apk/debug/app-debug.apk

Б) Без компьютера, через GitHub: создай репозиторий, загрузи в него содержимое этой папки
   (вместе с .github), вкладка Actions -> Build APK -> Run workflow ->
   скачай артефакт portal-launcher-apk.

После установки: открой Portal Launcher -> включи его в настройках доступности.
Названия запускаемых приложений — в app/src/main/java/com/example/vpnswitcher/AppWatcherService.kt.
