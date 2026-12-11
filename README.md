# آية ووقفة

بتظهر باسم **Ayah Wa Waqfa** في قائمة الـPlugins. إضافة لـ Android Studio بتعرض آية من القرآن ووقفة قصيرة بالمصري. فيها ٢٠٠ آية وبتشتغل أوفلاين.

- التذكير التلقائي يبدأ بعد فتح مشروع، كل ٣٠ دقيقة افتراضيًا. غيّر المدة أو اقفل التذكير من **Settings → Tools → آية ووقفة**.
- **Tools → اعرض آية الآن** بيعرض وقفة فورًا.
- **رجّعلي الآية دي بكرة** يحفظ اختيار واحد على الجهاز. أحدث اختيار يحلّ محل اللي قبله. من بكرة بالتاريخ المحلي، نفس الوقفة تظهر بدل الآية العشوائية في أول تذكير مستحق. لو البرنامج مقفول، الطلب يفضل موجود لحد أول تذكير مستحق بعد فتحه. العرض اليدوي ما بيستهلكش الطلب.

## التثبيت

في Android Studio Rabbit 3 على فرع `AI-262.*`، افتح **Settings → Plugins → ⚙ → Install Plugin from Disk** واختار الـZIP.

## التطوير

استخدم JDK 25. شغّل `./gradlew test buildPlugin` عشان تشغّل الاختبارات وتطلع الـZIP في `build/distributions`. شغّل `./gradlew runIde` لفتح نسخة تطوير منفصلة. تقدر تستهدف نسخة محلية بإضافة `-PstudioPath=/path/to/android-studio` للأوامر، أو تستخدم `/Applications/Android Studio.app` على macOS.

## المحتوى

نص الآيات العثماني من [Tanzil Project](https://tanzil.net/). إشعار الحقوق وشروط إعادة الاستخدام موجودين في أول `src/main/resources/ayahs.tsv`. الرسائل وقفات تحريرية بالمصري. لتحديثها، عدّل `content/reflections.txt` وشغّل `python3 content/build-catalog.py path/to/tanzil-uthmani.txt` باستخدام نسخة Tanzil النصية المرقّمة.

## المساهمة والترخيص

لو حابب تساهم، اعمل Fork وابعت Pull Request. دمج التعديلات في `main` يتطلب مراجعة مالك الكود.

الكود مرخّص بترخيص [MIT](LICENSE). نص الآيات المضمّن يخضع لشروط [Tanzil](https://tanzil.net/docs/Text_License)، وإشعار حقوقه موجود داخل ملف البيانات.
