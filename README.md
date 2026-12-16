# VexoriaLauncher

VexoriaLauncher — Android üçün Minecraft Java launcher layihəsi.

## Hesab sistemi

- Oyunçular launcher daxilində qeydiyyatdan keçir və daxil olurlar.
- Qeydiyyat sahələri: Minecraft adı, Discord adı, istifadəçi adı və şifrə.
- Hesablar Vexoria API vasitəsilə idarə olunur; şifrələr serverdə PBKDF2 ilə hash edilir.
- Ayrı qeydiyyat saytı yoxdur.

## Layihə komponentləri

- Vexoria Android interfeysi və hesab/API inteqrasiyası
- Hesab və admin API-si: Cloudflare Worker + D1 konfiqurasiyası tələb edir.
- Minecraft Java mühərriki üçün seçilmiş upstream: [AngelAuraMC/Amethyst-Android](https://github.com/AngelAuraMC/Amethyst-Android), `v3_openjdk` branch-i
- Amethyst mühərrikinin lisenziyası: LGPL-3.0. Mühərrik mənbəyi və lisenziya bildirişləri saxlanmalıdır.

## Hazırkı vəziyyət

Vexoria-nın Android tətbiqində launcher-daxili qeydiyyat və giriş interfeysi mövcuddur. Hesabların real işləməsi üçün Cloudflare Worker + D1 API-si aktiv və düzgün konfiqurasiya edilməlidir. Minecraft mühərriki hələ Vexoria interfeysinə tam inteqrasiya edilməyib.

`Validate Amethyst Minecraft Java engine` GitHub Actions workflow-u upstream mühərriki ayrıca yükləyib debug APK qurmağı yoxlamaq üçündür. Bu workflow-dan çıxan APK Amethyst mühərrik testidir; Vexoria-nın hazır release APK-sı deyil.

Heç bir parol, token, imza açarı və ya API sirri repozitoriyaya commit edilməməlidir.
