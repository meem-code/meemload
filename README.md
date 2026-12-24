# MeemLoad | ميم لود

![MeemLoad on two iPhones, in English and Arabic](images/banner.png)

[English](#english) · [العربية](#العربية)

## English

MeemLoad is a simple web page that helps iPhone users save videos and audio. Paste a link, choose video or audio, and it gives you a ready command to run in the free a-Shell app. The download runs on your own device, and MeemLoad has no server that receives your links.

**Status:** early prototype. It has not been fully tested on iPhone yet.

**Open it:** https://meem-code.github.io/meemload/

### Features

- Works in Arabic and English, and picks the language from your phone.
- Saves video or audio, with a choice of highest quality or a smaller file.
- Illustrated one-time setup that hides once you finish.
- Free and open source, with no account and no ads.

### Screenshots

<table><tr>
<td align="center" width="33%"><img src="images/setup-en.png" width="240" alt="One-time setup"><br>One-time setup</td>
<td align="center" width="33%"><img src="images/download-en.png" width="240" alt="Get the download command"><br>Get the download command</td>
<td align="center" width="33%"><img src="images/contact-en.png" width="240" alt="Copyright and contact"><br>Copyright and contact</td>
</tr></table>

### How it works

1. You paste a link into the page.
2. The page writes a yt-dlp command for it, inside your browser.
3. a-Shell runs that command on your iPhone and saves the file there.

The link goes to the site that hosts the video, not to Meem Code. The page itself is hosted on GitHub Pages and loads its font from Google Fonts.

### First-time setup

1. Install [a-Shell](https://apps.apple.com/app/id1473805438) from the App Store.
2. Open it and run:

   ```
   pip install --upgrade yt-dlp --no-deps
   ```

### Download something

1. Paste the link into MeemLoad and choose the type and quality.
2. Tap **Copy download command**.
3. Paste the command into a-Shell and tap return.
4. Find the file in the Files app, inside the a-Shell folder.

### Troubleshooting

- **Downloads stopped working:** run the setup command again to update yt-dlp.
- **Low quality:** MeemLoad only picks files that already contain both picture and sound, so some sites offer lower quality.
- **A post fails:** private posts and posts that need a sign-in are not supported.

### Questions

- **Is it an App Store app?** No, it is a web page. In Safari, tap Share, then **Add to Home Screen** to get an icon.
- **Which sites work?** It depends on [the sites yt-dlp supports](https://github.com/yt-dlp/yt-dlp/blob/master/supportedsites.md). Support can break when a site changes.
- **Does it work on Android?** Not currently. The steps are written for a-Shell on iPhone.

### Run or edit it

Everything is in `index.html`, with no build step. Open it in a browser. To use your own contact details, edit `OWNER` near the start of the script.

### Responsible use

Only download content you own or have permission to save, and follow each site's terms.

### Credits and license

MeemLoad relies on [yt-dlp](https://github.com/yt-dlp/yt-dlp) and [a-Shell](https://github.com/holzschu/a-shell), separate projects with their own licenses. MeemLoad's code is released under the [MIT License](LICENSE).

**Programming services:** [Facebook](https://www.facebook.com/meem.code/) · [WhatsApp](https://wa.me/9647818944664)

---

<div dir="rtl">

## العربية

ميم لود صفحة بسيطة تساعد مستخدمي الآيفون على حفظ الفيديو والصوت. الصق الرابط واختر فيديو أو صوت، فتعطيك أمرًا جاهزًا تشغّله في تطبيق a-Shell المجاني. يتم التحميل على جهازك، وليس لميم لود خادم يستقبل روابطك.

**الحالة:** نموذج أولي، ولم يُختبر بالكامل على الآيفون بعد.

**افتح الأداة:** https://meem-code.github.io/meemload/

### المميزات

- تعمل بالعربية والإنجليزية، وتختار اللغة حسب هاتفك.
- تحفظ الفيديو أو الصوت، بأعلى جودة أو بحجم أصغر.
- خطوات تجهيز مصوّرة لمرة واحدة، وتختفي بعد الانتهاء.
- مجانية ومفتوحة المصدر، بدون حساب وبدون إعلانات.

### صور من الأداة

<table><tr>
<td align="center" width="33%"><img src="images/setup-ar.png" width="240" alt="التجهيز لمرة واحدة"><br>التجهيز لمرة واحدة</td>
<td align="center" width="33%"><img src="images/download-ar.png" width="240" alt="نسخ أمر التحميل"><br>نسخ أمر التحميل</td>
<td align="center" width="33%"><img src="images/contact-ar.png" width="240" alt="الحقوق والتواصل"><br>الحقوق والتواصل</td>
</tr></table>

### كيف تعمل؟

1. تلصق الرابط في الصفحة.
2. تكتب الصفحة أمر yt-dlp المناسب داخل متصفحك.
3. يشغّل a-Shell الأمر على الآيفون ويحفظ الملف فيه.

يذهب الرابط إلى الموقع الذي يستضيف الفيديو، لا إلى Meem Code. الصفحة نفسها مستضافة على GitHub Pages وتحمّل خطها من Google Fonts.

### التجهيز لأول مرة

1. ثبّت [a-Shell](https://apps.apple.com/app/id1473805438) من App Store.
2. افتحه وشغّل أمر التجهيز:

</div>

```
pip install --upgrade yt-dlp --no-deps
```

<div dir="rtl">

### طريقة التحميل

1. الصق الرابط في ميم لود، واختر النوع والجودة.
2. اضغط **انسخ أمر التحميل**.
3. الصق الأمر في a-Shell واضغط زر الإدخال.
4. ستجد الملف في تطبيق الملفات، داخل مجلد a-Shell.

### حل المشاكل

- **توقف التحميل:** أعد تشغيل أمر التجهيز لتحديث yt-dlp.
- **الجودة منخفضة:** تختار الأداة الملفات التي تجمع الصورة والصوت معًا، لذلك تكون الجودة أقل في بعض المواقع.
- **منشور لا يعمل:** المنشورات الخاصة أو التي تتطلب تسجيل دخول غير مدعومة.

### أسئلة شائعة

- **هل هو تطبيق في App Store؟** لا، هو صفحة ويب. من Safari اضغط مشاركة، ثم **إضافة إلى الشاشة الرئيسية** لتظهر أيقونته.
- **ما المواقع المدعومة؟** يعتمد ذلك على [المواقع التي يدعمها yt-dlp](https://github.com/yt-dlp/yt-dlp/blob/master/supportedsites.md)، وقد يتوقف موقع عن العمل إذا تغيّر.
- **هل يعمل على أندرويد؟** ليس حاليًا، فالخطوات مكتوبة لتطبيق a-Shell على الآيفون.

### التشغيل والتعديل

كل شيء في ملف `index.html`، فافتحه في المتصفح مباشرة. لوضع بيانات التواصل الخاصة بك، عدّل `OWNER` في بداية الكود.

### الاستخدام المسؤول

حمّل فقط ما تملكه أو لديك إذن بحفظه، والتزم بشروط كل موقع.

### الأدوات والترخيص

يعتمد ميم لود على [yt-dlp](https://github.com/yt-dlp/yt-dlp) و[a-Shell](https://github.com/holzschu/a-shell)، وهما مشروعان مستقلان لكل منهما ترخيصه. كود ميم لود منشور بترخيص [MIT](LICENSE).

**لطلب خدمات البرمجة:** [فيسبوك](https://www.facebook.com/meem.code/) · [واتساب](https://wa.me/9647818944664)

</div>
