package com.example.eCommerce.repository;

import com.example.eCommerce.model.SanPham;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SanPhamRepository extends JpaRepository<SanPham, String> {
	List<SanPham> findByMaSPContainingIgnoreCaseOrTenSPContainingIgnoreCase(String maSP, String tenSP);
	// Tìm kiếm sản phẩm theo mã hoặc tên
    Page<SanPham> findByMaSPContainingOrTenSPContaining(String maSP, String tenSP, Pageable pageable);

    // Tìm kiếm sản phẩm theo mã loại sản phẩm
    Page<SanPham> findByLoaiSanPham_MaLoaiSP(String maLoaiSP, Pageable pageable);
}