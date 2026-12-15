# GOUSUL AI — Android project

এটি GOUSUL AI-এর প্রথম সমন্বিত Android project source।

## অন্তর্ভুক্ত
- Native Android Java app
- Cyber Blue default theme এবং ১৫টি theme selector
- Home, Features, Chat, Settings
- Android speech recognition এবং Bengali text-to-speech
- HTTPS backend chat client
- Node.js backend skeleton (OpenAI Responses API)
- GitHub Actions দিয়ে APK build workflow

## গুরুত্বপূর্ণ সীমাবদ্ধতা
এই source এখনো production-ready সম্পূর্ণ agent নয়। Gmail OAuth, পূর্ণ website automation, video/image/document processing, reminder scheduler এবং বিস্তৃত phone automation এখনো আলাদা module ও permission integration চায়। এই build-এ সেগুলোকে সক্রিয় বলে দাবি করা হচ্ছে না।

## APK build
1. Project-টি GitHub repository-তে upload করো।
2. GitHub-এর Actions tab খুলে `Build GOUSUL AI APK` workflow চালাও।
3. সফল হলে workflow run-এর Artifacts থেকে `GOUSUL_AI_APK` download করো।
4. ZIP খুলে `app-debug.apk` ফোনে install করো।

## Online AI চালু করা
1. `backend/` folder deploy করো HTTPS hosting-এ।
2. Server environment-এ `OPENAI_API_KEY` সেট করো।
3. প্রয়োজনে `OPENAI_MODEL` সেট করো।
4. `MainActivity.java`-এর `BACKEND_URL`-এ deployed server-এর `/chat` URL বসাও।
5. আবার APK build করো।

API key কখনো Android app/APK-তে লিখবে না; শুধু backend environment-এ রাখবে।

## নিরাপত্তা
- Chat endpoint-এ production rate limiting, authentication, abuse protection এবং privacy policy যোগ করতে হবে।
- Gmail বা website agent যোগ করার সময় OAuth এবং প্রতিটি consequential action-এর আগে explicit user confirmation বাধ্যতামূলক।
