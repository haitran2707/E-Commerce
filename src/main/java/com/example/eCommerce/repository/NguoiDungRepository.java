package com.example.eCommerce.repository;

import com.example.eCommerce.model.NguoiDung;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface NguoiDungRepository extends JpaRepository<NguoiDung, String> {
    NguoiDung findByTaiKhoan(String taiKhoan);
    List<NguoiDung> findByMaNDContainingIgnoreCaseOrHoTenContainingIgnoreCaseOrTaiKhoanContainingIgnoreCase(String maND, String hoTen, String taiKhoan);
    boolean existsByHoTen(String hoTen);
    boolean existsByTaiKhoan(String taiKhoan);
    boolean existsByEmail(String email);
}