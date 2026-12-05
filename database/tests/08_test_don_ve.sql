-- 1. Thong ke so luong ghe theo trang thai
SELECT
    trang_thai,
    COUNT(*) AS so_luong
FROM ghe
GROUP BY trang_thai
ORDER BY trang_thai;

-- 2. Thong ke tong so ghe
SELECT
    COUNT(*) AS tong_so_ghe
FROM ghe;
