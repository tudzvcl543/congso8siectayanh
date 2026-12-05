-- 1. Thong ke ket qua quet ve
SELECT
    ket_qua,
    COUNT(*) AS so_luong
FROM quet_ve
GROUP BY ket_qua
ORDER BY ket_qua;

-- 2. Kiem tra ve co nhieu lan quet hop le
SELECT
    ve_id,
    COUNT(*) AS so_lan_quet,
    COUNT(*) FILTER (
        WHERE ket_qua = 'HOP_LE'
    ) AS so_lan_hop_le
FROM quet_ve
GROUP BY ve_id
HAVING COUNT(*) FILTER (
    WHERE ket_qua = 'HOP_LE'
) > 1;
