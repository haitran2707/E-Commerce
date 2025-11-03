package com.example.eCommerce.model;

import jakarta.persistence.*;

import java.io.Serializable;
import java.util.List;

@Entity
@Table(name = "sanpham")
public class SanPham implements Serializable{
	private static final long serialVersionUID = 1L;
    @Id
    @Column(name = "MASP")
    private String maSP;

    @Column(name = "TenSP")
    private String tenSP;

    @Column(name = "HinhAnh")
    private String hinhAnh;

    @Column(name = "DonGia")
    private double donGia;

    @Column(name = "SoLuong")
    private int soLuong;

    @Column(name = "KM")
    private String km;

    @Column(name = "GiaSauKM")
    private double giaSauKM;

    @Column(name = "MoTa")
    private String moTa;

    @Column(name = "TrangThai")
    private String trangThai;
    
    @Column(name = "LuotXem")
    private int luotXem = 0;

    @ManyToOne
    @JoinColumn(name = "MaLoaiSP")
    private LoaiSanPham loaiSanPham;

    @OneToMany(mappedBy = "sanPham", cascade = CascadeType.ALL)
    private List<ChiTietDonHang> chiTietDonHangs;

    @OneToMany(mappedBy = "sanPham", cascade = CascadeType.ALL)
    private List<GioHang> gioHangs;

    // Getters và Setters
    public String getMaSP() { return maSP; }
    public void setMaSP(String maSP) { this.maSP = maSP; }
    public String getTenSP() { return tenSP; }
    public void setTenSP(String tenSP) { this.tenSP = tenSP; }
    public String getHinhAnh() { return hinhAnh; }
    public void setHinhAnh(String hinhAnh) { this.hinhAnh = hinhAnh; }
    public double getDonGia() { return donGia; }
    public void setDonGia(double donGia) { this.donGia = donGia; }
    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }
    public String getKm() { return km; }
    public void setKm(String km) { this.km = km; }
    public double getGiaSauKM() { return giaSauKM; }
    public void setGiaSauKM(double giaSauKM) { this.giaSauKM = giaSauKM; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public LoaiSanPham getLoaiSanPham() { return loaiSanPham; }
    public void setLoaiSanPham(LoaiSanPham loaiSanPham) { this.loaiSanPham = loaiSanPham; }
    public List<ChiTietDonHang> getChiTietDonHangs() { return chiTietDonHangs; }
    public void setChiTietDonHangs(List<ChiTietDonHang> chiTietDonHangs) { this.chiTietDonHangs = chiTietDonHangs; }
    public List<GioHang> getGioHangs() { return gioHangs; }
    public void setGioHangs(List<GioHang> gioHangs) { this.gioHangs = gioHangs; }
    public int getLuotXem() { return luotXem; }
    public void setLuotXem(int luotXem) { this.luotXem = luotXem; }
}