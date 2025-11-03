package com.example.eCommerce.repository;

import com.example.eCommerce.model.GioHang;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface GioHangRepository extends JpaRepository<GioHang, String> {
	// Tìm giỏ hàng theo maND
    List<GioHang> findByNguoiDungMaND(String maND);

    // Xóa toàn bộ giỏ hàng của một người dùng
    void deleteByNguoiDungMaND(String maND);

    List<GioHang> findByMaGHIn(@Param("maGHs") List<String> maGHs);
	
    @Transactional
    @Modifying
    @Query("DELETE FROM GioHang gh WHERE gh.maGH IN :maGHs")
	void deleteByMaGHIn(@Param("maGHs") List<String> maGHs);
}