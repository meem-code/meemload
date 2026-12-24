# MeemLoad | ميم لود

![MeemLoad on two iPhones, in English and Arabic](images/banner.png)

[English](#english) · [العربية](#العربية)

## English

MeemLoad is a free iPhone shortcut that saves videos to Photos from the share button. Downloads run on your own phone, inside the free a-Shell app. There is no MeemLoad server and no account.

**Install it:** https://meem-code.github.io/meemload/

**Status:** beta. Video saving has been confirmed on an iPhone with TikTok.

### Screenshots

<table><tr>
<td align="center" width="33%"><img src="images/setup-en.png" width="240" alt="Install"><br>Install</td>
<td align="center" width="33%"><img src="images/use-en.png" width="240" alt="Use"><br>Use</td>
<td align="center" width="33%"><img src="images/contact-en.png" width="240" alt="Copyright and contact"><br>Copyright and contact</td>
</tr></table>

### Install

1. Install [a-Shell](https://apps.apple.com/app/id1473805438) from the App Store. Open it once, then close it.
2. Open [the MeemLoad page](https://meem-code.github.io/meemload/) in Safari and tap **Add MeemLoad**.
3. Open the downloaded file and tap **Add Shortcut**.

### Use

1. Open a video in its app and tap **Share**.
2. Choose **MeemLoad**. If it is not there, copy the link and run MeemLoad from the Shortcuts app.
3. Choose **Video**. a-Shell opens for a moment, then the video is saved to Photos.

The first run takes longer, because MeemLoad installs yt-dlp inside a-Shell.

### Limits

- **Audio:** saved to Files, and only for sites that offer a separate audio track.
- **Large files:** may fail on iOS 27.2 because of [a known a-Shell issue](https://github.com/holzschu/a-shell/issues/1138).
- **Private posts:** not supported.
- **Other sites:** they depend on [what yt-dlp supports](https://github.com/yt-dlp/yt-dlp/blob/master/supportedsites.md), and support can break when a site changes.

### How it works

The shortcut passes the link to a-Shell, which runs yt-dlp and saves the file in its Shortcuts folder. The shortcut then moves a copy to Photos. The link goes to the site that hosts the video, not to Meem Code. On every run, a-Shell also checks PyPI for a newer yt-dlp.

### Source

- `index.html`: the website. Edit `OWNER` near the start of its script to use your own contact details.
- `shortcut/build.py`: builds the unsigned shortcut with `python3 shortcut/build.py out.shortcut`.
- `MeemLoad.shortcut`: the signed build that people install. iOS does not import unsigned shortcuts, so sign your own build with `shortcuts sign --mode anyone` on a Mac signed in to iCloud, or with a signing service.

### Responsible use

Only download content you own or have permission to save, and follow each site's terms.

### Credits and license

MeemLoad relies on [yt-dlp](https://github.com/yt-dlp/yt-dlp) and [a-Shell](https://github.com/holzschu/a-shell), separate projects with their own licenses. MeemLoad's code is released under the [MIT License](LICENSE).

**Programming services:** [Facebook](https://www.facebook.com/meem.code/) · [WhatsApp](https://wa.me/9647818944664)

---

<div dir="rtl">

## العربية

ميم لود اختصار مجاني للآيفون يحفظ الفيديو في الاستوديو من زر المشاركة. يتم التحميل على هاتفك داخل تطبيق a-Shell المجاني، بدون خادم لميم لود وبدون حساب.

**للتثبيت:** https://meem-code.github.io/meemload/

**الحالة:** نسخة تجريبية. تأكدنا من حفظ الفيديو على آيفون من TikTok.

### صور من الأداة

<table><tr>
<td align="center" width="33%"><img src="images/setup-ar.png" width="240" alt="التثبيت"><br>التثبيت</td>
<td align="center" width="33%"><img src="images/use-ar.png" width="240" alt="الاستخدام"><br>الاستخدام</td>
<td align="center" width="33%"><img src="images/contact-ar.png" width="240" alt="الحقوق والتواصل"><br>الحقوق والتواصل</td>
</tr></table>

### التثبيت

1. ثبّت [a-Shell](https://apps.apple.com/app/id1473805438) من App Store، ثم افتحه مرة واحدة وأغلقه.
2. افتح [صفحة ميم لود](https://meem-code.github.io/meemload/) في Safari واضغط **إضافة ميم لود**.
3. افتح الملف الذي نزل، ثم اضغط **إضافة الاختصار**.

### الاستخدام

1. افتح الفيديو في تطبيقه واضغط **مشاركة**.
2. اختر **MeemLoad**. إن لم يظهر، فانسخ الرابط وشغّل MeemLoad من تطبيق «الاختصارات».
3. اختر **فيديو**. يُفتح a-Shell لحظات، ثم يُحفظ الفيديو في الاستوديو.

أول تشغيل يأخذ وقتًا أطول، لأن ميم لود يثبّت yt-dlp داخل a-Shell.

### الحدود الحالية

- **الصوت:** يُحفظ في الملفات، ويعمل فقط مع المواقع التي توفّر الصوت منفصلًا.
- **الملفات الكبيرة:** قد تفشل على iOS 27.2 بسبب [عطل معروف في a-Shell](https://github.com/holzschu/a-shell/issues/1138).
- **المنشورات الخاصة:** غير مدعومة.
- **المواقع الأخرى:** تعتمد على [ما يدعمه yt-dlp](https://github.com/yt-dlp/yt-dlp/blob/master/supportedsites.md)، وقد يتوقف موقع عن العمل إذا تغيّر.

### كيف يعمل؟

يمرّر الاختصار الرابط إلى a-Shell، فيشغّل yt-dlp ويحفظ الملف في مجلد الاختصارات، ثم ينقل الاختصار نسخة منه إلى الاستوديو. يذهب الرابط إلى الموقع الذي يستضيف الفيديو، لا إلى Meem Code. وفي كل تشغيل يتحقق a-Shell من وجود إصدار أحدث من yt-dlp في PyPI.

### الاستخدام المسؤول

حمّل فقط ما تملكه أو لديك إذن بحفظه، والتزم بشروط كل موقع.

### الأدوات والترخيص

يعتمد ميم لود على [yt-dlp](https://github.com/yt-dlp/yt-dlp) و[a-Shell](https://github.com/holzschu/a-shell)، وهما مشروعان مستقلان لكل منهما ترخيصه. كود ميم لود منشور بترخيص [MIT](LICENSE).

**لطلب خدمات البرمجة:** [فيسبوك](https://www.facebook.com/meem.code/) · [واتساب](https://wa.me/9647818944664)

</div>
