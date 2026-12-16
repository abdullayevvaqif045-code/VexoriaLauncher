# Vexoria hesab API-si — aktivləşdirmə

Launcher daxilində qeydiyyat və giriş Cloudflare Worker + D1 API-si ilə işləyir. Ayrı qeydiyyat saytı yoxdur.

## Lazım olan Cloudflare quraşdırması

1. Cloudflare hesabında **Workers & Pages → D1 SQL Database** bölməsindən `vexoria-admin` adlı D1 bazası yarat.
2. Bazanın Database ID-sini götür və `wrangler.toml` faylındakı `REPLACE_WITH_D1_DATABASE_ID` yerinə yaz.
3. D1 SQL bölməsində `schema.sql` faylının bütün SQL məzmununu icra et.
4. Worker üçün bu dəyərləri **Settings → Variables and Secrets** bölməsində Secret kimi əlavə et:
   - `OWNER_PASSWORD` — Owner paneli üçün yeni və unikal şifrə.
   - `JWT_SECRET` — uzun, təsadüfi imza açarı.
   - `AI_ENCRYPTION_KEY` — yalnız AI funksiyasını aktivləşdirəcəksənsə, Base64 formatında 32 baytlıq açar.
5. `backend/worker` qovluğundan Wrangler ilə Worker-i deploy et.
6. Worker URL-ni `https://api.vexoriamc.xyz` ünvanına bağla (Cloudflare-də bu hostname sənin zonana aid olmalıdır). Əgər başqa Worker URL istifadə edirsənsə, `MainActivity.kt` daxilində `ADMIN_API_BASE_URL` dəyərini həmin HTTPS URL ilə dəyiş və APK-nı yenidən build et.

**Heç bir parol, token və ya API sirrini GitHub-a commit etmə və söhbətdə paylaşma.**

## API yoxlaması

Brauzerdə `https://api.vexoriamc.xyz/api/health` aç. `ok: true` cavabı gəlməlidir.

## Launcher hesab sistemi

- Qeydiyyat launcher daxilindədir: Minecraft adı, Discord adı, istifadəçi adı və şifrə.
- Giriş launcher daxilində istifadəçi adı və şifrə ilə edilir.
- Şifrələr serverdə PBKDF2 ilə hash olunur; düz şifrə bazada saxlanmır.
- Girişdən sonra sessiya tokeni Android-in tətbiqə məxsus yaddaşında saxlanır.
- Tətbiq açılanda token `/api/player/me` endpoint-i ilə yoxlanır; vaxtı bitmiş və ya etibarsız sessiya silinir.
- Çıxış edəndə saxlanmış token silinir.
- Təkrar istifadə olunan Minecraft adı, Discord adı və istifadəçi adı qəbul edilmir.

## Vacib

GitHub Actions APK-nı uğurla qura bilər, amma bu, Cloudflare hesabında D1 yaratmır və Worker-i sənin adından yayımlamır. API deploy edilməyənədək qeydiyyat/giriş real serverə qoşula bilməz.
