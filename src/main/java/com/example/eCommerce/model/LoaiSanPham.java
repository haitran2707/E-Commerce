package com.example.eCommerce.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "loaisanpham")
public class LoaiSanPham {

    @Id
    @Column(name = "MaLoaiSP")
    private String maLoaiSP;

    @Column(name = "TenLoaiSP")
    private String tenLoaiSP;

    @OneToMany(mappedBy = "loaiSanPham", cascade = CascadeType.ALL)
    private List<SanPham> sanPhams;

    // Getters và Setters
    public String getMaLoaiSP() { return maLoaiSP; }
    public void setMaLoaiSP(String maLoaiSP) { this.maLoaiSP = maLoaiSP; }
    public String getTenLoaiSP() { return tenLoaiSP; }
    public void setTenLoaiSP(String tenLoaiSP) { this.tenLoaiSP = tenLoaiSP; }
    public List<SanPham> getSanPhams() { return sanPhams; }
    public void setSanPhams(List<SanPham> sanPhams) { this.sanPhams = sanPhams; }
}