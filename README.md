# ADEL AI Browser

متصفح ADEL AI بإصدارين مستقلين: Android وWindows، بواجهة عربية وتصميم داكن أنيق.

## الهوية البصرية
- Midnight Ink: #0F0F1E
- Coral: #F08C5E
- Warm Cream: #F7F3E9

## Android
- المسار: `app/`
- Kotlin + Android WebView.
- واجهة عربية RTL، شريط عنوان، بحث، رجوع، تقدم، تحديث، ورئيسية.
- لا يحتاج إلى API أو اشتراك.
- الحد الأدنى Android 6.0 (API 23)، وAndroid SDK 35 للبناء.

## Windows
- المسار: `windows/ADEL.AI.Browser/`
- .NET 8 WPF + Microsoft Edge WebView2.
- واجهة سطح مكتب عربية، شريط عنوان، بحث، وأدوات التنقل.
- يحتاج Windows x64 وMicrosoft Edge WebView2 Runtime.

## الحصول على ملفات التثبيت
كل Push إلى الفرع `main` يشغّل GitHub Actions لبناء:
- Android Debug APK.
- Windows x64 ZIP.

بعد نجاح البناء، افتح تبويب Actions في GitHub، ثم افتح أحدث تشغيل ناجح ونزّل الملف من قسم Artifacts. هذه ملفات تجريبية وليست إصدارات موقعة للنشر العام.

## البناء محليًا
### Android
افتح المشروع في Android Studio مع JDK 17 وAndroid SDK 35، ثم نفّذ `gradle assembleDebug`.

### Windows
ثبّت .NET 8 SDK، ثم نفّذ:
```powershell
dotnet publish windows/ADEL.AI.Browser/ADEL.AI.Browser.csproj -c Release -r win-x64 --self-contained true
```

## خارطة الطريق
1. التحقق من البناء والتثبيت على أجهزة فعلية.
2. التبويبات والإشارات المرجعية والسجل.
3. الخصوصية والتنزيلات.
4. مساعد ذكي اختياري مجاني أو محلي بعد اختبار توافق الأجهزة.
5. اختبارات الأمان والأداء وإصدار مستقر.
