-- =========================================================
-- 02_insert_sample_data.sql
-- Du lieu mau co the chay sau 01_create_tables.sql
-- Tao: 10 su kien, 4 loai ve/su kien, 300 ghe cho su kien 1,
-- 500 ve da ban, 350 luot quet, ma giam gia va giu cho mau.
-- Luu y: day la du lieu demo; chay tren database trong/thu nghiem.
-- =========================================================

BEGIN;

-- Chỉ dùng trên CSDL thử trống. Dừng nếu đã có dữ liệu.
DO $$ BEGIN IF EXISTS (SELECT FROM nguoi_dung) OR EXISTS (SELECT FROM su_kien) THEN RAISE EXCEPTION 'Database must be empty'; END IF; END $$;

-- 100 nguoi dung mau
INSERT INTO nguoi_dung (so_dien_thoai, vai_tro)
SELECT
    '090' || LPAD(g::TEXT, 7, '0'),
    CASE
        WHEN g = 1 THEN 'QUAN_TRI'
        WHEN g BETWEEN 2 AND 6 THEN 'NHAN_VIEN'
        ELSE 'KHACH_HANG'
    END
FROM generate_series(1, 100) AS g;

-- 10 su kien mau
INSERT INTO su_kien
    (ten, mo_ta, dia_diem, vi_do, kinh_do, bat_dau, ket_thuc, anh_bia, trang_thai)
SELECT
    'Su kien demo ' || g,
    'Mo ta cho su kien demo so ' || g,
    CASE WHEN g % 2 = 0 THEN 'TP. Ho Chi Minh' ELSE 'TP. Thu Duc, TP. Ho Chi Minh' END,
    10.7626220 + (g * 0.001),
    106.6601720 + (g * 0.001),
    NOW() + (g || ' days')::INTERVAL,
    NOW() + (g || ' days')::INTERVAL + INTERVAL '4 hours',
    'https://example.com/event-' || g || '.jpg',
    'SAP_DIEN_RA'
FROM generate_series(1, 10) AS g;

-- Moi su kien co 4 loai ve: Thuong, VIP, Sinh vien, Early Bird
INSERT INTO loai_ve
    (su_kien_id, ten, gia, so_luong, da_ban, mo_ban_luc, dong_ban_luc)
SELECT
    e.id,
    t.ten,
    t.gia,
    CASE WHEN e.id = 1 THEN 100 ELSE 200 END,
    0,
    NOW() - INTERVAL '7 days',
    e.bat_dau - INTERVAL '1 hour'
FROM su_kien e
CROSS JOIN (
    VALUES
        ('Thuong', 150000::NUMERIC),
        ('VIP', 350000::NUMERIC),
        ('Sinh vien', 100000::NUMERIC),
        ('Early Bird', 120000::NUMERIC)
) AS t(ten, gia);

-- Su kien 1 co 1 khu vuc va 300 ghe (10 hang x 30 ghe)
INSERT INTO khu_vuc (su_kien_id, ten_khu)
VALUES (1, 'Khu A - Ghe ngoi');

INSERT INTO ghe (khu_vuc_id, hang, so_ghe, trang_thai)
SELECT
    1,
    CHR(65 + ((g - 1) / 30)::INTEGER),
    (((g - 1) % 30) + 1)::TEXT,
    'TRONG'
FROM generate_series(1, 300) AS g;

-- Ma giam gia demo: moi su kien 1 ma
INSERT INTO ma_giam_gia (su_kien_id, ma, phan_tram, so_luot_toi_da, da_dung, han_dung)
SELECT
    id,
    'DEMO' || LPAD(id::TEXT, 2, '0'),
    10,
    100,
    2,
    NOW() + INTERVAL '30 days'
FROM su_kien;

-- 100 don hang: 10 don / su kien, moi don 5 ve = 500 ve
INSERT INTO don_ve (nguoi_dung_id, su_kien_id, tong_tien, ma_giam_gia, trang_thai, created_at)
SELECT
    7 + ((n - 1) % 90),
    ((n - 1) / 10) + 1,
    CASE WHEN n % 5 = 0 THEN 783000 ELSE 870000 END,
    CASE WHEN n % 5 = 0 THEN 'DEMO' || LPAD((((n - 1) / 10) + 1)::TEXT, 2, '0') ELSE NULL END,
    'DA_THANH_TOAN',
    NOW() - ((n % 20) || ' hours')::INTERVAL
FROM generate_series(1, 100) AS n;

-- 500 ve: moi don 5 ve; phan bo 4 loai ve theo vong lap
-- Su kien 1 su dung 50 ghe dau tien; cac su kien khac la ve khong ghe.
INSERT INTO ve (don_ve_id, loai_ve_id, ghe_id, ma_qr, trang_thai, chu_so_huu_id)
SELECT
    o.id,
    lv.id,
    CASE
        WHEN o.su_kien_id = 1 THEN
            (SELECT g.id FROM ghe g WHERE g.khu_vuc_id = 1
             ORDER BY g.id OFFSET ((o.id - 1) * 5 + x.n - 1) LIMIT 1)
        ELSE NULL
    END,
    'QR-DEMO-' || LPAD(o.id::TEXT, 4, '0') || '-' || x.n,
    'HOP_LE',
    o.nguoi_dung_id
FROM don_ve o
CROSS JOIN generate_series(1, 5) AS x(n)
JOIN loai_ve lv
  ON lv.su_kien_id = o.su_kien_id
 AND lv.ten = CASE ((x.n - 1) % 4)
                WHEN 0 THEN 'Thuong'
                WHEN 1 THEN 'VIP'
                WHEN 2 THEN 'Sinh vien'
                ELSE 'Early Bird'
              END;

-- Cap nhat so ve da ban theo loai ve tu so ve thuc te
UPDATE loai_ve lv
SET da_ban = (
    SELECT COUNT(*)::INTEGER
    FROM ve v
    WHERE v.loai_ve_id = lv.id
);

UPDATE ghe SET trang_thai = 'DA_BAN' WHERE id IN (SELECT ghe_id FROM ve WHERE ghe_id IS NOT NULL);
-- 350 luot quet dau tien trong 500 ve
-- Nguoi quet la cac tai khoan nhan vien (id 2..6)
INSERT INTO quet_ve (ve_id, cong, thoi_diem, nguoi_quet_id, ket_qua, dong_bo_luc)
SELECT
    v.id,
    'CONG-' || (((v.id - 1) % 3) + 1),
    NOW() - ((v.id % 12) || ' hours')::INTERVAL,
    2 + ((v.id - 1) % 5),
    'HOP_LE',
    NOW() - ((v.id % 10) || ' hours')::INTERVAL
FROM ve v
WHERE v.id <= 350;

-- Danh dau 350 ve da su dung sau khi quet hop le
UPDATE ve
SET trang_thai = 'DA_SU_DUNG'
WHERE id <= 350;

-- 5 giu cho demo chua het han, khong gan ghe de tranh trung ghe da ban
INSERT INTO giu_cho (loai_ve_id, ghe_id, nguoi_dung_id, giu_den_luc)
SELECT
    lv.id,
    NULL,
    90 + g,
    NOW() + INTERVAL '10 minutes'
FROM generate_series(1, 5) AS g
JOIN loai_ve lv ON lv.su_kien_id = 10 AND lv.ten = 'Thuong';

COMMIT;

-- Kiem tra nhanh ket qua sau khi chay
SELECT 'nguoi_dung' AS bang, COUNT(*) AS so_ban_ghi FROM nguoi_dung
UNION ALL SELECT 'su_kien', COUNT(*) FROM su_kien
UNION ALL SELECT 'loai_ve', COUNT(*) FROM loai_ve
UNION ALL SELECT 'ghe', COUNT(*) FROM ghe
UNION ALL SELECT 'don_ve', COUNT(*) FROM don_ve
UNION ALL SELECT 've', COUNT(*) FROM ve
UNION ALL SELECT 'quet_ve', COUNT(*) FROM quet_ve
UNION ALL SELECT 'ma_giam_gia', COUNT(*) FROM ma_giam_gia
UNION ALL SELECT 'giu_cho', COUNT(*) FROM giu_cho
ORDER BY bang;
