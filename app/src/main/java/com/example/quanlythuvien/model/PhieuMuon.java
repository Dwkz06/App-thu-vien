package com.example.quanlythuvien.model;

public class PhieuMuon {
    private int maPhieuMuon;
    private int maNguoiDung;
    private String ngayYeuCau;
    private String ngayMuon;
    private String hanTra;
    private String trangThai;
    private String ghiChu;

    public PhieuMuon() {
    }

    public PhieuMuon(int maPhieuMuon, int maNguoiDung, String ngayYeuCau, String ngayMuon, String hanTra, String trangThai, String ghiChu) {
        this.maPhieuMuon = maPhieuMuon;
        this.maNguoiDung = maNguoiDung;
        this.ngayYeuCau = ngayYeuCau;
        this.ngayMuon = ngayMuon;
        this.hanTra = hanTra;
        this.trangThai = trangThai;
        this.ghiChu = ghiChu;
    }

    public int getMaPhieuMuon() {
        return maPhieuMuon;
    }

    public void setMaPhieuMuon(int maPhieuMuon) {
        this.maPhieuMuon = maPhieuMuon;
    }

    public int getMaNguoiDung() {
        return maNguoiDung;
    }

    public void setMaNguoiDung(int maNguoiDung) {
        this.maNguoiDung = maNguoiDung;
    }

    public String getNgayYeuCau() {
        return ngayYeuCau;
    }

    public void setNgayYeuCau(String ngayYeuCau) {
        this.ngayYeuCau = ngayYeuCau;
    }

    public String getNgayMuon() {
        return ngayMuon;
    }

    public void setNgayMuon(String ngayMuon) {
        this.ngayMuon = ngayMuon;
    }

    public String getHanTra() {
        return hanTra;
    }

    public void setHanTra(String hanTra) {
        this.hanTra = hanTra;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    @Override
    public String toString() {
        return "PhieuMuon{" +
                "maPhieuMuon=" + maPhieuMuon +
                ", maNguoiDung=" + maNguoiDung +
                ", ngayYeuCau='" + ngayYeuCau + '\'' +
                ", ngayMuon='" + ngayMuon + '\'' +
                ", hanTra='" + hanTra + '\'' +
                ", trangThai='" + trangThai + '\'' +
                ", ghiChu='" + ghiChu + '\'' +
                '}';
    }
}
