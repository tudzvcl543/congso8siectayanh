-- Read-only compatibility check. Canonical DDL is database/01_create_tables.sql.
SELECT * FROM public.nguoi_dung, public.su_kien, public.loai_ve, public.khu_vuc,
public.ghe, public.giu_cho, public.ma_giam_gia, public.don_ve, public.ve,
public.quet_ve, public.chuyen_nhuong LIMIT 0;
