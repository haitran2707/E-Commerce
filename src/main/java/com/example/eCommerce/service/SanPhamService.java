package com.example.eCommerce.service;

import com.example.eCommerce.model.SanPham;
import com.example.eCommerce.repository.SanPhamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class SanPhamService {

    @Autowired
    private SanPhamRepository sanPhamRepository;

    public List<SanPham> findAll() {
        return sanPhamRepository.findAll();
    }
    
    public List<SanPham> searchByKeyword(String keyword) {
        return sanPhamRepository.findByMaSPContainingIgnoreCaseOrTenSPContainingIgnoreCase(keyword, keyword);
    }

    public SanPham findById(String id) {
    	System.out.println("Tìm thấy sản phẩm: " + id);
        SanPham sanPham = sanPhamRepository.findById(id).orElse(null);
        if (sanPham == null) {
            System.err.println("Không tìm thấy sản phẩm: " + id);
        }
        return sanPham;
    }

    public Page<SanPham> findAll(Pageable pageable) {
        return sanPhamRepository.findAll(pageable);
    }
    
 // Tìm kiếm sản phẩm theo từ khóa (mã hoặc tên)
    public Page<SanPham> searchByKeyword(String keyword, Pageable pageable) {
        return sanPhamRepository.findByMaSPContainingOrTenSPContaining(keyword, keyword, pageable);
    }

    // Tìm sản phẩm theo loại sản phẩm
    public Page<SanPham> findByLoaiSP(String maLoaiSP, Pageable pageable) {
        return sanPhamRepository.findByLoaiSanPham_MaLoaiSP(maLoaiSP, pageable);
    }
    
    public void save(SanPham sanPham) {
    	// Tự động tạo mã sản phẩm nếu maSP rỗng
        if (sanPham.getMaSP() == null || sanPham.getMaSP().isEmpty()) {
            sanPham.setMaSP(generateMaSP());
        }

        // Tính giá sau khuyến mãi nếu có
        if (sanPham.getKm() != null && !sanPham.getKm().isEmpty()) {
            try {
                double discountPercent = Double.parseDouble(sanPham.getKm().replace("%", ""));
                sanPham.setGiaSauKM(sanPham.getDonGia() * (1 - discountPercent / 100));
            } catch (NumberFormatException e) {
                sanPham.setGiaSauKM(sanPham.getDonGia()); // Nếu không parse được, giữ nguyên giá gốc
            }
        } else {
            sanPham.setGiaSauKM(sanPham.getDonGia()); // Không có khuyến mãi, giá sau KM = giá gốc
        }
        sanPhamRepository.save(sanPham);
    }

    public void delete(String id) {
        sanPhamRepository.deleteById(id);
    }
    
    public long count() {
        return sanPhamRepository.count(); // Sử dụng count() từ JpaRepository
    }
    
    
 // Phương thức sinh mã tự động
    private String generateMaSP() {
        long count = sanPhamRepository.count();
        return String.valueOf(count + 1);
    }
}