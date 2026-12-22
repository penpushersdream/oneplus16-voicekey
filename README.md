# VoiceKey — ChatGPT voice on the OnePlus 16 power button

**Русский / English**

A small, unofficial Android app for Chinese ColorOS. Hold the power button for about one second to invoke the official ChatGPT voice quick-settings tile instead of Breeno. No root, bootloader unlock, firmware patch or accessibility service is needed. The phone still requires its normal unlock (for example, fingerprint) before opening voice from the lock screen.

## Download / Скачать

- [VoiceKey 1.2 APK](VoiceKey.apk) — compiled app, version code 3.
- SHA-256: `05affdd27929111db1d8dc10a294d4e1daa4ba8595fe80efa4cdc0edd07a88cf`.
- Shizuku: [official project and installation](https://shizuku.rikka.app/guide/setup/).
- ChatGPT: install the official Android app from its legitimate distribution channel.

Confirmed on **OnePlus 16 (PYB110), ColorOS 17.0.2.301 (CN01)**. A real device launched ChatGPT by holding power; the listener remained active after disconnecting USB and turning wireless debugging off. Repeating the entire post-reboot cycle has not yet been verified. Other firmware, versions of ChatGPT and device models are untested. Battery impact has not been measured. This is not a system-wide replacement of all Breeno features.

## Настройка (без root)

1. Установите официальный ChatGPT, войдите в свой аккаунт. Добавьте плитку голосового режима ChatGPT в системные быстрые настройки и убедитесь, что она открывает разговор вручную.
2. Установите Shizuku из официального источника и VoiceKey по ссылке выше. Назначьте ChatGPT цифровым помощником Android по умолчанию (Настройки → Приложения → Приложения по умолчанию → Цифровой помощник; названия зависят от прошивки).
3. Включите параметры разработчика и беспроводную отладку только в доверенной сети. В Shizuku нажмите «Сопряжение», в настройках выберите «Связать устройство с помощью кода» и введите код в уведомлении Shizuku. Код не публикуйте и не передавайте.
4. В Shizuku нажмите «Запустить». Убедитесь, что служба запущена **через ADB**, не root.
5. Откройте VoiceKey («Голосовая кнопка»), разрешите доступ к Shizuku и нажмите «Включить кнопку», если требуется. Дождитесь статуса «Активна». Удерживайте питание приблизительно секунду. На экране блокировки подтвердите вход обычным способом.
6. Выключите беспроводную и USB-отладку, если они больше не нужны. Проверьте кнопку повторно. При необходимости включите отладку только для повторного запуска Shizuku.

После перезагрузки: запустите Shizuku по беспроводной отладке и откройте VoiceKey; при необходимости нажмите «Включить кнопку». ПК обычно не требуется для повторного запуска уже сопряжённого Shizuku. Полный цикл после перезагрузки пока не проверен.

Если ColorOS замораживает Shizuku во время сопряжения, попробуйте держать Shizuku и Настройки одновременно видимыми в разделённом экране. Если доступ ADB ограничен, смотрите [официальный FAQ Shizuku](https://shizuku.rikka.app/guide/setup/#start-via-wireless-debugging-start-by-connecting-to-a-computer-the-permission-of-adb-is-limited). Не оставляйте ослабленные настройки безопасности ради работы приложения; если оно не работает с включённой защитой, лучше остановить его. Не отключайте системную блокировку.

## Setup (English)

Install and sign into official ChatGPT; add its voice quick-settings tile and verify it manually. Set ChatGPT as the default Android digital assistant. Install Shizuku and VoiceKey. On a trusted Wi-Fi network, temporarily enable developer options and wireless debugging; pair using Shizuku's official instructions. Start Shizuku using ADB (not root). Grant VoiceKey permission in Shizuku, enable the button and wait for the active status. Hold power for approximately one second. Unlock normally when prompted. Turn wireless and USB debugging off when no longer needed. After reboot, manually start Shizuku and reopen VoiceKey if required. The full reboot cycle is not yet confirmed.

## Stop / rollback

- In VoiceKey tap **Остановить** (Stop) while Shizuku is active, then revoke its Shizuku permission if done. Do this before uninstalling: the detached listener may otherwise survive until reboot.
- Stopping the listener **does not restore Breeno**. Restore the original long-press action in ColorOS settings. If using ADB and you recorded the original value, restore that exact value of `speech_assist_power_wakeup` (delete the setting if it was originally absent rather than guessing). Restore the original digital assistant and remove the ChatGPT tile if desired.
- Reboot if the old listener remains running. Don't run other power-button scripts concurrently. Don't delete system packages for this feature.
- Holding power longer may still open the power menu. Updates can change the log tag, event string or ChatGPT tile component. If so, use the normal assistant or tile until compatibility is re-established.

## How it works / security

The source contains the complete active listener. `assets/button.sh` filters the Android logcat tag `KEYLOG_SinglePowerKeyMonitor`; when a specific long-press event occurs, it invokes the official ChatGPT voice tile through `cmd statusbar click-tile`. It changes one secure setting (`speech_assist_power_wakeup`) to prevent the Breeno power-button interception, checks the default assistant and adds the tile. The detached shell listener runs using the permissions granted by Shizuku; its status files contain only process IDs and a retry timestamp. It does not record audio or persist general logcat output. The APK requests only the Shizuku API permission, not microphone, contacts, location or internet. Official ChatGPT handles voice and needs its own permissions and internet.

**Shizuku is powerful.** ADB-level access is broader than ordinary app permissions. Review the code, only grant access to software you trust, use trusted networks for pairing, and disable debugging afterwards. Do not use this on a managed device without authorization. The current implementation uses Shizuku's legacy process interface and may require maintenance as Android/ColorOS changes.

## Source and build

The Android Java source, manifest, icon, shell listener, and the Shizuku API license are included. `Worker.java` is an earlier unused implementation retained for source completeness; the active 1.2 app starts the shell asset through `App.java`. See [BUILD.md](BUILD.md) for the build steps. The shipped APK is the checked 1.2 binary; its signature is public, not a signing key. Do not publish private signing keys, pairing codes, screenshots, settings dumps or ADB logs.

This independent project is not affiliated with OnePlus, OPPO, OpenAI or Shizuku. Third-party names are used only for compatibility identification.
