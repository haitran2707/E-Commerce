package com.example.eCommerce.model;

import java.io.Serializable;

import jakarta.persistence.*;

@Entity
@Table(name = "giohang")
public class GioHang implements Serializable {
	private static final long serialVersionUID = 1L;
    @Id
    @Column(name = "MAGH")
    private String maGH;

    @Column(name = "MASP")
    private String maSP;

    @Column(name = "MAND")
    private String maND;

    @Column(name = "SoLuong")
    private int soLuong;

    @Column(name = "DonGia")
    private double donGia;

    @ManyToOne
    @JoinColumn(name = "MAND", insertable = false, updatable = false)
    private NguoiDung nguoiDung;

    @ManyToOne
    @JoinColumn(name = "MASP", insertable = false, updatable = false)
    private SanPham sanPham;

    // Getters và Setters
    public String getMaGH() { return maGH; }
    public void setMaGH(String maGH) { this.maGH = maGH; }
    public String getMaSP() { return maSP; }
    public void setMaSP(String maSP) { this.maSP = maSP; }
    public String getMaND() { return maND; }
    public void setMaND(String maND) { this.maND = maND; }
    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }
    public double getDonGia() { return donGia; }
    public void setDonGia(double donGia) { this.donGia = donGia; }
    public NguoiDung getNguoiDung() { return nguoiDung; }
    public void setNguoiDung(NguoiDung nguoiDung) { this.nguoiDung = nguoiDung; }
    public SanPham getSanPham() { return sanPham; }
    public void setSanPham(SanPham sanPham) { this.sanPham = sanPham; }
}