
-- KIEM THU CAC KHOA NGOAI TRONG DATABASE

-- 1. Loai ve khong co su kien hop le
SELECT 'loai_ve -> su_kien' AS kiem_thu, COUNT(*) AS loi
FROM loai_ve lv
LEFT JOIN su_kien sk ON lv.su_kien_id = sk.id
WHERE sk.id IS NULL

UNION ALL

-- 2. Khu vuc khong co su kien hop le
SELECT 'khu_vuc -> su_kien', COUNT(*)
FROM khu_vuc kv
LEFT JOIN su_kien sk ON kv.su_kien_id = sk.id
WHERE sk.id IS NULL

UNION ALL

-- 3. Ghe khong co khu vuc hop le
SELECT 'ghe -> khu_vuc', COUNT(*)
FROM ghe g
LEFT JOIN khu_vuc kv ON g.khu_vuc_id = kv.id
WHERE kv.id IS NULL

UNION ALL

-- 4. Don ve khong co nguoi dung hop le
SELECT 'don_ve -> nguoi_dung', COUNT(*)
FROM don_ve dv
LEFT JOIN nguoi_dung nd ON dv.nguoi_dung_id = nd.id
WHERE nd.id IS NULL

UNION ALL

-- 5. Don ve khong co su kien hop le
SELECT 'don_ve -> su_kien', COUNT(*)
FROM don_ve dv
LEFT JOIN su_kien sk ON dv.su_kien_id = sk.id
WHERE sk.id IS NULL

UNION ALL

-- 6. Ve khong co don ve hop le
SELECT 've -> don_ve', COUNT(*)
FROM ve v
LEFT JOIN don_ve dv ON v.don_ve_id = dv.id
WHERE dv.id IS NULL

UNION ALL

-- 7. Ve khong co loai ve hop le
SELECT 've -> loai_ve', COUNT(*)
FROM ve v
LEFT JOIN loai_ve lv ON v.loai_ve_id = lv.id
WHERE lv.id IS NULL

UNION ALL

-- 8. Ve khong co chu so huu hop le
SELECT 've -> nguoi_dung', COUNT(*)
FROM ve v
LEFT JOIN nguoi_dung nd ON v.chu_so_huu_id = nd.id
WHERE nd.id IS NULL

UNION ALL

-- 9. Luot quet khong co ve hop le
SELECT 'quet_ve -> ve', COUNT(*)
FROM quet_ve qv
LEFT JOIN ve v ON qv.ve_id = v.id
WHERE v.id IS NULL

UNION ALL

-- 10. Chuyen nhuong khong co ve hop le
SELECT 'chuyen_nhuong -> ve', COUNT(*)
FROM chuyen_nhuong cn
LEFT JOIN ve v ON cn.ve_id = v.id
WHERE v.id IS NULL;
