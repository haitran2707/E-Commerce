package com.example.eCommerce.model;

import jakarta.persistence.*;

@Entity
@Table(name = "donhang")
public class DonHang {

    @Id
    @Column(name = "MADH")
    private String maDH;

    @Column(name = "NgayLap")
    private String ngayLap;

    @Column(name = "NguoiNhan")
    private String nguoiNhan;

    @Column(name = "SDT")
    private String sdt;

    @Column(name = "DiaChi")
    private String diaChi;

    @Column(name = "PhuongThucTT")
    private String phuongThucTT;

    @Column(name = "TongTien")
    private double tongTien;

    @Column(name = "TrangThai")
    private String trangThai;

    @ManyToOne
    @JoinColumn(name = "MAND")
    private NguoiDung nguoiDung;

    @OneToOne(mappedBy = "donHang", cascade = CascadeType.ALL, orphanRemoval = true)
    private ChiTietDonHang chiTietDonHang;

    // Getters và Setters
    public String getMaDH() { return maDH; }
    public void setMaDH(String maDH) { this.maDH = maDH; }
    public String getNgayLap() { return ngayLap; }
    public void setNgayLap(String ngayLap) { this.ngayLap = ngayLap; }
    public String getNguoiNhan() { return nguoiNhan; }
    public void setNguoiNhan(String nguoiNhan) { this.nguoiNhan = nguoiNhan; }
    public String getSdt() { return sdt; }
    public void setSdt(String sdt) { this.sdt = sdt; }
    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }
    public String getPhuongThucTT() { return phuongThucTT; }
    public void setPhuongThucTT(String phuongThucTT) { this.phuongThucTT = phuongThucTT; }
    public double getTongTien() { return tongTien; }
    public void setTongTien(double tongTien) { this.tongTien = tongTien; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public NguoiDung getNguoiDung() { return nguoiDung; }
    public void setNguoiDung(NguoiDung nguoiDung) { this.nguoiDung = nguoiDung; }
    public ChiTietDonHang getChiTietDonHang() { return chiTietDonHang; }
    public void setChiTietDonHang(ChiTietDonHang chiTietDonHang) { this.chiTietDonHang = chiTietDonHang; }
}