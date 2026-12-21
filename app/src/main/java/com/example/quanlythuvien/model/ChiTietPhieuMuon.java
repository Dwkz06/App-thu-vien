package com.example.quanlythuvien.model;

public class ChiTietPhieuMuon {
    private int maChiTiet;
    private int maPhieuMuon;
    private int maSach;
    private int soLuongMuon;

    public ChiTietPhieuMuon() {
    }

    public ChiTietPhieuMuon(int maChiTiet, int maPhieuMuon, int maSach, int soLuongMuon) {
        this.maChiTiet = maChiTiet;
        this.maPhieuMuon = maPhieuMuon;
        this.maSach = maSach;
        this.soLuongMuon = soLuongMuon;
    }

    public int getMaChiTiet() {
        return maChiTiet;
    }

    public void setMaChiTiet(int maChiTiet) {
        this.maChiTiet = maChiTiet;
    }

    public int getMaPhieuMuon() {
        return maPhieuMuon;
    }

    public void setMaPhieuMuon(int maPhieuMuon) {
        this.maPhieuMuon = maPhieuMuon;
    }

    public int getMaSach() {
        return maSach;
    }

    public void setMaSach(int maSach) {
        this.maSach = maSach;
    }

    public int getSoLuongMuon() {
        return soLuongMuon;
    }

    public void setSoLuongMuon(int soLuongMuon) {
        this.soLuongMuon = soLuongMuon;
    }

    @Override
    public String toString() {
        return "ChiTietPhieuMuon{" +
                "maChiTiet=" + maChiTiet +
                ", maPhieuMuon=" + maPhieuMuon +
                ", maSach=" + maSach +
                ", soLuongMuon=" + soLuongMuon +
                '}';
    }
}
