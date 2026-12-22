package com.example.quanlythuvien.model;

public class Sach {
    private int maSach;
    private String maCode;
    private String tenSach;
    private String tacGia;
    private String nhaXuatBan;
    private Integer namXuatBan;
    private Integer maTheLoai;
    private int tongSoLuong;
    private int soLuongCon;
    private String anhBia;
    private String moTa;
    private int noiBat;

    public Sach() {
    }

    public Sach(int maSach, String maCode, String tenSach, String tacGia,
                String nhaXuatBan, Integer namXuatBan, Integer maTheLoai,
                int tongSoLuong, int soLuongCon, String anhBia, String moTa, int noiBat) {
        this.maSach = maSach;
        this.maCode = maCode;
        this.tenSach = tenSach;
        this.tacGia = tacGia;
        this.nhaXuatBan = nhaXuatBan;
        this.namXuatBan = namXuatBan;
        this.maTheLoai = maTheLoai;
        this.tongSoLuong = tongSoLuong;
        this.soLuongCon = soLuongCon;
        this.anhBia = anhBia;
        this.moTa = moTa;
        this.noiBat = noiBat;
    }

    public int getMaSach() {
        return maSach;
    }

    public void setMaSach(int maSach) {
        this.maSach = maSach;
    }

    public String getMaCode() {
        return maCode;
    }

    public void setMaCode(String maCode) {
        this.maCode = maCode;
    }

    public String getTenSach() {
        return tenSach;
    }

    public void setTenSach(String tenSach) {
        this.tenSach = tenSach;
    }

    public String getTacGia() {
        return tacGia;
    }

    public void setTacGia(String tacGia) {
        this.tacGia = tacGia;
    }

    public String getNhaXuatBan() {
        return nhaXuatBan;
    }

    public void setNhaXuatBan(String nhaXuatBan) {
        this.nhaXuatBan = nhaXuatBan;
    }

    public Integer getNamXuatBan() {
        return namXuatBan;
    }

    public void setNamXuatBan(Integer namXuatBan) {
        this.namXuatBan = namXuatBan;
    }

    public Integer getMaTheLoai() {
        return maTheLoai;
    }

    public void setMaTheLoai(Integer maTheLoai) {
        this.maTheLoai = maTheLoai;
    }

    public int getTongSoLuong() {
        return tongSoLuong;
    }

    public void setTongSoLuong(int tongSoLuong) {
        this.tongSoLuong = tongSoLuong;
    }

    public int getSoLuongCon() {
        return soLuongCon;
    }

    public void setSoLuongCon(int soLuongCon) {
        this.soLuongCon = soLuongCon;
    }

    public String getAnhBia() {
        return anhBia;
    }

    public void setAnhBia(String anhBia) {
        this.anhBia = anhBia;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public int getNoiBat() {
        return noiBat;
    }

    public void setNoiBat(int noiBat) {
        this.noiBat = noiBat;
    }

    @Override
    public String toString() {
        return maCode + " - " + tenSach;
    }
}
