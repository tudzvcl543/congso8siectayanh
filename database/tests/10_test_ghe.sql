SELECT
    ghe_id,
    COUNT(*) AS so_ve
FROM ve
WHERE ghe_id IS NOT NULL
GROUP BY ghe_id
HAVING COUNT(*) > 1;


-- 2. Kiem tra ghe bi gan cho nhieu ve
SELECT
    ghe_id,
    COUNT(*) AS so_ve
FROM ve
WHERE ghe_id IS NOT NULL
GROUP BY ghe_id
HAVING COUNT(*) > 1;
