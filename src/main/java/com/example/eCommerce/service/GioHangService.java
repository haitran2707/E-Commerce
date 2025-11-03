package com.example.eCommerce.service;

import com.example.eCommerce.model.GioHang;
import com.example.eCommerce.repository.GioHangRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GioHangService {

    @Autowired
    private GioHangRepository gioHangRepository;

    // Lấy danh sách giỏ hàng của một người dùng dựa trên maND
    public List<GioHang> findByNguoiDung(String maND) {
        return gioHangRepository.findByNguoiDungMaND(maND);
    }

    // Tìm giỏ hàng theo maGH
    public GioHang findById(String maGH) {
        return gioHangRepository.findById(maGH).orElse(null);
    }

    // Lưu hoặc cập nhật giỏ hàng
    public GioHang save(GioHang gioHang) {
        return gioHangRepository.save(gioHang);
    }

    // Xóa một mục giỏ hàng theo maGH
    public void deleteByMaGH(String maGH) {
        gioHangRepository.deleteById(maGH);
    }

    @Transactional
    // Xóa toàn bộ giỏ hàng của một người dùng
    public void clearByNguoiDung(String maND) {
        gioHangRepository.deleteByNguoiDungMaND(maND);
    }
    
    public List<GioHang> findByMaGHIn(List<String> maGHs) {
        return gioHangRepository.findByMaGHIn(maGHs);
    }
    
    @Transactional
    public void deleteByMaGHIn(List<String> maGHs) {
        gioHangRepository.deleteByMaGHIn(maGHs);
    }
    
    public String generateMaGH() {
        long count = gioHangRepository.count(); // Đếm số lượng loại sản phẩm hiện có
        return String.valueOf(count + 1); // Tạo mã dạng ND001, ND002, ...
    }
}