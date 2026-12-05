-- 1. Kiem tra han su dung ma giam gia
SELECT
    id,
    ma,
    han_dung,
    CASE
        WHEN han_dung < NOW() THEN 'DA_HET_HAN'
        ELSE 'CON_HAN'
    END AS trang_thai
FROM ma_giam_gia
ORDER BY id;

-- 2. Kiem tra so luot da dung va gioi han
SELECT
    id,
    ma,
    da_dung,
    so_luot_toi_da,
    CASE
        WHEN da_dung > so_luot_toi_da THEN 'VUOT_GIOI_HAN'
        ELSE 'HOP_LE'
    END AS ket_qua
FROM ma_giam_gia
ORDER BY id;
