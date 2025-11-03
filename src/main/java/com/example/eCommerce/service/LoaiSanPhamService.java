package com.example.eCommerce.service;

import com.example.eCommerce.model.LoaiSanPham;
import com.example.eCommerce.repository.LoaiSanPhamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class LoaiSanPhamService {
    @Autowired
    private LoaiSanPhamRepository loaiSanPhamRepository;

    public List<LoaiSanPham> findAll() {
        return loaiSanPhamRepository.findAll();
    }

    public LoaiSanPham findById(String id) {
        return loaiSanPhamRepository.findById(id).orElse(null);
    }
    
    public List<LoaiSanPham> searchByKeyword(String keyword) {
        return loaiSanPhamRepository.findByMaLoaiSPContainingIgnoreCaseOrTenLoaiSPContainingIgnoreCase(keyword, keyword);
    }


    public void save(LoaiSanPham loaiSanPham) {
        // Gán mã tự động nếu chưa có
        if (loaiSanPham.getMaLoaiSP() == null || loaiSanPham.getMaLoaiSP().trim().isEmpty()) {
            loaiSanPham.setMaLoaiSP(generateMaLoaiSP());
        }
        loaiSanPhamRepository.save(loaiSanPham);
    }

    public void delete(String id) {
        loaiSanPhamRepository.deleteById(id);
    }
    
    public long count() {
        return loaiSanPhamRepository.count(); // Sử dụng count() từ JpaRepository
    }
    
 // Phương thức sinh mã tự động
    private String generateMaLoaiSP() {
        long count = loaiSanPhamRepository.count(); // Đếm số lượng loại sản phẩm hiện có
        return String.valueOf(count + 1); // Tạo mã LSP001 ...
    }
}