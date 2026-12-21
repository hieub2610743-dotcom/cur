# SMP Currency (Fabric 1.20.1)

He thong 4 loai tien te cho server SMP:
- **10 Dong (Copper)** = **1 Bac (Silver)** (`smp_currency:copper_coin` -> `smp_currency:silver_coin`)
- **10 Bac (Silver)** = **1 Vang (Gold)** (`smp_currency:silver_coin` -> `smp_currency:gold_coin`)
- **10 Vang (Gold)** = **1 Bach kim (Platinum)** (`smp_currency:gold_coin` -> `smp_currency:platinum_coin`)

## Cach build file `.jar` bang GitHub Actions
1. Giai nen `smp-currency-fabric-1.20.1.zip`.
2. Day toan bo thu muc con (bao gom `.github/workflows/build.yml`) len 1 repository GitHub moi (Public hoac Private).
3. Vao tab **Actions** -> chon **Build SMP Currency Mod (.jar)** -> **Run workflow** (hoac tu dong chay khi push).
4. Tai artifact `smp-currency-1.20.1-jar`, giai nen lay `smp-currency-1.0.0.jar`.

## Cach cai dat
- Chep `smp-currency-1.0.0.jar` vao thu muc `mods/` cua **CA server lan client** (bat buoc co `fabric-api` 1.20.1).
- Khong can cai them resource pack rieng vi 4 texture `256x256` RGBA da duoc nhung san ben trong `.jar`.

## Cach dung trong game
- **Gop tien (10 -> 1):**
  - `Shift + Chuot phai` khi cam >= 10 dong cung loai tren tay de gop len 1 dong cap tren.
  - Hoac go `/tien gom` de tu dong gom toan bo xu trong tui len menh gia cao nhat.
- **Tach tien (1 -> 10):**
  - Dat 1 dong xu cao hon vao o che tao 2x2 hoac ban che tao (cong thuc tu mo khoa khi vao server, khong bi chan boi `doLimitedCrafting true`).
  - Hoac go `/tien tach <silver|gold|platinum> <so_luong>`.
- **Xem so du:** `/tien` hoac `/tien check`.
- **Give cho admin:** `/give <ten> smp_currency:copper_coin 10` (hoac `silver_coin`, `gold_coin`, `platinum_coin`).
