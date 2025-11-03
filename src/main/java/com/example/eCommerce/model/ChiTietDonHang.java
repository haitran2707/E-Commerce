package com.example.eCommerce.model;

import jakarta.persistence.*;

@Entity
@Table(name = "chitietdonhang")
public class ChiTietDonHang {

    @Id
    @Column(name = "MaDH")
    private String maDH;

    @Column(name = "MASP")
    private String maSP;

    @Column(name = "SoLuong")
    private int soLuong;

    @Column(name = "DonGia")
    private double donGia;

    @OneToOne
    @JoinColumn(name = "MaDH", insertable = false, updatable = false)
    private DonHang donHang;

    @ManyToOne
    @JoinColumn(name = "MASP", insertable = false, updatable = false)
    private SanPham sanPham;

    // Getters và Setters
    public String getMaDH() { return maDH; }
    public void setMaDH(String maDH) { this.maDH = maDH; }
    public String getMaSP() { return maSP; }
    public void setMaSP(String maSP) { this.maSP = maSP; }
    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }
    public double getDonGia() { return donGia; }
    public void setDonGia(double donGia) { this.donGia = donGia; }
    public DonHang getDonHang() { return donHang; }
    public void setDonHang(DonHang donHang) { this.donHang = donHang; }
    public SanPham getSanPham() { return sanPham; }
    public void setSanPham(SanPham sanPham) { this.sanPham = sanPham; }
}