-- 1. Thong ke ma QR
SELECT
    COUNT(*) AS tong_so_ve,
    COUNT(ma_qr) AS so_ve_co_ma_qr,
    COUNT(DISTINCT ma_qr) AS so_ma_qr_khac_nhau
FROM ve;

-- 2. Kiem tra ma QR bi trung
SELECT
    ma_qr,
    COUNT(*) AS so_lan_xuat_hien
FROM ve
GROUP BY ma_qr
HAVING COUNT(*) > 1;
