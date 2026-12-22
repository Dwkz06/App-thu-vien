package com.example.quanlythuvien.model;

public class ChiTietPhieuMuon {
    private int maChiTiet;
    private int maPhieuMuon;
    private int maSach;
    private int soLuong;

    public ChiTietPhieuMuon() {
    }

    public ChiTietPhieuMuon(int maChiTiet, int maPhieuMuon, int maSach, int soLuong) {
        this.maChiTiet = maChiTiet;
        this.maPhieuMuon = maPhieuMuon;
        this.maSach = maSach;
        this.soLuong = soLuong;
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

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    @Override
    public String toString() {
        return "ChiTiet #" + maChiTiet + " - Sach #" + maSach + " (SL: " + soLuong + ")";
    }
}
