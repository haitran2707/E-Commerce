package com.example.eCommerce.controller;

import com.example.eCommerce.model.ChiTietDonHang;
import com.example.eCommerce.model.DonHang;
import com.example.eCommerce.model.LoaiSanPham;
import com.example.eCommerce.model.NguoiDung;
import com.example.eCommerce.model.SanPham;
import com.example.eCommerce.service.DonHangService;
import com.example.eCommerce.service.LoaiSanPhamService;
import com.example.eCommerce.service.NguoiDungService;
import com.example.eCommerce.service.SanPhamService;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import jakarta.validation.Valid;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private SanPhamService sanPhamService;

    @Autowired
    private DonHangService donHangService;

    @Autowired
    private LoaiSanPhamService loaiSanPhamService;

    @Autowired
    private NguoiDungService nguoiDungService;
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate; // Để gửi WebSocket message
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/index")
    public String adminIndex(Model model) {
        // Giả định: Truyền số liệu tổng quan (có thể lấy từ các service)
        model.addAttribute("totalProducts", sanPhamService.count());
        model.addAttribute("totalOrders", donHangService.count());
        model.addAttribute("totalTypeProducts", loaiSanPhamService.count());
        model.addAttribute("totalUsers", nguoiDungService.count());
        model.addAttribute("totalRevenues", donHangService.count());
        return "admin/index";
    }
    
    // CRUD cho SanPham
    @GetMapping("/products")
    public String listProducts(Model model, @RequestParam(value = "keyword", required = false) String keyword) {
        List<SanPham> sanPhams;
        if (keyword != null && !keyword.trim().isEmpty()) {
            // Tìm kiếm theo maSP hoặc tenSP
            sanPhams = sanPhamService.searchByKeyword(keyword);
        } else {
            sanPhams = sanPhamService.findAll();
        }
        model.addAttribute("sanPhams", sanPhams);
        model.addAttribute("keyword", keyword); // Giữ giá trị keyword để hiển thị trong form
        return "admin/products";
    }

    @GetMapping("/products/add")
    public String addProductForm(Model model) {
        model.addAttribute("sanPham", new SanPham());
        model.addAttribute("loaiSanPhams", loaiSanPhamService.findAll());
        return "admin/add-product";
    }

    @PostMapping("/products/add")
    public String addProduct(@ModelAttribute SanPham sanPham) {
        sanPhamService.save(sanPham);
        return "redirect:/admin/products";
    }

    @GetMapping("/products/edit/{id}")
    public String editProductForm(@PathVariable String id, Model model) {
        model.addAttribute("sanPham", sanPhamService.findById(id));
        model.addAttribute("loaiSanPhams", loaiSanPhamService.findAll());
        return "admin/edit-products";
    }

    @PostMapping("/products/edit")
    public String editProduct(@ModelAttribute SanPham sanPham) {
        sanPhamService.save(sanPham);
        return "redirect:/admin/products";
    }

    @GetMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable String id) {
        sanPhamService.delete(id);
        return "redirect:/admin/products";
    }

    // CRUD cho DonHang
    @GetMapping("/don-hang")
    public String listDonHang(Model model, 
                              @RequestParam(value = "status", required = false, defaultValue = "all") String status,
                              @RequestParam(value = "keyword", required = false) String keyword,
                              @RequestParam(value = "success", required = false) String success,
                              @RequestParam(value = "error", required = false) String error) {
        List<DonHang> donHangs;
        String displayStatus;
        String dbStatus = status;
        if (keyword != null && !keyword.trim().isEmpty()) {
        	donHangs = donHangService.searchByKeyword(keyword);
            displayStatus = "Tìm kiếm: " + keyword;
        } else {
            switch (status) {
                case "all":
                    donHangs = donHangService.findAll();
                    displayStatus = "Tất cả";
                    break;
                case "pending":
                    donHangs = donHangService.findByTrangThai("Chờ xác nhận");
                    displayStatus = "Chờ xác nhận";
                    break;
                case "shipping":
                    donHangs = donHangService.findByTrangThai("Vận chuyển");
                    displayStatus = "Vận chuyển";
                    break;
                case "delivered":
                    donHangs = donHangService.findByTrangThai("Đã giao");
                    displayStatus = "Đã giao";
                    break;
                case "cancelled":
                    donHangs = donHangService.findByTrangThai("Đã hủy");
                    displayStatus = "Đã hủy";
                    break;
                default:
                    donHangs = donHangService.findAll();
                    displayStatus = "Tất cả";
                    dbStatus = "all";
            }
        }
        model.addAttribute("donHangs", donHangs);
        model.addAttribute("currentStatus", dbStatus);
        model.addAttribute("displayStatus", displayStatus);
        if (success != null) {
            model.addAttribute("success", success);
        }
        if (error != null) {
            model.addAttribute("error", error);
        }
        return "admin/don-hang";
    }

    
    @GetMapping("/don-hang/add")
    public String addDonHangForm(Model model) {
        model.addAttribute("donHang", new DonHang());
        return "admin/add-don-hang";
    }

    @PostMapping("/don-hang/update-status")
    @ResponseBody
    @Transactional
    public ResponseEntity<?> updateOrderStatus(@RequestBody Map<String, String> payload) {
        String maDH = payload.get("maDH");
        String trangThai = payload.get("trangThai");

        Map<String, Object> response = new HashMap<>();
        try {
            DonHang donHang = donHangService.findById(maDH)
                    .orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại"));

            // Không cho phép cập nhật sang "Đã hủy"
            if ("Đã hủy".equals(trangThai)) {
                response.put("error", "Không thể cập nhật trạng thái thành 'Đã hủy'");
                return ResponseEntity.badRequest().body(response);
            }

            // Cập nhật trạng thái
            donHang.setTrangThai(trangThai);
            donHangService.updateStatus(donHang); // Sử dụng updateStatus thay vì save

            // Gửi thông báo WebSocket tới client
            Map<String, Object> message = new HashMap<>();
            message.put("maDH", maDH);
            message.put("trangThai", trangThai);
            message.put("maND", donHang.getNguoiDung().getMaND());
            messagingTemplate.convertAndSendToUser(
                    donHang.getNguoiDung().getMaND(),
                    "/queue/order-updates",
                    message
            );

            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @PostMapping("/don-hang/add")
    @Transactional
    public String addDonHang(@ModelAttribute @Valid DonHang donHang, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "admin/add-don-hang";
        }
        try {
            donHangService.save(donHang);
            return "redirect:/admin/don-hang?success=" + URLEncoder.encode("Thêm đơn hàng thành công", StandardCharsets.UTF_8);
        } catch (Exception e) {
            model.addAttribute("error", "Lỗi khi thêm đơn hàng: " + e.getMessage());
            return "admin/add-don-hang";
        }
    }

    @GetMapping("/don-hang/edit/{id}")
    public String editDonHangForm(@PathVariable String id, Model model) {
        Optional<DonHang> donHang = donHangService.findById(id);
        if (donHang == null) {
            return "redirect:/admin/don-hang?error=" + URLEncoder.encode("Đơn hàng không tồn tại", StandardCharsets.UTF_8);
        }
        model.addAttribute("donHang", donHang);
        return "admin/edit-don-hang";
    }

    @PostMapping("/don-hang/edit")
    @Transactional
    public String editDonHang(@ModelAttribute @Valid DonHang donHang, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "admin/edit-don-hang";
        }
        try {
            donHangService.save(donHang);
            return "redirect:/admin/don-hang?success=" + URLEncoder.encode("Cập nhật đơn hàng thành công", StandardCharsets.UTF_8);
        } catch (Exception e) {
            model.addAttribute("error", "Lỗi khi cập nhật đơn hàng: " + e.getMessage());
            return "admin/edit-don-hang";
        }
    }

    @PostMapping("/don-hang/delete")
    @Transactional
    public String deleteDonHang(@RequestParam("maDH") String maDH, Model model) {
        try {
            Optional<DonHang> donHangOptional = donHangService.findById(maDH);
            if (donHangOptional.isEmpty()) {
                return "redirect:/admin/don-hang?error=" + URLEncoder.encode("Đơn hàng không tồn tại", StandardCharsets.UTF_8);
            }
            DonHang donHang = donHangOptional.get();
            if (!"Đã hủy".equals(donHang.getTrangThai())) {
                return "redirect:/admin/don-hang?error=" + URLEncoder.encode("Chỉ có thể xóa đơn hàng đã hủy", StandardCharsets.UTF_8);
            }
            donHangService.delete(maDH);
            return "redirect:/admin/don-hang?success=" + URLEncoder.encode("Xóa đơn hàng thành công", StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "redirect:/admin/don-hang?error=" + URLEncoder.encode("Lỗi khi xóa đơn hàng: " + e.getMessage(), StandardCharsets.UTF_8);
        }
    }
    
    @GetMapping("/don-hang/detail/{maDH}")
    @ResponseBody
    public ResponseEntity<?> getOrderDetail(@PathVariable String maDH) {
        Map<String, Object> response = new HashMap<>();
        try {

            // Lấy danh sách chi tiết đơn hàng (sản phẩm) từ service
            List<ChiTietDonHang> chiTietDonHangs = donHangService.findChiTietByDonHangId(maDH);

            // Chuyển đổi danh sách chi tiết đơn hàng thành định dạng phù hợp
            List<Map<String, Object>> sanPhams = chiTietDonHangs.stream().map(chiTiet -> {
                Map<String, Object> sanPham = new HashMap<>();
                sanPham.put("maDH", maDH);
                sanPham.put("tenSP", chiTiet.getSanPham().getTenSP());
                sanPham.put("hinhAnh", chiTiet.getSanPham().getHinhAnh());
                sanPham.put("soLuong", chiTiet.getSoLuong());
                sanPham.put("donGia", chiTiet.getDonGia());
                sanPham.put("thanhTien", chiTiet.getSoLuong() * chiTiet.getDonGia());
                return sanPham;
            }).collect(Collectors.toList());

            // Thêm thông tin danh sách sản phẩm vào response           
            response.put("sanPhams", sanPhams);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", "Lỗi khi lấy chi tiết đơn hàng: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // CRUD cho LoaiSanPham 
    @GetMapping("/loai-san-pham")
    public String listLoaiSanPham(Model model, @RequestParam(value ="keyword", required = false) String keyword) {
        List<LoaiSanPham> loaiSanPhams;
        if (keyword != null && !keyword.trim().isEmpty()) {
            // Tìm kiếm theo maSP hoặc tenSP
        	loaiSanPhams = loaiSanPhamService.searchByKeyword(keyword);
        } else {
        	loaiSanPhams = loaiSanPhamService.findAll();
        }
        model.addAttribute("loaiSanPhams", loaiSanPhams);
        model.addAttribute("keyword", keyword); // Giữ giá trị keyword để hiển thị trong form
        return "admin/loai-san-pham";
    }

    @GetMapping("/loai-san-pham/add")
    public String addLoaiSanPhamForm(Model model) {
        model.addAttribute("loaiSanPham", new LoaiSanPham());
        return "admin/add-loai-san-pham";
    }

    @PostMapping("/loai-san-pham/add")
    public String addLoaiSanPham(@ModelAttribute LoaiSanPham loaiSanPham) {
        loaiSanPhamService.save(loaiSanPham);
        return "redirect:/admin/loai-san-pham";
    }

    @GetMapping("/loai-san-pham/edit/{id}")
    public String editLoaiSanPhamForm(@PathVariable String id, Model model) {
        model.addAttribute("loaiSanPham", loaiSanPhamService.findById(id));
        return "admin/edit-loai-san-pham";
    }

    @PostMapping("/loai-san-pham/edit")
    public String editLoaiSanPham(@ModelAttribute LoaiSanPham loaiSanPham) {
        loaiSanPhamService.save(loaiSanPham);
        return "redirect:/admin/loai-san-pham";
    }

    @GetMapping("/loai-san-pham/delete/{id}")
    public String deleteLoaiSanPham(@PathVariable String id) {
        loaiSanPhamService.delete(id);
        return "redirect:/admin/loai-san-pham";
    }

    // CRUD cho NguoiDung
    @GetMapping("/nguoi-dung")
    public String listNguoiDung(Model model, @RequestParam(value ="keyword", required = false) String keyword) {
        List<NguoiDung> nguoiDungs;
        if (keyword != null && !keyword.trim().isEmpty()) {
            // Tìm kiếm theo maSP hoặc tenSP
            nguoiDungs = nguoiDungService.searchByKeyword(keyword);
        } else {
            nguoiDungs = nguoiDungService.findAll();
        }
        model.addAttribute("nguoiDungs", nguoiDungs);
        model.addAttribute("keyword", keyword); // Giữ giá trị keyword để hiển thị trong form
        return "admin/nguoi-dung";
    }

    @GetMapping("/nguoi-dung/add")
    public String addNguoiDungForm(Model model) {
        model.addAttribute("nguoiDung", new NguoiDung());
        return "admin/add-nguoi-dung";
    }

    @PostMapping("/nguoi-dung/add")
    public String addNguoiDung(@ModelAttribute NguoiDung nguoiDung) {
        nguoiDung.setMatKhau(passwordEncoder.encode(nguoiDung.getMatKhau())); // Mã hóa mật khẩu
        nguoiDungService.save(nguoiDung);
        return "redirect:/admin/nguoi-dung";
    }

    @GetMapping("/nguoi-dung/edit/{id}")
    public String editNguoiDungForm(@PathVariable String id, Model model) {
        model.addAttribute("nguoiDung", nguoiDungService.findById(id));
        return "admin/edit-nguoi-dung";
    }

    @PostMapping("/nguoi-dung/edit")
    public String editNguoiDung(@ModelAttribute NguoiDung nguoiDung) {
        // Nếu mật khẩu được thay đổi, mã hóa lại
        if (nguoiDung.getMatKhau() != null && !nguoiDung.getMatKhau().isEmpty()) {
            nguoiDung.setMatKhau(passwordEncoder.encode(nguoiDung.getMatKhau()));
        }
        nguoiDungService.save(nguoiDung);
        return "redirect:/admin/nguoi-dung";
    }

    @GetMapping("/nguoi-dung/delete/{id}")
    public String deleteNguoiDung(@PathVariable String id) {
        nguoiDungService.delete(id);
        return "redirect:/admin/nguoi-dung";
    }
    
    // Thống kê
    @GetMapping("/thong-ke")
    public String thongKe(Model model) {
        // Thống kê doanh thu theo ngày
        Map<String, Double> revenueByDay = donHangService.getRevenueByDay();
        model.addAttribute("revenueByDay", revenueByDay);

        // Thống kê doanh thu theo tháng
        Map<String, Double> revenueByMonth = donHangService.getRevenueByMonth();
        model.addAttribute("revenueByMonth", revenueByMonth);

        return "admin/thong-ke";
    }
}