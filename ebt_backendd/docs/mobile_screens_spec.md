### Amaç
- Bu doküman, mevcut backend’e (JWT + rol tabanlı) uygun mobil (Expo/React Native) uygulama ekranlarını, akışlarını ve ilgili API eşleştirmelerini özetler.
- Hedef: CARRIER/ADMIN ve SHIPPER rolleri için uçtan uca temel operasyonları eksiksiz kapsamak.

---

### Rollere göre yetkiler
- CARRIER/ADMIN
  - Bekleyen lokasyonları ve shipper kullanıcılarını onaylama/red.
  - Tüm lokasyonları görme, filtreleme.
- SHIPPER
  - Kendi şirketine ait lokasyonları listeleme.
  - Yeni lokasyon oluşturma (status: PENDING).
  - Kendi lokasyonlarının durumunu izleme (PENDING/APPROVED/REJECTED).

---

### Global akış
- Kimlik doğrulama:
  - Login: `POST /api/v1/auth/login` → `accessToken`, `refreshToken`
  - Me: `GET /api/v1/auth/me` → kullanıcı, roller, `companyId`
  - Refresh: `POST /api/v1/auth/refresh`
  - Logout: `POST /api/v1/auth/logout?token=<accessToken>`
- Token yönetimi:
  - `accessToken` (Bellek/State), `refreshToken` (tercihen httpOnly cookie; değilse SecureStore).
  - 401’de otomatik refresh ve isteği yeniden dene.

---

### Ekran listesi (role-based)

- Public
  - Login
    - Alanlar: username, password
    - Aksiyon: Giriş → `auth/login` → başarıda rol bazlı yönlendirme
    - Hatalar: 401/403, “Geçersiz kullanıcı adı/şifre” uyarısı
- Auth (protected)

- Ortak
  - Profil
    - `auth/me` bilgisi (username, email, companyName)
    - Çıkış yap → `auth/logout`
  - Ayarlar (opsiyonel)
    - Tema/renk, dil

- SHIPPER
  - Dashboard (özet)
    - Son lokasyonlar (status badge’leri)
    - “Yeni lokasyon” kısayolu
  - My Locations (Liste)
    - Endpoint: `GET /api/locations` (otomatik şirket filtresi)
    - Filtreler: status (PENDING/APPROVED/REJECTED), arama
    - Empty state: “Lokasyon yok, oluştur”
  - New Location (Form)
    - Endpoint: `POST /api/locations`
    - Alanlar: name, address, maxCapacity
    - Başarı: status = PENDING, toast + listeye dönüş
  - Location Detail
    - `GET /api/locations/{id}`
    - Bilgiler: status, approvedBy, approvalDate

- CARRIER/ADMIN
  - Dashboard (özet)
    - “Pending Shippers”, “Pending Locations” sayaçları
  - Pending Locations
    - `GET /api/locations/pending`
    - Seç → Approve/Reject: `PUT /api/locations/{id}/approve|reject`
  - All Locations (Liste)
    - `GET /api/locations` (tümü)
    - Filtre: status, şirket
  - Pending Shippers
    - `GET /api/v1/users/pending-shippers`
    - Approve: `POST /api/v1/users/{userId}/approve`

---

### Navigasyon yapısı (öneri)
- SHIPPER tab bar:
  - Dashboard | My Locations | New Location | Profile
- CARRIER tab bar:
  - Dashboard | Pending | Locations | Profile
- Detay sayfaları stack ile açılır (Location Detail, Approval).

---

### API–Ekran eşleştirmesi (kısa)
- Login: `POST /api/v1/auth/login`
- Me: `GET /api/v1/auth/me`
- Logout: `POST /api/v1/auth/logout?token=<accessToken>`
- Shipper:
  - List: `GET /api/locations`
  - Create: `POST /api/locations`
  - Detail: `GET /api/locations/{id}`
- Carrier:
  - Pending locations: `GET /api/locations/pending`
  - Approve/Reject: `PUT /api/locations/{id}/approve|reject`
  - Pending shippers: `GET /api/v1/users/pending-shippers`
  - Approve shipper: `POST /api/v1/users/{userId}/approve`

---

### Durumlar ve görsel ipuçları
- Status rozetleri
  - PENDING: sarı
  - APPROVED: yeşil
  - REJECTED: kırmızı
- Empty states
  - “Veri yok” + eylem butonu (örn. “Yeni lokasyon oluştur”)
- Hata durumları
  - 400: doğrulama hatası → form alanlarında inline feedback
  - 401: token yenile, yetmezse login’e yönlendir
  - 403: yetki yok → açıklayıcı uyarı
  - 5xx: genel hata toast’ı

---


### Performans ve UX
- Liste ekranları için skeleton/placeholder
- Form submit sonrası optimistic UI (listeye PENDING ekle)
- Pull-to-refresh (liste ekranlarında)
- Sonsuz scroll (opsiyonel)


### Güvenlik
- `accessToken` sadece bellekte; `refreshToken` mümkünse httpOnly cookie (aksi halde SecureStore).
- Uygulama başlarken `auth/me` ile session hydrate.
- Çıkışta tüm tokenları temizle.

---

### Açık noktalar (netleştirilecek)
- Mobil gerçek cihaz mı/emülatör mü? Base URL.
- CARRIER mı ADMIN mi tek rol mü ikisi de mi?
- Bildirim/real-time ihtiyacı var mı (onaylandığında push)?

---

### Teslim sırası (öneri)
1) Login + AuthContext + interceptor + `auth/me`
2) SHIPPER: My Locations (list/detail) + New Location
3) CARRIER: Pending Locations + Approve/Reject
4) Pending Shippers + Approve
5) Profil/Ayarlar + tema



