package com.example.eCommerce.service;

import com.example.eCommerce.model.ChiTietDonHang;
import com.example.eCommerce.model.DonHang;
import com.example.eCommerce.model.SanPham;
import com.example.eCommerce.repository.ChiTietDonHangRepository;
import com.example.eCommerce.repository.DonHangRepository;
import com.example.eCommerce.repository.SanPhamRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class DonHangService {

    @Autowired
    private DonHangRepository donHangRepository;

    @Autowired
    private SanPhamRepository sanPhamRepository;
    
    @Autowired
    private ChiTietDonHangRepository chiTietDonHangRepository;
    
    public List<DonHang> findByTrangThai(String trangThai) {
        return donHangRepository.findByTrangThai(trangThai);
    }
    
    public List<DonHang> findAll() {
        return donHangRepository.findAll();
    }

    public Optional<DonHang> findById(String id) {
        return donHangRepository.findById(id);
    }

    public List<DonHang> searchByKeyword(String keyword) {
        return donHangRepository.findByMaDHContainingIgnoreCaseOrNguoiNhanContainingIgnoreCase(keyword, keyword);
    }
    
    public List<ChiTietDonHang> findChiTietByDonHangId(String maDH) {
        return chiTietDonHangRepository.findByDonHangMaDH(maDH);
    }
    
    @Transactional
    public DonHang save(DonHang donHang) {
        ChiTietDonHang chiTiet = donHang.getChiTietDonHang();
        if (chiTiet != null) {
            SanPham sanPham = sanPhamRepository.findById(chiTiet.getMaSP())
                    .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại: " + chiTiet.getMaSP()));
            if (sanPham.getSoLuong() < chiTiet.getSoLuong()) {
                throw new RuntimeException("Sản phẩm " + sanPham.getTenSP() + " không đủ số lượng tồn kho.");
            }
            sanPham.setSoLuong(sanPham.getSoLuong() - chiTiet.getSoLuong());
            sanPhamRepository.save(sanPham);
        }
        return donHangRepository.save(donHang);
    }
    
    @Transactional
    public DonHang updateStatus(DonHang donHang) {
        return donHangRepository.save(donHang);
    }
    
    public List<DonHang> findByNguoiDung(String maND) {
        return donHangRepository.findByNguoiDungMaND(maND);
    }

    public List<DonHang> findByNguoiDungAndTrangThai(String maND, String trangThai) {
        return donHangRepository.findByNguoiDungMaNDAndTrangThai(maND, trangThai);
    }
    
    public Optional<DonHang> findByMaDHAndNguoiDung(String maDH, String maND) {
        return donHangRepository.findByMaDHAndNguoiDungMaND(maDH, maND);
    }
    
    public void delete(String id) {
        donHangRepository.deleteById(id);
    }
    public long count() {
        return donHangRepository.count(); // Sử dụng count() từ JpaRepository
    }
 // Thống kê doanh thu theo ngày
    public Map<String, Double> getRevenueByDay() {
        List<DonHang> donHangs = donHangRepository.findAll();
        Map<String, Double> revenueByDay = new HashMap<>();
        
        for (DonHang donHang : donHangs) {
            String ngayLap = donHang.getNgayLap(); // Giả sử ngayLap là định dạng "yyyy-MM-dd"
            if (ngayLap != null) {
                revenueByDay.merge(ngayLap, donHang.getTongTien(), Double::sum);
            }
        }
        return revenueByDay;
    }

    // Thống kê doanh thu theo tháng
    public Map<String, Double> getRevenueByMonth() {
        List<DonHang> donHangs = donHangRepository.findAll();
        Map<String, Double> revenueByMonth = new HashMap<>();
        
        for (DonHang donHang : donHangs) {
            String ngayLap = donHang.getNgayLap();
            if (ngayLap != null && ngayLap.length() >= 7) { // Lấy "yyyy-MM"
                String month = ngayLap.substring(0, 7);
                revenueByMonth.merge(month, donHang.getTongTien(), Double::sum);
            }
        }
        return revenueByMonth;
    }
    
    public String generateMaDH() {
        long count = donHangRepository.count(); // Đếm số lượng loại sản phẩm hiện có
        return String.valueOf(count + 1); // Tạo mã dạng ND001, ND002, ...
    }
}