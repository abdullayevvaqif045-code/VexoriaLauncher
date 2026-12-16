# Vexoria backend — aktivləşdirmə

Bu qovluq Cloudflare Worker + D1 backend-idir. GitHub Pages yalnız saytı yayımlayır; qeydiyyat, giriş, admin hesabları və tema məlumatları üçün Worker və D1 mütləq lazımdır.

## 1. D1 bazası

1. Cloudflare panelində **Workers & Pages → D1 SQL Database** bölməsindən `vexoria-admin` adlı baza yarat.
2. Bazanın **Database ID** dəyərini götür.
3. `wrangler.toml` faylında `database_id = "REPLACE_WITH_D1_DATABASE_ID"` yerinə həmin ID-ni yaz.
4. D1 bazasının SQL bölməsində `schema.sql` faylının bütün məzmununu icra et.

## 2. Worker sirləri

Worker üçün bu sirləri Cloudflare panelində **Settings → Variables and Secrets** bölməsindən Secret kimi əlavə et:

- `OWNER_PASSWORD` — Owner panelinə giriş üçün yeni, unikal şifrə.
- `JWT_SECRET` — uzun, təsadüfi imza açarı.
- `AI_ENCRYPTION_KEY` — yalnız Vexoria AI istifadə ediləcəksə, Base64 formatında 32 baytlıq açar.

Heç bir şifrəni və API açarını GitHub faylına, APK-ya və ya açıq repoya yazma. Onları söhbətdə də paylaşma. `OWNER_USERNAME` dəyəri `wrangler.toml` içində əvvəlcədən göstərilib.

## 3. Worker yayımlanması

1. Cloudflare hesabında Workers üçün layihə yarat və bu qovluğu Worker mənbəyi kimi seç.
2. `wrangler.toml` faylındakı D1 binding-in `DB` adı ilə uyğun olduğuna bax.
3. Worker-i yayımla.
4. Worker-ə `api.vexoriamc.xyz` custom domain-i bağla. Bu domeni istifadə etməyəcəksənsə, Worker-in verdiyi `workers.dev` URL-ni seç və aşağıdakı API ünvanlarını həmin URL ilə eyni et:
   - `site/index.html` içində `API_BASE`
   - `app/src/main/java/com/vexoria/launcher/MainActivity.kt` içində `ADMIN_API_BASE_URL`

## 4. Yoxlama

Brauzerdə `https://api.vexoriamc.xyz/api/health` aç. Cavabda `{"ok":true,...}` görünməlidir.

Sonra GitHub Pages saytında test hesabı yarat və həmin hesabla launcher-dən daxil ol. Eyni Minecraft adı, Discord adı və sayt istifadəçi adı ikinci dəfə istifadə edilə bilməz.

## 5. GitHub Pages və APK

- Pages ünvanı: `https://abdullayevvaqif045-code.github.io/VexoriaLauncher/`
- GitHub Actions `pages.yml` saytı avtomatik yayımlayır.
- `android.yml` APK build edir və Release yaradır.

**Qeyd:** Hazırkı Android workflow debug APK yaradır. Bu, test və əl ilə quraşdırma üçündür; Play Store və ya geniş ictimai yayım üçün ayrıca release signing açarları ilə imzalanmış build hazırlanmalıdır.

## Hazırda tamamlanmayan oyun funksiyaları

Launcher interfeysi və hesab/admin backend-i Minecraft Java oyun mühərrikinin özü deyil. Java runtime, versiya endirmə, kitabxana/assets quraşdırılması və oyunun real başladılması bu repoda ayrıca tamamlanmalıdır. Mod/skin/control bölmələrinin bir hissəsi hələ interfeys və önizləmə səviyyəsindədir.
