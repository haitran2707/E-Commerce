package com.example.eCommerce.service;

import com.example.eCommerce.model.NguoiDung;
import com.example.eCommerce.repository.NguoiDungRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NguoiDungService {

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    public List<NguoiDung> findAll() {
        return nguoiDungRepository.findAll();
    }

    public NguoiDung findById(String id) {
        return nguoiDungRepository.findById(id).orElse(null);
    }
    public List<NguoiDung> searchByKeyword(String keyword) {
        return nguoiDungRepository.findByMaNDContainingIgnoreCaseOrHoTenContainingIgnoreCaseOrTaiKhoanContainingIgnoreCase(keyword, keyword, keyword);
    }
    
    public boolean isHoTenExists(String hoTen) {
        return nguoiDungRepository.existsByHoTen(hoTen);
    }

    public boolean isTaiKhoanExists(String taiKhoan) {
        return nguoiDungRepository.existsByTaiKhoan(taiKhoan);
    }
    
    public boolean isEmailExists(String email) {
        return nguoiDungRepository.existsByEmail(email);
    }
    
    public void save(NguoiDung nguoiDung) {
        // Kiểm tra nếu là tạo mới (maND rỗng hoặc null)
        if (nguoiDung.getMaND() == null || nguoiDung.getMaND().trim().isEmpty()) {
            nguoiDung.setMaND(generateMaND());

            // Kiểm tra trùng lặp khi tạo mới
            if (nguoiDungRepository.existsByHoTen(nguoiDung.getHoTen())) {
                throw new IllegalStateException("Họ tên '" + nguoiDung.getHoTen() + "' đã tồn tại!");
            }
            if (nguoiDungRepository.existsByTaiKhoan(nguoiDung.getTaiKhoan())) {
                throw new IllegalStateException("Tài khoản '" + nguoiDung.getTaiKhoan() + "' đã tồn tại!");
            }
            if (nguoiDungRepository.existsByEmail(nguoiDung.getEmail())) {
                throw new IllegalStateException("Email '" + nguoiDung.getEmail() + "' đã tồn tại!");
            }
        } else {
            // Trường hợp cập nhật: Kiểm tra nếu có thay đổi taiKhoan, hoTen, email
            NguoiDung existingNguoiDung = nguoiDungRepository.findById(nguoiDung.getMaND())
                    .orElseThrow(() -> new IllegalStateException("Người dùng không tồn tại"));

            // Chỉ kiểm tra trùng lặp nếu giá trị thay đổi
            if (!existingNguoiDung.getTaiKhoan().equals(nguoiDung.getTaiKhoan()) &&
                nguoiDungRepository.existsByTaiKhoan(nguoiDung.getTaiKhoan())) {
                throw new IllegalStateException("Tài khoản '" + nguoiDung.getTaiKhoan() + "' đã tồn tại!");
            }
            if (!existingNguoiDung.getHoTen().equals(nguoiDung.getHoTen()) &&
                nguoiDungRepository.existsByHoTen(nguoiDung.getHoTen())) {
                throw new IllegalStateException("Họ tên '" + nguoiDung.getHoTen() + "' đã tồn tại!");
            }
            if (!existingNguoiDung.getEmail().equals(nguoiDung.getEmail()) &&
                nguoiDungRepository.existsByEmail(nguoiDung.getEmail())) {
                throw new IllegalStateException("Email '" + nguoiDung.getEmail() + "' đã tồn tại!");
            }
        }

        nguoiDungRepository.save(nguoiDung);
    }

    public void delete(String id) {
        nguoiDungRepository.deleteById(id);
    }

    public NguoiDung findByTaiKhoan(String taiKhoan) {
        return nguoiDungRepository.findByTaiKhoan(taiKhoan);
    }
    
    public long count() {
        return nguoiDungRepository.count(); // Sử dụng count() từ JpaRepository
    }
    
    private String generateMaND() {
        long count = nguoiDungRepository.count(); // Đếm số lượng loại sản phẩm hiện có
        return String.valueOf(count + 1); // Tạo mã dạng ND001, ND002, ...
    }
}