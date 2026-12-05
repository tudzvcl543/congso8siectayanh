-- 1. Thong ke so luong loai ve theo su kien
SELECT
    su_kien_id,
    COUNT(*) AS so_loai_ve
FROM loai_ve
GROUP BY su_kien_id
ORDER BY su_kien_id;

-- 2. Doi chieu so ve da ban va so ve thuc te
SELECT
    lv.id AS loai_ve_id,
    lv.ten AS ten_loai_ve,
    lv.da_ban AS so_ve_da_ban,
    COUNT(v.id) AS so_ve_thuc_te
FROM loai_ve lv
LEFT JOIN ve v ON v.loai_ve_id = lv.id
GROUP BY lv.id, lv.ten, lv.da_ban
ORDER BY lv.id;
