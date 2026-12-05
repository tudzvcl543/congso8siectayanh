-- 1. Thong ke du lieu chuyen nhuong
SELECT
    COUNT(*) AS tong_giao_dich,
    COUNT(DISTINCT ve_id) AS so_ve_duoc_chuyen,
    COUNT(ma_qr_moi) AS so_ma_qr_moi
FROM chuyen_nhuong;

SELECT
    COUNT(*) AS tong_giao_dich,
    COUNT(*) FILTER (
        WHERE v.id IS NULL
    ) AS ve_khong_ton_tai,
    COUNT(*) FILTER (
        WHERE nd1.id IS NULL
    ) AS nguoi_chuyen_khong_ton_tai,
    COUNT(*) FILTER (
        WHERE nd2.id IS NULL
    ) AS nguoi_nhan_khong_ton_tai
FROM chuyen_nhuong cn
LEFT JOIN ve v ON cn.ve_id = v.id
LEFT JOIN nguoi_dung nd1 ON cn.tu_nguoi_id = nd1.id
LEFT JOIN nguoi_dung nd2 ON cn.den_nguoi_id = nd2.id;
