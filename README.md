# Madrasah Governance — কারখানা দারুল ইসলাম আলিম মাদ্রাসা (V35)

## GitHub-এ আপলোড
1. ZIP ফাইলটি Extract করুন।
2. GitHub-এ রেপোজিটরি খুলুন (নতুন বা আগেরটি) → **Add file → Upload files**।
3. ফোল্ডারের ভিতরের সব ফাইল আপলোড করুন (ফোল্ডার বা ZIP নয়) → **Commit changes**।
4. **Settings → Pages → Deploy from a branch → main → /(root) → Save**।
5. কিছুক্ষণ পর ঠিকানা: `https://<username>.github.io/<repository>/`
6. মোবাইলে Chrome-এ `.../<repository>/index.html` খুলে **Install app / Add to Home screen** চাপুন।

শিক্ষকদের অ্যাপ (একইভাবে আলাদা করে Install করুন): `https://<username>.github.io/<repository>/teacher-app.html`

## সতর্কতা
- এই সংস্করণে কোনো শিক্ষার্থী বা শিক্ষকের তথ্য নেই। নতুন ডিভাইসে "ব্যাকআপ" থেকে JSON রিস্টোর করুন।
- আপডেটের আগে "ব্যাকআপ" থেকে JSON ফাইল ডাউনলোড করে রাখুন।
- তথ্য ডিভাইসের ব্রাউজারে থাকে, GitHub-এ যায় না। ব্যাকআপ JSON বা শিক্ষার্থীর তথ্য রেপোজিটরিতে আপলোড করবেন না।
- একই GitHub অ্যাকাউন্টে School Khata ও এই অ্যাপ একই ব্রাউজারে একই ডেটা ব্যবহার করবে; তাই একটিই ব্যবহার করুন।
- ভবিষ্যতে ফাইল বদলালে `sw.js`-এর `v37` বাড়িয়ে দিন, নইলে ইনস্টল করা অ্যাপে পুরোনো সংস্করণ থাকবে।
