package com.example.eCommerce.repository;

import com.example.eCommerce.model.DonHang;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DonHangRepository extends JpaRepository<DonHang, String> {
	List<DonHang> findByNguoiDungMaND(String maND);
    List<DonHang> findByNguoiDungMaNDAndTrangThai(String maND, String trangThai);
    List<DonHang> findByTrangThai(String trangThai);
    List<DonHang> findByMaDHContainingIgnoreCaseOrNguoiNhanContainingIgnoreCase(String maDH, String nguoiNhan);
    Optional<DonHang> findByMaDHAndNguoiDungMaND(String maDH, String maND);
}