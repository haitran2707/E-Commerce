package com.example.eCommerce.repository;

import com.example.eCommerce.model.ChiTietDonHang;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ChiTietDonHangRepository extends JpaRepository<ChiTietDonHang, String> {
	List<ChiTietDonHang> findByDonHangMaDH(String maDH);
}