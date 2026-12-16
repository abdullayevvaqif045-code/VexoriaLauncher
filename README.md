# VexoriaLauncher

VexoriaLauncher — Android üçün Minecraft Java launcher layihəsi.

## Layihə komponentləri

- Vexoria hesab saytı: https://abdullayevvaqif045-code.github.io/VexoriaLauncher/
- Vexoria Android interfeysi və hesab/API inteqrasiyası: bu repozitoriya
- Minecraft Java mühərriki üçün seçilmiş upstream: [AngelAuraMC/Amethyst-Android](https://github.com/AngelAuraMC/Amethyst-Android), `v3_openjdk` branch-i
- Amethyst mühərrikinin lisenziyası: LGPL-3.0. Mühərrik mənbəyi və lisenziya bildirişləri saxlanmalıdır.

## Hazırkı vəziyyət

Vexoria-nın mövcud Android Compose tətbiqi hələ tam Minecraft mühərrikinə birləşdirilməyib. Sayt/API də ayrıca Cloudflare Worker və D1 konfiqurasiyası tələb edir.

`Validate Amethyst Minecraft Java engine` GitHub Actions workflow-u upstream mühərriki ayrıca yükləyib debug APK qurmağı yoxlamaq üçündür. Bu workflow-dan çıxan APK Amethyst mühərrik testidir; Vexoria-nın hazır release APK-sı deyil və Vexoria hesab/admin interfeysi ilə inteqrasiya olunmuş sayılmır.

## Növbəti inteqrasiya mərhələləri

1. Amethyst mühərrikini Vexoria Android tətbiqinə birləşdirmək, launcher identifikatoru və brend resurslarını uyğunlaşdırmaq.
2. Vexoria login tokenini təhlükəsiz saxlayıb oyunçu sessiyasını yoxlamaq.
3. Oyun versiyası seçimi, runtime, kitabxana/assets yükləməsi və real oyun başladılmasını sınaqdan keçirmək.
4. Mod/skin/controls bölmələrini mühərrikin real funksiyalarına bağlamaq.
5. Cloudflare Worker + D1-i qurub API domenini aktivləşdirmək.
6. Release signing açarını şəxsi GitHub Actions secrets-də konfiqurasiya edib imzalanmış release hazırlamaq.

Heç bir parol, token, imza açarı və ya API sirri repozitoriyaya commit edilməməlidir.
