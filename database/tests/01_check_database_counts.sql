SELECT
    'nguoi_dung' AS ten_bang,
    COUNT(*) AS so_luong
FROM nguoi_dung

UNION ALL

SELECT 'su_kien', COUNT(*) FROM su_kien
UNION ALL SELECT 'loai_ve', COUNT(*) FROM loai_ve
UNION ALL SELECT 'khu_vuc', COUNT(*) FROM khu_vuc
UNION ALL SELECT 'ghe', COUNT(*) FROM ghe
UNION ALL SELECT 'giu_cho', COUNT(*) FROM giu_cho
UNION ALL SELECT 'don_ve', COUNT(*) FROM don_ve
UNION ALL SELECT 've', COUNT(*) FROM ve
UNION ALL SELECT 'quet_ve', COUNT(*) FROM quet_ve
UNION ALL SELECT 'ma_giam_gia', COUNT(*) FROM ma_giam_gia
UNION ALL SELECT 'chuyen_nhuong', COUNT(*) FROM chuyen_nhuong

ORDER BY ten_bang;
