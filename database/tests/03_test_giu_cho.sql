-- 1. Kiem tra thoi han giu cho
SELECT
    id,
    ROUND(
        EXTRACT(EPOCH FROM (giu_den_luc - created_at)) / 60,
        2
    ) AS so_phut_giu
FROM giu_cho;

SELECT
    ghe_id,
    COUNT(*) AS so_luot_giu
FROM giu_cho
WHERE ghe_id IS NOT NULL
  AND giu_den_luc > NOW()
GROUP BY ghe_id
HAVING COUNT(*) > 1;
