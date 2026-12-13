# Google Play Publishing Guide — Expiry Oracle (`com.expiryoracle.app`)

## 1. Store Listing Texts

### English (`en-US`)
- **App name:** `Expiry Oracle`
- **Short description (≤ 80 chars):**
  `Satirical diagnostic scanner parody. Fictional index for pure entertainment.` *(76 chars)*
- **Full description:**
```text
Expiry Oracle is a satirical parody of serious medical diagnostic scanners.

Frame any object inside the interactive target circle, adjust its diameter in Conventional Units (CU), capture a frame, and watch a 6-second pseudo-scientific telemetry sequence generate an absurdly confident fictional result.

Key Features:
• Interactive target circle (10–100 CU) with drag and precision + / − controls
• Dramatic 6-stage diagnostic animation with subtle tactile feedback
• 16 humorous explanations and conclusions in English, Russian, and Ukrainian
• Shareable PNG result card (strictly without your camera photo)
• 100% offline — no internet permission, no accounts, no cloud uploads

Optional Support (one-time purchase, no subscription):
Enjoying the Oracle? Support the author of this first app and unlock extras as a thank-you: a Certificate of Fitness card, a "Best before" label card and verdict packs for a cat, an office chair, a sandwich and a TV remote. Scanning and the diagnostic report stay free. The extras are entertainment only and do not make the results any more accurate.

Privacy & Disclaimer:
Expiry Oracle is an entertainment simulation only. It is not a medical device and does not analyze health, anatomy, age, or real life expectancy. All camera frames are processed strictly in device RAM and immediately discarded.
```

---

### Русский (`ru-RU`)
- **Название приложения:** `Expiry Oracle`
- **Краткое описание (≤ 80 символов):**
  `Сатирический сканер срока годности по фото любого объекта. Шуточный симулятор.` *(78 символов)*
- **Полное описание:**
```text
Expiry Oracle — сатирическая пародия на серьёзное медицинское диагностическое оборудование.

Наведите камеру на любой объект, настройте интерактивный круг в условных единицах (УЕ), сделайте снимок и дождитесь 6-секундной псевдонаучной обработки телеметрии. В финале прибор выдаст «Индекс оракульной уверенности» и абсурдное заключение.

Возможности:
• Интерактивный круг (10–100 УЕ) с перетаскиванием и точной подстройкой кнопками + / −
• 6-этапная анимация сканирования с мягким тактильным откликом (без звука)
• 16 адаптированных шуточных объяснений и заключений (EN / RU / UK)
• Шеринг карточкой результата (PNG) без исходного фото камеры
• 100% оффлайн — без доступа к интернету, без регистрации и без сохранения снимков

Поддержка (разовая покупка, без подписки):
Нравится Оракул? Поддержите автора с его первым приложением и получите в благодарность дополнения: карточку «Свидетельство о годности», этикетку «Годен до» и наборы вердиктов для кота, офисного стула, бутерброда и пульта. Сканирование и диагностический отчёт остаются бесплатными. Дополнения развлекательные и точность не повышают.

Предупреждение и приватность:
Expiry Oracle — это исключительно развлекательная симуляция. Приложение не является медицинским продуктом и не определяет состояние здоровья, анатомию, возраст или реальную продолжительность жизни. Кадры обрабатываются только в оперативной памяти и сразу удаляются.
```

---

### Українська (`uk`)
- **Назва застосунку:** `Expiry Oracle`
- **Короткий опис (≤ 80 символів):**
  `Сатиричний сканер терміну придатності за фото будь-якого об’єкта. Лише розвага.` *(79 символів)*
- **Повний опис:**
```text
Expiry Oracle — сатирична пародія на серйозне медичне діагностичне обладнання.

Наведіть камеру на будь-який об’єкт, налаштуйте інтерактивне коло в умовних одиницях (УО), зробіть знімок і дочекайтеся 6-секундної псевдонаукової обробки телеметрії. У фіналі прилад видасть «Індекс оракульної впевненості» та абсурдний висновок.

Можливості:
• Інтерактивне коло (10–100 УО) з перетягуванням та точним налаштуванням кнопками + / −
• 6-етапна анімація сканування з легким тактильним відгуком (без звуку)
• 16 адаптованих жартівливих пояснень і висновків (EN / RU / UK)
• Шеринг карткою результату (PNG) без вихідного фото камери
• 100% офлайн — без доступу до інтернету, без реєстрації та без збереження знімків

Підтримка (разова покупка, без підписки):
Подобається Оракул? Підтримайте автора з його першим застосунком і отримайте на знак подяки доповнення: картку «Свідоцтво про придатність», етикетку «Придатний до» та набори вердиктів для кота, офісного стільця, бутерброда й пульта. Сканування та діагностичний звіт залишаються безкоштовними. Доповнення розважальні й точність не підвищують.

Попередження та приватність:
Expiry Oracle — це виключно розважальна симуляція. Застосунок не є медичним продуктом і не визначає стан здоров’я, анатомію, вік або реальну тривалість життя. Кадри обробляються лише в оперативній пам’яті та одразу видаляються.
```

---

## 2. Google Play Console Declarations Checklist

1. **Privacy Policy URL:**
   - Enable GitHub Pages on `main` branch (`/docs` folder) in `github.com/haoss/expiryOracle/settings/pages`.
   - URL will be: `https://haoss.github.io/expiryOracle/privacy-policy.html`
2. **Data Safety:**
   - *Does your app collect or share any of the required user data types?* → **No** (all processing is ephemeral in RAM; `INTERNET` permission is not present).
   - The Support purchase is processed by Google Play. The app only asks the Google Play app on the device whether the purchase exists and sends nothing itself, so purchase history is not declared as collected by the app.
3. **App Access / Ads:**
   - All functionality available without special access (no login).
   - *Contains ads?* → **No**.
4. **Health / Medical Apps Declaration:**
   - Select **No / Not a medical or health app** (purely entertainment/satire; does not make medical claims).
5. **Content Rating (IARC):**
   - Category: Entertainment / Utility.
   - No violence, no sexual content, no user-generated content sharing to a public feed, no location sharing.
   - **In-app purchases: Yes** — one optional one-time purchase of digital content (Support unlock). Update the questionnaire before releasing the Support build.
6. **Graphic Assets Required in Console:**
   - **App icon:** `512 × 512 px` PNG (can export from `design/icon/expiry_oracle_master.png`).
   - **Feature graphic:** `1024 × 500 px` PNG/JPG.
   - **Phone screenshots:** at least 2–4 screenshots (`1080 × 1920` or `1080 × 2400` from your phone: Home, Scanner with blackout circle, Analysis, Result).
