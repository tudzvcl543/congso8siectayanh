-- 1. Thong ke so luong ve theo trang thai
SELECT
    trang_thai,
    COUNT(*) AS tong_so_ve
FROM ve
GROUP BY trang_thai
ORDER BY trang_thai;

-- 2. Doi chieu trang thai ve voi lich su quet
SELECT
    v.trang_thai,
    COUNT(DISTINCT v.id) AS tong_so_ve,
    COUNT(DISTINCT q.id) AS so_ve_co_lich_su_quet
FROM ve v
LEFT JOIN quet_ve q ON q.ve_id = v.id
GROUP BY v.trang_thai
ORDER BY v.trang_thai;
