# VexoriaLauncher

VexoriaLauncher — Android üçün Minecraft Java launcher interfeysi və hesab/backend layihəsi.

## Hazır olan hissələr

- Qara-bənövşəyi Jetpack Compose interfeysi və tətbiq loqosu
- Azərbaycan, Türk və İngilis dili seçimi
- GitHub Pages qeydiyyat saytı
- Cloudflare Worker + D1 üçün oyunçu qeydiyyatı və girişi
- PBKDF2 ilə şifrələrin hash edilməsi
- Owner/admin girişi, admin hesablarının idarəsi və ümumi launcher teması
- Gemini API açarının serverdə şifrəli saxlanması üçün backend endpoint-ləri
- GitHub Actions ilə Pages deploy və Android debug APK build

## Yayımlama

Sayt və backend ayrı-ayrı xidmətlərdir:

- Sayt: https://abdullayevvaqif045-code.github.io/VexoriaLauncher/
- API: Cloudflare Worker (aktivləşdirilməli və D1 bazasına bağlanmalıdır)

Cloudflare aktivləşdirmə addımları: [backend/worker/DEPLOY.md](backend/worker/DEPLOY.md)

## Məhdudiyyətlər — vacib

Bu repodakı Android tətbiqi hazırda launcher UI/prototipidir. Minecraft Java runtime, oyun versiyalarının yüklənməsi, kitabxana/assets quraşdırılması və oyunun real başladılması hələ tamamlanmayıb. Mod, skin, idarəetmə və performans bölmələrinin bəzi hissələri də önizləmə səviyyəsindədir.

GitHub Actions hazırda imzasız debug APK yaradır. Bu APK test üçün quraşdırıla bilər; geniş yayım üçün ayrıca imzalanmış release build lazımdır.
