# NPM Builder

**ابزار ساخت پروژه‌های Node.js و فرانت‌اند روی اندروید، با کمک Termux**

NPM Builder یک اپلیکیشن اندرویدی است که فرایند آماده‌سازی و Build پروژه‌های وب را روی گوشی یا تبلت ساده‌تر می‌کند. کافی است فایل ZIP پروژه را انتخاب کنید، پوشه مقصد را مشخص کنید و دکمه Build را بزنید. برنامه پروژه را استخراج می‌کند و اجرای نصب وابستگی‌ها و دستور ساخت را به Termux می‌سپارد؛ سپس پوشه خروجی ساخته‌شده (dist) را در محل انتخابی شما کپی می‌کند.

> **نکته مهم:** این اپلیکیشن خودش Node.js یا npm را درون APK ارائه نمی‌کند. اجرای دستورات و ابزارهای ساخت توسط Termux و نسخه Node.js نصب‌شده در آن انجام می‌شود.

## زبان‌ها

- [مستندات فارسی](README.fa.md)
- [English documentation](README.en.md)

## امکانات اصلی

- انتخاب فایل ZIP پروژه از حافظه دستگاه
- انتخاب پوشه مقصد با انتخاب‌گر استاندارد اندروید
- استخراج امن فایل ZIP و بررسی مسیرهای داخل آرشیو
- شناسایی package.json در ریشه ZIP یا یک پوشه سطح اول
- کپی پروژه به فضای خصوصی Termux برای اجرای سازگارتر ابزارها
- اجرای npm install با نصب وابستگی‌های توسعه
- اجرای دستور npm run build تعریف‌شده در package.json
- بررسی وجود پوشه dist و کپی آن به مقصد انتخاب‌شده
- نمایش وضعیت و لاگ Build در برنامه
- امکان انتخاب و کپی متن لاگ
- راهنمای درون‌برنامه‌ای همراه با دستورات قابل کپی

## پیش‌نیازها

- دستگاه اندرویدی با Android 8.0 (API 26) یا جدیدتر
- نصب Termux سازگار با فرمان RUN_COMMAND
- نصب Node.js LTS و npm در Termux
- فعال‌کردن دسترسی مدیریت همه فایل‌ها برای NPM Builder
- فعال‌کردن allow-external-apps در تنظیمات Termux
- اعطای مجوز com.termux.permission.RUN_COMMAND به برنامه

## راه‌اندازی سریع

۱. Termux را از منبع معتبر و رسمی پروژه نصب و باز کنید.

۲. این دستورات را داخل Termux اجرا کنید:

~~~bash
pkg update && pkg upgrade -y
pkg install nodejs-lts openssl -y
node -v && npm -v
termux-setup-storage
mkdir -p ~/.termux
nano ~/.termux/termux.properties
~~~

۳. در فایل بازشده این گزینه را اضافه کنید:

~~~properties
allow-external-apps=true
~~~

فایل را ذخیره کنید و سپس اجرا کنید:

~~~bash
termux-reload-settings
~~~

۴. مجوز اجرای فرمان Termux را به NPM Builder بدهید. در صورت استفاده از ADB، دستگاه را به رایانه متصل کنید، USB debugging یا Wireless debugging را فعال کنید و در PowerShell اجرا کنید:

~~~powershell
adb devices
adb shell pm grant --user 0 com.sdprojectgh.chatgptnpm com.termux.permission.RUN_COMMAND
adb shell dumpsys package com.sdprojectgh.chatgptnpm | findstr /i RUN_COMMAND
~~~

در خروجی بررسی مجوز باید وضعیت granted=true دیده شود. شناسه user را متناسب با پروفایل اندروید موردنظر انتخاب کنید؛ در دستگاه‌های سامسونگ ممکن است پروفایل اصلی و Secure Folder شناسه‌های متفاوتی داشته باشند.

۵. در تنظیمات اندروید، برای NPM Builder مجوز مدیریت همه فایل‌ها را فعال کنید.

۶. برنامه را باز کنید، فایل ZIP پروژه را انتخاب کنید، پوشه خروجی را انتخاب کنید و Build را بزنید.

## ساختار اجرای پروژه

برنامه فایل ZIP را در مسیر زیر استخراج می‌کند:

~~~text
/storage/emulated/0/Download/NpmBuilder/project
~~~

سپس پروژه را به فضای خصوصی Termux منتقل می‌کند تا نصب وابستگی‌ها و Build در آنجا انجام شود. لاگ و وضعیت اجرای فرایند در مسیر زیر نگهداری می‌شوند:

~~~text
/storage/emulated/0/Download/NpmBuilder/build.log
/storage/emulated/0/Download/NpmBuilder/status.txt
~~~

پس از موفقیت دستور ساخت، پوشه dist به پوشه پروژه در حافظه اشتراکی بازگردانده می‌شود و سپس محتوای آن به پوشه خروجی انتخاب‌شده توسط کاربر کپی می‌شود.

## الزامات پروژه ورودی

- فایل ZIP باید شامل فایل package.json باشد؛ این فایل می‌تواند در ریشه ZIP یا داخل یک پوشه سطح اول قرار داشته باشد.
- در package.json باید اسکریپت build تعریف شده باشد.
- خروجی مورد انتظار برنامه پوشه dist غیرخالی است.
- وابستگی‌های پروژه باید از طریق npm قابل نصب باشند.
- پروژه‌هایی که به ماژول‌های native یا ابزارهای مخصوص سیستم‌عامل‌های دسکتاپ وابسته‌اند ممکن است روی Android/Termux ساخته نشوند.

### نمونه package.json

~~~json
{
  "scripts": {
    "build": "vite build"
  },
  "devDependencies": {
    "vite": "^6.0.0"
  }
}
~~~

این فقط یک نمونه است؛ دستور Build واقعی را ساختار و نیازهای پروژه شما تعیین می‌کند.

## عیب‌یابی

**برنامه می‌گوید Termux نصب نیست**
- Termux را نصب کنید و یک بار آن را باز کنید.
- مطمئن شوید بسته‌ای نصب شده که سرویس RUN_COMMAND را پشتیبانی می‌کند.

**وضعیت روی WAITING می‌ماند یا فرمان اجرا نمی‌شود**
- گزینه allow-external-apps=true را در termux.properties بررسی کنید.
- دستور termux-reload-settings را اجرا کنید.
- مجوز RUN_COMMAND را با ADB دوباره بررسی کنید.
- مطمئن شوید Termux روی دستگاه نصب و قابل اجراست.

**خطای Node یا OpenSSL**
~~~bash
pkg update && pkg reinstall openssl nodejs-lts -y
node -v
npm -v
~~~

**Build ناموفق است**
- لاگ را در برنامه انتخاب و کپی کنید.
- فایل build.log را بررسی کنید.
- مطمئن شوید package.json دارای scripts.build است.
- بررسی کنید فضای خالی کافی و اتصال اینترنت برای دریافت وابستگی‌ها وجود داشته باشد.

**پوشه dist ساخته نمی‌شود**
- دستور npm run build را در خود Termux و داخل پوشه پروژه آزمایش کنید.
- مطمئن شوید دستور Build واقعاً پوشه dist را تولید می‌کند.

## حریم خصوصی و امنیت

- فایل ZIP انتخاب‌شده برای اجرای Build در حافظه دستگاه استخراج می‌شود.
- نصب وابستگی‌ها و اجرای Build در Termux و روی دستگاه خودتان انجام می‌شود.
- برنامه برای ساخت پروژه به دسترسی فایل و مجوز اجرای فرمان Termux نیاز دارد.
- فایل ZIP با بررسی مسیر مقصد استخراج می‌شود تا ورودی‌های دارای مسیرهای مخرب از پوشه پروژه خارج نشوند.
- فقط فایل‌ها و پروژه‌هایی را اجرا کنید که به منبع آن‌ها اعتماد دارید؛ اسکریپت‌های npm می‌توانند هنگام نصب یا Build کد اجرا کنند.

## ساخت APK از سورس

پروژه با Android Gradle Plugin و Kotlin ساخته شده است. برای ساخت APK در محیطی با Android SDK و Java 17:

~~~bash
gradle --no-daemon assembleDebug
~~~

خروجی معمول:

~~~text
app/build/outputs/apk/debug/app-debug.apk
~~~

همچنین GitHub Actions مخزن، با push روی شاخه main یا اجرای دستی workflow، APK را می‌سازد و به‌صورت artifact منتشر می‌کند. انتشار Release نیز با فرایند tag/release تعریف‌شده در workflow انجام می‌شود.

## اطلاعات پروژه

- نام: NPM Builder
- شناسه بسته اندروید: com.sdprojectgh.chatgptnpm
- نسخه فعلی سورس: 1.0.4
- حداقل نسخه اندروید: Android 8.0 (API 26)
- زبان برنامه: Kotlin
- محیط اجرای ابزارهای وب: Termux

## مشارکت و گزارش مشکل

برای گزارش باگ یا پیشنهاد به بخش Issues مخزن GitHub مراجعه کنید. هنگام گزارش خطا، نسخه اندروید، نسخه Termux و متن کامل لاگ Build را (پس از حذف اطلاعات خصوصی) ارسال کنید.

## مخزن

[SDprojectGH/chatGPTNPM](https://github.com/SDprojectGH/chatGPTNPM)
