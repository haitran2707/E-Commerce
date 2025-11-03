package com.example.eCommerce.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "nguoidung")
public class NguoiDung {

    @Id
    @Column(name = "MAND")
    private String maND;

    @Column(name = "HoTen")
    private String hoTen;

    @Column(name = "SDT")
    private String sdt;

    @Column(name = "Email")
    private String email;

    @Column(name = "TaiKhoan")
    private String taiKhoan;

    @Column(name = "MatKhau")
    private String matKhau;

    @Column(name = "Quyen")
    private String quyen;

    @OneToMany(mappedBy = "nguoiDung", cascade = CascadeType.ALL)
    private List<DonHang> donHangs;

    @OneToMany(mappedBy = "nguoiDung", cascade = CascadeType.ALL)
    private List<GioHang> gioHangs;

    // Getters và Setters
    public String getMaND() { return maND; }
    public void setMaND(String maND) { this.maND = maND; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public String getSdt() { return sdt; }
    public void setSdt(String sdt) { this.sdt = sdt; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTaiKhoan() { return taiKhoan; }
    public void setTaiKhoan(String taiKhoan) { this.taiKhoan = taiKhoan; }
    public String getMatKhau() { return matKhau; }
    public void setMatKhau(String matKhau) { this.matKhau = matKhau; }
    public String getQuyen() { return quyen; }
    public void setQuyen(String quyen) { this.quyen = quyen; }
    public List<DonHang> getDonHangs() { return donHangs; }
    public void setDonHangs(List<DonHang> donHangs) { this.donHangs = donHangs; }
    public List<GioHang> getGioHangs() { return gioHangs; }
    public void setGioHangs(List<GioHang> gioHangs) { this.gioHangs = gioHangs; }
}