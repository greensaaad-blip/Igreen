# Igreen

برنامج أندرويد لتعلم الإنجليزي للشغل بالممارسة: محادثات تمثيلية متدرجة مع موردين أجانب، يعمل دون إنترنت ودون خدمات جوجل.

- التصميم: `docs/superpowers/specs/2026-12-08-igreen-design.md`
- خطة المرحلة الأولى: `docs/superpowers/plans/2026-12-08-phase1-foundation.md`

## البناء

```
gradle :core:test        # اختبارات المنطق
gradle :app:assembleDebug
```

## الإصدار الموقّع

عند رفع وسم يبدأ بـ `v` (مثل `v0.1.0`) يبني GitHub ملف APK موقّعاً ويضعه في صفحة Releases.
التوقيع يحتاج أربعة أسرار في إعدادات المستودع (Settings ثم Secrets and variables ثم Actions)،
ولا يدخل مفتاح التوقيع المستودع أبداً:

- `IGREEN_KEYSTORE_B64`: ملف المفتاح مشفراً بـ base64
- `IGREEN_KEYSTORE_PASS`: كلمة مرور ملف المفتاح
- `IGREEN_KEY_ALIAS`: اسم المفتاح
- `IGREEN_KEY_PASS`: كلمة مرور المفتاح

احتفظ بنسخة من ملف المفتاح في مكان آمن: بدونه لا يمكن تحديث البرنامج على الموبايل دون حذفه أولاً.
