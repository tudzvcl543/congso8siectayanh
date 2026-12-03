package vn.edu.vhu.ltdd.eventmanagementadmin;

public class LoaiVe {

    private int id;
    private int suKienId;
    private String ten;
    private double gia;
    private int soLuong;
    private int daBan;
    private String moBanLuc;
    private String dongBanLuc;

    public LoaiVe(int id, int suKienId, String ten, double gia,
                  int soLuong, int daBan, String moBanLuc, String dongBanLuc) {
        this.id = id;
        this.suKienId = suKienId;
        this.ten = ten;
        this.gia = gia;
        this.soLuong = soLuong;
        this.daBan = daBan;
        this.moBanLuc = moBanLuc;
        this.dongBanLuc = dongBanLuc;
    }

    public int getId() {
        return id;
    }

    public int getSuKienId() {
        return suKienId;
    }

    public String getTen() {
        return ten;
    }

    public double getGia() {
        return gia;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public int getDaBan() {
        return daBan;
    }

    public int getSoLuongConLai() {
        return soLuong - daBan;
    }

    public String getMoBanLuc() {
        return moBanLuc;
    }

    public String getDongBanLuc() {
        return dongBanLuc;
    }

    public void capNhat(String ten, double gia, int soLuong,
                        String moBanLuc, String dongBanLuc) {
        this.ten = ten;
        this.gia = gia;
        this.soLuong = soLuong;
        this.moBanLuc = moBanLuc;
        this.dongBanLuc = dongBanLuc;
    }

}