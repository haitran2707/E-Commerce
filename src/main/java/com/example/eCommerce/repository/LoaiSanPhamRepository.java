package com.example.eCommerce.repository;

import com.example.eCommerce.model.LoaiSanPham;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoaiSanPhamRepository extends JpaRepository<LoaiSanPham, String> {
	List<LoaiSanPham> findByMaLoaiSPContainingIgnoreCaseOrTenLoaiSPContainingIgnoreCase(String maLoaiSP, String tenLoaiSP);
}