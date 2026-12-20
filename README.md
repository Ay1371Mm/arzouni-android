# ارزونی — اپلیکیشن اندروید (نسخه نمایشی)

رابط فارسی و راست‌به‌چپ با صفحه اصلی، جست‌وجوی کالا، فیلتر دسته‌بندی و کارت محصولات نمونه.

> توجه: قیمت‌ها و فروشندگان فعلاً داده‌های نمایشی‌اند و برنامه هنوز به فروشگاه‌های واقعی، API قیمت یا درگاه پرداخت متصل نیست.

## ساخت APK

با Android Studio و JDK 17 پروژه را باز کنید و اجرا کنید:

```bash
gradle :app:assembleDebug
```

فایل خروجی:

`app/build/outputs/apk/debug/app-debug.apk`

## ساخت خودکار در GitHub

فایل workflow در `.github/workflows/android.yml` قرار دارد. پس از push یا اجرای دستی workflow، فایل APK در بخش Artifacts با نام `arzouni-debug-apk` قابل دریافت است.
