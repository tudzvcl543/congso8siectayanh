-- 1. Thong ke nguoi dung theo vai tro
SELECT
    vai_tro,
    COUNT(*) AS so_luong
FROM nguoi_dung
GROUP BY vai_tro
ORDER BY vai_tro;

-- 2. Kiem tra so dien thoai nguoi dung
SELECT
    COUNT(*) AS tong_nguoi_dung,
    COUNT(so_dien_thoai) AS so_nguoi_co_sdt,
    COUNT(*) FILTER (
        WHERE so_dien_thoai IS NULL
    ) AS so_nguoi_thieu_sdt
FROM nguoi_dung;
