# Flyway Database Migrations

Bu klasör, veritabanı şema değişikliklerini yönetmek için Flyway migration dosyalarını içerir.

## Migration Dosyaları

### V1__Create_Initial_Schema.sql
- Ana veritabanı şemasını oluşturur
- `companies`, `locations`, `capacity_requests` tablolarını oluşturur
- Gerekli indeksleri ve constraint'leri ekler
- Otomatik `updated_at` timestamp güncellemesi için trigger'lar oluşturur

### V2__Insert_Test_Data.sql
- Geliştirme ortamı için test verileri ekler
- Örnek şirketler, lokasyonlar ve kapasite talepleri oluşturur

## Migration Naming Convention

Flyway migration dosyaları şu formatta adlandırılmalıdır:
```
V{version}__{description}.sql
```

Örnek:
- `V1__Create_Initial_Schema.sql`
- `V2__Insert_Test_Data.sql`
- `V3__Add_New_Column.sql`

## Yeni Migration Ekleme

1. Yeni bir SQL dosyası oluşturun
2. Uygun versiyon numarası verin (önceki versiyondan büyük olmalı)
3. Açıklayıcı bir isim verin
4. Dosyayı `src/main/resources/db/migration/` klasörüne ekleyin

## Migration Çalıştırma

Migration'lar uygulama başlangıcında otomatik olarak çalışır. Manuel olarak çalıştırmak için:

```bash
# Migration'ları çalıştır
mvn flyway:migrate

# Migration durumunu kontrol et
mvn flyway:info

# Veritabanını temizle (dikkatli kullanın!)
mvn flyway:clean
```

## Önemli Notlar

- Migration dosyaları bir kez çalıştırıldıktan sonra değiştirilmemelidir
- Her migration dosyası idempotent olmalıdır (birden fazla kez çalıştırılsa bile aynı sonucu vermeli)
- Production ortamında `clean` komutu kullanılmamalıdır
- Migration'lar sıralı olarak çalışır, versiyon numaralarına dikkat edin

## Veritabanı Şeması

### Companies Table
- Şirket bilgileri (SHIPPER/CARRIER)
- Onay durumu ve tarihleri

### Locations Table
- SHIPPER şirketlerine ait lokasyonlar
- Maksimum kapasite bilgisi
- Onay durumu

### Capacity Requests Table
- Kapasite talepleri
- Lokasyon ve tarih bazında unique constraint
- Onay durumu ve tarihleri

