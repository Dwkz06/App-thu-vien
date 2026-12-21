package com.example.quanlythuvien.model;

public class PhieuTra {
    private int maPhieuTra;
    private int maPhieuMuon;
    private String ngayTra;
    private String tinhTrangSach;
    private String ghiChu;

    public PhieuTra() {
    }

    public PhieuTra(int maPhieuTra, int maPhieuMuon, String ngayTra, String tinhTrangSach, String ghiChu) {
        this.maPhieuTra = maPhieuTra;
        this.maPhieuMuon = maPhieuMuon;
        this.ngayTra = ngayTra;
        this.tinhTrangSach = tinhTrangSach;
        this.ghiChu = ghiChu;
    }

    public int getMaPhieuTra() {
        return maPhieuTra;
    }

    public void setMaPhieuTra(int maPhieuTra) {
        this.maPhieuTra = maPhieuTra;
    }

    public int getMaPhieuMuon() {
        return maPhieuMuon;
    }

    public void setMaPhieuMuon(int maPhieuMuon) {
        this.maPhieuMuon = maPhieuMuon;
    }

    public String getNgayTra() {
        return ngayTra;
    }

    public void setNgayTra(String ngayTra) {
        this.ngayTra = ngayTra;
    }

    public String getTinhTrangSach() {
        return tinhTrangSach;
    }

    public void setTinhTrangSach(String tinhTrangSach) {
        this.tinhTrangSach = tinhTrangSach;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    @Override
    public String toString() {
        return "PhieuTra{" +
                "maPhieuTra=" + maPhieuTra +
                ", maPhieuMuon=" + maPhieuMuon +
                ", ngayTra='" + ngayTra + '\'' +
                ", tinhTrangSach='" + tinhTrangSach + '\'' +
                ", ghiChu='" + ghiChu + '\'' +
                '}';
    }
}
