package vn.edu.vhu.ltdd.eventmanagementadmin;

public class SuKien {

    private String ten;
    private String moTa;
    private String diaDiem;
    private String thoiGianBatDau;
    private String thoiGianKetThuc;
    private String trangThai;
    private String anhBia;

    public SuKien(String ten, String moTa, String diaDiem,
                  String thoiGianBatDau, String thoiGianKetThuc,
                  String trangThai, String anhBia) {

        this.ten = ten;
        this.moTa = moTa;
        this.diaDiem = diaDiem;
        this.thoiGianBatDau = thoiGianBatDau;
        this.thoiGianKetThuc = thoiGianKetThuc;
        this.trangThai = trangThai;
        this.anhBia = anhBia;
    }

    public String getTen() {
        return ten;
    }

    public String getMoTa() {
        return moTa;
    }

    public String getDiaDiem() {
        return diaDiem;
    }

    public String getThoiGianBatDau() {
        return thoiGianBatDau;
    }

    public String getThoiGianKetThuc() {
        return thoiGianKetThuc;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public String getAnhBia() {
        return anhBia;
    }

    public void capNhat(String ten, String moTa, String diaDiem,
                        String batDau, String ketThuc,
                        String trangThai, String anhBia) {

        this.ten = ten;
        this.moTa = moTa;
        this.diaDiem = diaDiem;
        this.thoiGianBatDau = batDau;
        this.thoiGianKetThuc = ketThuc;
        this.trangThai = trangThai;
        this.anhBia = anhBia;
    }

    @Override
    public String toString() {
        return ten
                + "\nĐịa điểm: " + diaDiem
                + "\nBắt đầu: " + thoiGianBatDau
                + "\nKết thúc: " + thoiGianKetThuc
                + "\nTrạng thái: " + trangThai;
    }
}