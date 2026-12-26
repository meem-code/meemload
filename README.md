# MeemLoad | ميم لود

![MeemLoad on two iPhones, in English and Arabic](images/banner.png)

[English](#english) · [العربية](#العربية)

## English

MeemLoad is a free iPhone shortcut that saves videos to Photos and audio to Files. Copy a link, run MeemLoad, and choose. Downloads run on your own phone, inside the free a-Shell app. There is no MeemLoad server and no account.

**Install it:** https://meem-code.github.io/meemload/

**On Android?** Get the app (beta 0.3) at https://meem-code.github.io/meemload/android/. Its code and build steps are in [`android/`](android).

**Status:** beta, version 1.4. Video has been confirmed with TikTok and Instagram, and audio with TikTok. The version for older iPhones has not been confirmed on every iOS release.

### Screenshots

<table><tr>
<td align="center" width="33%"><img src="images/setup-en.png" width="240" alt="Install"><br>Install</td>
<td align="center" width="33%"><img src="images/use-en.png" width="240" alt="Use"><br>Use</td>
<td align="center" width="33%"><img src="images/contact-en.png" width="240" alt="Copyright and contact"><br>Copyright and contact</td>
</tr></table>

### Install

1. Install [a-Shell](https://apps.apple.com/app/id1473805438) from the App Store. Open it once, then close it.
2. Open [the MeemLoad page](https://meem-code.github.io/meemload/) in Safari and choose your version:
   - **iOS 27 or later:** works in the background.
   - **Earlier than iOS 27:** a-Shell opens for a moment, then returns.
3. Open the downloaded file and tap **Add Shortcut**.

To check your version, open Settings, General, then About. If you have an earlier MeemLoad, delete it first.

### Use

1. Copy the video link. In TikTok or Instagram: **Share**, then **Copy link**.
2. Run **MeemLoad** from Control Center or the Shortcuts app. You can also choose it from the iPhone share menu.
3. Choose **Video** or **Audio**.

Video is saved to Photos. Audio is saved in the Files app under On My iPhone, a-Shell, MeemLoad.

The first run takes longer, because MeemLoad installs yt-dlp inside a-Shell.

### Limits

- **Large files:** may fail on iOS 27.2 because of [a known a-Shell issue](https://github.com/holzschu/a-shell/issues/1138).
- **Private posts:** not supported.
- **Other sites:** they depend on [what yt-dlp supports](https://github.com/yt-dlp/yt-dlp/blob/master/supportedsites.md), and support can break when a site changes.

### How it works

The shortcut takes the link from the share menu or the clipboard, or asks you to paste it. It passes the link to a-Shell, which runs yt-dlp. For audio, a-Shell's ffmpeg then extracts the sound. The link goes to the site that hosts the video, not to Meem Code. On every run, a-Shell also checks PyPI for a newer yt-dlp.

### Source

- `index.html`: the website. Edit `OWNER` near the start of its script to use your own contact details.
- `shortcut/build.py`: builds the unsigned shortcuts. Run `python3 shortcut/build.py out.shortcut` for older iPhones, and add `--background` for iOS 27.
- `MeemLoad.shortcut`: the signed build for iPhones earlier than iOS 27.
- `ios27/MeemLoad.shortcut`: the signed build for iOS 27 or later.

iOS does not import unsigned shortcuts, so sign your own build with `shortcuts sign --mode anyone` on a Mac signed in to iCloud, or with a signing service.

### Responsible use

Only download content you own or have permission to save, and follow each site's terms.

### Credits and license

MeemLoad relies on [yt-dlp](https://github.com/yt-dlp/yt-dlp) and [a-Shell](https://github.com/holzschu/a-shell), separate projects with their own licenses. MeemLoad's code is released under the [MIT License](LICENSE).

**Programming services:** [Facebook](https://www.facebook.com/meem.code/) · [WhatsApp](https://wa.me/9647818944664)

---

<div dir="rtl">

## العربية

ميم لود اختصار مجاني للآيفون يحفظ الفيديو في الاستوديو والصوت في الملفات. انسخ الرابط، وشغّل ميم لود، ثم اختر. يتم التحميل على هاتفك داخل تطبيق a-Shell المجاني، بدون خادم لميم لود وبدون حساب.

**للتثبيت:** https://meem-code.github.io/meemload/

**هاتفك أندرويد؟** حمّل التطبيق (نسخة تجريبية 0.3) من https://meem-code.github.io/meemload/android/. الكود وخطوات البناء في مجلد [`android/`](android).

**الحالة:** نسخة تجريبية، الإصدار 1.4. تأكدنا من الفيديو مع TikTok وInstagram، ومن الصوت مع TikTok. نسخة الهواتف الأقدم لم تُجرّب على كل إصدارات iOS.

### صور من الأداة

<table><tr>
<td align="center" width="33%"><img src="images/setup-ar.png" width="240" alt="التثبيت"><br>التثبيت</td>
<td align="center" width="33%"><img src="images/use-ar.png" width="240" alt="الاستخدام"><br>الاستخدام</td>
<td align="center" width="33%"><img src="images/contact-ar.png" width="240" alt="الحقوق والتواصل"><br>الحقوق والتواصل</td>
</tr></table>

### التثبيت

1. ثبّت [a-Shell](https://apps.apple.com/app/id1473805438) من App Store، ثم افتحه مرة واحدة وأغلقه.
2. افتح [صفحة ميم لود](https://meem-code.github.io/meemload/) في Safari واختر نسختك:
   - **iOS 27 أو أحدث:** يعمل في الخلفية.
   - **أقدم من iOS 27:** يظهر a-Shell لحظات ثم يعود.
3. افتح الملف الذي نزل، ثم اضغط **إضافة الاختصار**.

لمعرفة إصدارك، افتح الإعدادات، ثم عام، ثم حول. وإن كانت عندك نسخة سابقة من ميم لود، فاحذفها أولًا.

### الاستخدام

1. انسخ رابط الفيديو. في TikTok أو Instagram: **مشاركة**، ثم **نسخ الرابط**.
2. شغّل **MeemLoad** من مركز التحكم أو من تطبيق «الاختصارات». ويمكنك أيضًا اختياره من قائمة المشاركة في الآيفون.
3. اختر **فيديو** أو **صوت**.

يُحفظ الفيديو في الاستوديو. ويُحفظ الصوت في تطبيق الملفات: على الـ iPhone، ثم a-Shell، ثم MeemLoad.

أول تشغيل يأخذ وقتًا أطول، لأن ميم لود يثبّت yt-dlp داخل a-Shell.

### الحدود الحالية

- **الملفات الكبيرة:** قد تفشل على iOS 27.2 بسبب [عطل معروف في a-Shell](https://github.com/holzschu/a-shell/issues/1138).
- **المنشورات الخاصة:** غير مدعومة.
- **المواقع الأخرى:** تعتمد على [ما يدعمه yt-dlp](https://github.com/yt-dlp/yt-dlp/blob/master/supportedsites.md)، وقد يتوقف موقع عن العمل إذا تغيّر.

### كيف يعمل؟

يأخذ الاختصار الرابط من قائمة المشاركة أو الحافظة، أو يطلب منك لصقه، ثم يمرّره إلى a-Shell ليشغّل yt-dlp. وعند اختيار الصوت، يستخرجه ffmpeg الموجود في a-Shell. يذهب الرابط إلى الموقع الذي يستضيف الفيديو، لا إلى Meem Code. وفي كل تشغيل يتحقق a-Shell من وجود إصدار أحدث من yt-dlp في PyPI.

### الاستخدام المسؤول

حمّل فقط ما تملكه أو لديك إذن بحفظه، والتزم بشروط كل موقع.

### الأدوات والترخيص

يعتمد ميم لود على [yt-dlp](https://github.com/yt-dlp/yt-dlp) و[a-Shell](https://github.com/holzschu/a-shell)، وهما مشروعان مستقلان لكل منهما ترخيصه. كود ميم لود منشور بترخيص [MIT](LICENSE).

**لطلب خدمات البرمجة:** [فيسبوك](https://www.facebook.com/meem.code/) · [واتساب](https://wa.me/9647818944664)

</div>
