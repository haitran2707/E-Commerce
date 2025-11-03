package com.example.eCommerce.controller;


import com.example.eCommerce.model.ChiTietDonHang;
import com.example.eCommerce.model.DonHang;
import com.example.eCommerce.model.GioHang;
import com.example.eCommerce.model.NguoiDung;
import com.example.eCommerce.model.SanPham;
import com.example.eCommerce.repository.DonHangRepository;
import com.example.eCommerce.repository.SanPhamRepository;
import com.example.eCommerce.service.DonHangService;
import com.example.eCommerce.service.GioHangService;
import com.example.eCommerce.service.LoaiSanPhamService;
import com.example.eCommerce.service.NguoiDungService;
import com.example.eCommerce.service.SanPhamService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/client")
public class ClientController {

    @Autowired
    private SanPhamService sanPhamService;

    @Autowired
    private LoaiSanPhamService loaiSanPhamService;
    
    @Autowired
    private GioHangService gioHangService;
    
    @Autowired
    private DonHangService donHangService;
    
    @Autowired
    private NguoiDungService nguoiDungService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private DonHangRepository donHangRepository;

    @Autowired
    private SanPhamRepository sanPhamRepository;

    @GetMapping("/sanpham")
    public String listProducts(
            Model model,
            @RequestParam(value = "search", required = false) String keyword,
            @RequestParam(value = "loaiSP", required = false) String loaiSP,
            @RequestParam(value = "sort", required = false) String sort,
            @RequestParam(value = "page", defaultValue = "1") int page) {
        int pageSize = 4;
        Pageable pageable;
        if (keyword == null && loaiSP == null && sort == null) {
            pageable = PageRequest.of(page - 1, pageSize, Sort.by("luotXem").descending());
        } else {
            pageable = PageRequest.of(page - 1, pageSize, getSort(sort));
        }
        Page<SanPham> sanPhamPage;
        if (keyword != null && !keyword.trim().isEmpty()) {
            sanPhamPage = sanPhamService.searchByKeyword(keyword, pageable);
        } else if (loaiSP != null && !loaiSP.trim().isEmpty()) {
            sanPhamPage = sanPhamService.findByLoaiSP(loaiSP, pageable);
        } else {
            sanPhamPage = sanPhamService.findAll(pageable);
        }
        model.addAttribute("sanPhams", sanPhamPage.getContent());
        model.addAttribute("currentPage", sanPhamPage.getNumber() + 1);
        model.addAttribute("totalPages", sanPhamPage.getTotalPages());
        model.addAttribute("keyword", keyword);
        model.addAttribute("loaiSP", loaiSP);
        model.addAttribute("sort", sort);
        model.addAttribute("loaiSanPhams", loaiSanPhamService.findAll());
        return "client/sanpham";
    }

    private Sort getSort(String sort) {
        if (sort == null) return Sort.unsorted();
        switch (sort) {
            case "phobien":
                return Sort.by("luotXem").descending();
            case "moinhat":
                return Sort.by("ngayTao").descending();
            case "banchay":
                return Sort.by("soLuongBan").descending();
            case "cao":
                return Sort.by("giaGoc").descending();
            case "thap":
                return Sort.by("giaGoc").ascending();
            default:
                return Sort.unsorted();
        }
    }

    @GetMapping("/sanpham/{id}")
    public String productDetail(@PathVariable String id, Model model) {
        SanPham sanPham = sanPhamService.findById(id);
        if (sanPham != null) {
            sanPham.setLuotXem(sanPham.getLuotXem() + 1);
            sanPhamService.save(sanPham);
            model.addAttribute("sanPham", sanPham);
            model.addAttribute("keyword", "");
            model.addAttribute("loaiSanPhams", loaiSanPhamService.findAll());
            return "client/chitietsp";
        }
        return "redirect:/client/sanpham";
    }

    @GetMapping("/giohang")
    public String viewCart(Model model, HttpSession session) {
        NguoiDung nguoiDung = (NguoiDung) session.getAttribute("nguoiDung");
        List<GioHang> gioHangs = nguoiDung != null ? gioHangService.findByNguoiDung(nguoiDung.getMaND()) : new ArrayList<>();
        model.addAttribute("gioHangs", gioHangs);
        model.addAttribute("keyword", "");
        model.addAttribute("loaiSanPhams", loaiSanPhamService.findAll());
        return "client/giohang";
    }

    @PostMapping("/giohang/add")
    @Transactional
    @ResponseBody
    public Map<String, Object> addToCart(@RequestBody Map<String, Object> requestData, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            String maSP = (String) requestData.get("maSP");
            Integer soLuong = requestData.get("soLuong") instanceof Number ? ((Number) requestData.get("soLuong")).intValue() : null;
            System.out.println("Adding to cart - maSP: " + maSP + ", soLuong: " + soLuong);
            if (maSP == null || maSP.trim().isEmpty()) {
                throw new Exception("Mã sản phẩm không hợp lệ");
            }
            if (soLuong == null || soLuong <= 0) {
                throw new Exception("Số lượng không hợp lệ");
            }

            NguoiDung nguoiDung = (NguoiDung) session.getAttribute("nguoiDung");
            if (nguoiDung == null) {
                throw new Exception("Vui lòng đăng nhập để thêm sản phẩm vào giỏ hàng");
            }

            SanPham sanPham = sanPhamService.findById(maSP);
            if (sanPham == null) {
                throw new Exception("Sản phẩm không tồn tại");
            }
            if (soLuong > sanPham.getSoLuong()) {
                throw new Exception("Số lượng vượt quá tồn kho");
            }

            List<GioHang> gioHangs = gioHangService.findByNguoiDung(nguoiDung.getMaND());
            GioHang existingItem = gioHangs.stream()
                    .filter(gh -> gh.getSanPham().getMaSP().equals(maSP))
                    .findFirst()
                    .orElse(null);

            if (existingItem != null) {
                int newQuantity = existingItem.getSoLuong() + soLuong;
                if (newQuantity > sanPham.getSoLuong()) {
                    throw new Exception("Tổng số lượng vượt quá tồn kho");
                }
                existingItem.setSoLuong(newQuantity);
                gioHangService.save(existingItem);
                System.out.println("Updated existing item - maGH: " + existingItem.getMaGH());
            } else {
                GioHang newItem = new GioHang();
                newItem.setMaGH(gioHangService.generateMaGH());
                newItem.setMaND(nguoiDung.getMaND());
                newItem.setMaSP(sanPham.getMaSP());
                newItem.setSoLuong(soLuong);
                newItem.setDonGia(sanPham.getGiaSauKM() > 0 ? sanPham.getGiaSauKM() : sanPham.getDonGia());
                gioHangService.save(newItem);
                System.out.println("Added new item - maGH: " + newItem.getMaGH());
            }

            response.put("success", true);
        } catch (Exception e) {
            System.out.println("Error in addToCart: " + e.getMessage());
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @PostMapping("/giohang/update/{maGH}/{change}")
    @ResponseBody
    public Map<String, Object> updateCartItem(@PathVariable String maGH, @PathVariable Integer change, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            NguoiDung nguoiDung = (NguoiDung) session.getAttribute("nguoiDung");
            if (nguoiDung == null) {
                throw new Exception("Vui lòng đăng nhập");
            }

            List<GioHang> gioHangs = gioHangService.findByNguoiDung(nguoiDung.getMaND());
            GioHang item = gioHangs.stream()
                    .filter(gh -> gh.getMaGH().equals(maGH))
                    .findFirst()
                    .orElseThrow(() -> new Exception("Mục giỏ hàng không tồn tại"));

            int newQuantity = item.getSoLuong() + change;
            if (newQuantity <= 0) {
                gioHangService.deleteByMaGH(maGH);
            } else if (newQuantity > item.getSanPham().getSoLuong()) {
                throw new Exception("Số lượng vượt quá tồn kho");
            } else {
                item.setSoLuong(newQuantity);
                gioHangService.save(item);
            }

            response.put("success", true);
        } catch (Exception e) {
            System.out.println("Error in updateCartItem: " + e.getMessage());
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @GetMapping("/giohang/delete/{maGH}")
    public String deleteCartItem(@PathVariable String maGH, HttpSession session) {
        NguoiDung nguoiDung = (NguoiDung) session.getAttribute("nguoiDung");
        if (nguoiDung == null) {
            return "redirect:/login";
        }
        gioHangService.deleteByMaGH(maGH);
        return "redirect:/client/giohang";
    }

    @GetMapping("/giohang/clear")
    public String clearCart(HttpSession session) {
        NguoiDung nguoiDung = (NguoiDung) session.getAttribute("nguoiDung");
        if (nguoiDung != null) {
            gioHangService.clearByNguoiDung(nguoiDung.getMaND());
        }
        return "redirect:/client/giohang";
    }

   

    @PostMapping("/dathang")
    public String processCheckout(@RequestParam(value = "selectedItems", required = false) List<String> selectedItems, 
                                 HttpSession session, Model model) {
        NguoiDung nguoiDung = (NguoiDung) session.getAttribute("nguoiDung");
        if (nguoiDung == null) {
            return "redirect:/login";
        }

        List<GioHang> gioHangs = gioHangService.findByNguoiDung(nguoiDung.getMaND());
        List<GioHang> selectedGioHangs = selectedItems != null && !selectedItems.isEmpty()
                ? gioHangService.findByMaGHIn(selectedItems) // Lấy tất cả sản phẩm được chọn
                : (gioHangs.isEmpty() ? new ArrayList<>() : gioHangs);

        if (selectedGioHangs.isEmpty()) {
            model.addAttribute("error", "Vui lòng chọn ít nhất một sản phẩm để đặt hàng");
            model.addAttribute("gioHangs", gioHangs);
            model.addAttribute("keyword", "");
            model.addAttribute("loaiSanPhams", loaiSanPhamService.findAll());
            return "client/giohang";
        }

        // Lưu danh sách các sản phẩm được chọn vào session
        session.setAttribute("selectedGioHangs", selectedGioHangs);
        // Tạo một đơn hàng mẫu để hiển thị thông tin người nhận
        DonHang donHang = new DonHang();
        donHang.setNguoiDung(nguoiDung);
        donHang.setNguoiNhan(nguoiDung.getHoTen());
        donHang.setSdt(nguoiDung.getSdt());
        donHang.setPhuongThucTT("Thanh toán khi nhận hàng");
        // Tính tổng tiền tạm thời (chỉ để hiển thị, sẽ tính lại khi lưu)
        double tongTien = selectedGioHangs.stream()
                .mapToDouble(gh -> gh.getDonGia() * gh.getSoLuong())
                .sum();
        donHang.setTongTien(tongTien);

        model.addAttribute("donHang", donHang);
        model.addAttribute("gioHangs", selectedGioHangs);
        model.addAttribute("keyword", "");
        model.addAttribute("loaiSanPhams", loaiSanPhamService.findAll());
        return "client/donhang";
    }
    
    @GetMapping("/donhang")
    public String viewOrders(HttpSession session, Model model,
                             @RequestParam(value = "status", required = false, defaultValue = "all") String status,
                             @RequestParam(value = "success", required = false) String success,
                             @RequestParam(value = "error", required = false) String error) {
        NguoiDung nguoiDung = (NguoiDung) session.getAttribute("nguoiDung");
        if (nguoiDung == null) {
            return "redirect:/login";
        }

        List<DonHang> donHangs;
        String displayStatus;
        String dbStatus = status;
        switch (status) {
            case "all":
                donHangs = donHangService.findByNguoiDung(nguoiDung.getMaND());
                displayStatus = "Tất cả";
                break;
            case "pending":
                donHangs = donHangService.findByNguoiDungAndTrangThai(nguoiDung.getMaND(), "Chờ xác nhận");
                displayStatus = "Chờ xác nhận";
                break;
            case "shipping":
                donHangs = donHangService.findByNguoiDungAndTrangThai(nguoiDung.getMaND(), "Vận chuyển");
                displayStatus = "Vận chuyển";
                break;
            case "delivered":
                donHangs = donHangService.findByNguoiDungAndTrangThai(nguoiDung.getMaND(), "Đã giao");
                displayStatus = "Đã giao";
                break;
            case "cancelled":
                donHangs = donHangService.findByNguoiDungAndTrangThai(nguoiDung.getMaND(), "Đã hủy");
                displayStatus = "Đã hủy";
                break;
            default:
                donHangs = donHangService.findByNguoiDung(nguoiDung.getMaND());
                displayStatus = "Tất cả";
                dbStatus = "all";
        }

        model.addAttribute("donHangs", donHangs);
        model.addAttribute("keyword", "");
        model.addAttribute("loaiSanPhams", loaiSanPhamService.findAll());
        model.addAttribute("currentStatus", dbStatus);
        model.addAttribute("displayStatus", displayStatus);
        if (success != null) {
            model.addAttribute("success", success);
        }
        if (error != null) {
            model.addAttribute("error", error);
        }
        return "client/donmua";
    }

    @PostMapping("/donhang/save")
    @Transactional
    public String saveOrder(@ModelAttribute("donHang") @Valid DonHang donHangForm, BindingResult result,
                            HttpSession session, Model model) {
        NguoiDung nguoiDung = (NguoiDung) session.getAttribute("nguoiDung");
        if (nguoiDung == null) {
            return "redirect:/login";
        }
        if (result.hasErrors()) {
            model.addAttribute("gioHangs", session.getAttribute("selectedGioHangs"));
            return "client/donhang";
        }
        @SuppressWarnings("unchecked")
        List<GioHang> selectedGioHangs = (List<GioHang>) session.getAttribute("selectedGioHangs");
        if (selectedGioHangs == null || selectedGioHangs.isEmpty()) {
            model.addAttribute("error", "Không có sản phẩm nào để thanh toán.");
            return "client/giohang";
        }

        // Tạo danh sách mã giỏ hàng để xóa sau khi lưu
        List<String> maGHsToDelete = new ArrayList<>();
        
        // Tạo một đơn hàng riêng cho mỗi sản phẩm
        for (GioHang gioHang : selectedGioHangs) {
            DonHang donHang = new DonHang();
            donHang.setNguoiDung(nguoiDung);
            donHang.setMaDH(donHangService.generateMaDH());
            donHang.setNgayLap(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            donHang.setTrangThai("Chờ xác nhận");
            donHang.setNguoiNhan(donHangForm.getNguoiNhan());
            donHang.setSdt(donHangForm.getSdt());
            donHang.setDiaChi(donHangForm.getDiaChi());
            donHang.setPhuongThucTT(donHangForm.getPhuongThucTT());
            donHang.setTongTien(gioHang.getDonGia() * gioHang.getSoLuong());

            ChiTietDonHang chiTiet = new ChiTietDonHang();
            chiTiet.setMaDH(donHang.getMaDH());
            chiTiet.setMaSP(gioHang.getSanPham().getMaSP());
            chiTiet.setSoLuong(gioHang.getSoLuong());
            chiTiet.setDonGia(gioHang.getDonGia());
            donHang.setChiTietDonHang(chiTiet);

            donHangService.save(donHang);
            maGHsToDelete.add(gioHang.getMaGH());
        }

        // Xóa các mục giỏ hàng đã được đặt
        gioHangService.deleteByMaGHIn(maGHsToDelete);
        session.removeAttribute("selectedGioHangs");
        return "redirect:/client/donhang?success=" + URLEncoder.encode("Đặt hàng thành công", StandardCharsets.UTF_8);
    }

    @PostMapping("/donhang/cancel")
    @Transactional
    public String cancelOrder(@RequestParam("maDH") String maDH, HttpSession session, Model model) {
        NguoiDung nguoiDung = (NguoiDung) session.getAttribute("nguoiDung");
        if (nguoiDung == null) {
            return "redirect:/login";
        }

        try {
            DonHang donHang = donHangRepository.findById(maDH)
                    .orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại"));
            if (!donHang.getNguoiDung().getMaND().equals(nguoiDung.getMaND())) {
                model.addAttribute("error", "Bạn không có quyền hủy đơn hàng này");
                return viewOrders(session, model, "all", null, null);
            }
            if (!"Chờ xác nhận".equals(donHang.getTrangThai())) {
                model.addAttribute("error", "Chỉ có thể hủy đơn hàng đang chờ xác nhận");
                return viewOrders(session, model, "all", null, null);
            }

            donHang.setTrangThai("Đã hủy");
            ChiTietDonHang chiTiet = donHang.getChiTietDonHang();
            if (chiTiet != null) {
                SanPham sanPham = sanPhamRepository.findById(chiTiet.getMaSP())
                        .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));
                sanPham.setSoLuong(sanPham.getSoLuong() + chiTiet.getSoLuong());
                sanPhamRepository.save(sanPham);
            }

            donHangRepository.save(donHang);
            return "redirect:/client/donhang?status=cancelled&success=" + URLEncoder.encode("Hủy đơn hàng thành công", StandardCharsets.UTF_8);
        } catch (Exception e) {
            model.addAttribute("error", "Lỗi khi hủy đơn hàng: " + e.getMessage());
            return viewOrders(session, model, "all", null, null);
        }
    }
    
    @PostMapping("/donhang/delete")
    @Transactional
    public String deleteOrder(@RequestParam("maDH") String maDH, HttpSession session, Model model) {
        NguoiDung nguoiDung = (NguoiDung) session.getAttribute("nguoiDung");
        if (nguoiDung == null) {
            return "redirect:/login";
        }

        try {
            DonHang donHang = donHangRepository.findById(maDH)
                    .orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại"));
            if (!donHang.getNguoiDung().getMaND().equals(nguoiDung.getMaND())) {
                model.addAttribute("error", "Bạn không có quyền xóa đơn hàng này");
                return viewOrders(session, model, "all", null, null);
            }
            if (!"Đã hủy".equals(donHang.getTrangThai())) {
                model.addAttribute("error", "Chỉ có thể xóa đơn hàng đã hủy");
                return viewOrders(session, model, "all", null, null);
            }

            donHangRepository.delete(donHang);
            return "redirect:/client/donhang?status=cancelled&success=" + URLEncoder.encode("Xóa đơn hàng thành công", StandardCharsets.UTF_8);
        } catch (Exception e) {
            model.addAttribute("error", "Lỗi khi xóa đơn hàng: " + e.getMessage());
            return viewOrders(session, model, "all", null, null);
        }
    }
    
    @GetMapping("/donhang/detail/{maDH}")
    @ResponseBody
    public ResponseEntity<?> getOrderDetail(@PathVariable String maDH, HttpSession session) {
        NguoiDung nguoiDung = (NguoiDung) session.getAttribute("nguoiDung");
        if (nguoiDung == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Vui lòng đăng nhập."));
        }

        try {
            DonHang donHang = donHangService.findByMaDHAndNguoiDung(maDH, nguoiDung.getMaND())
                    .orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại hoặc không thuộc về bạn."));
            
            Map<String, Object> response = new HashMap<>();
            ChiTietDonHang chiTiet = donHang.getChiTietDonHang();
            if (chiTiet != null) {
                Map<String, Object> product = new HashMap<>();
                product.put("maDH", chiTiet.getMaDH());
                product.put("tenSP", chiTiet.getSanPham() != null ? chiTiet.getSanPham().getTenSP() : "N/A");
                product.put("hinhAnh", chiTiet.getSanPham() != null ? chiTiet.getSanPham().getHinhAnh() : "N/A");
                product.put("soLuong", chiTiet.getSoLuong());
                product.put("donGia", chiTiet.getDonGia());
                product.put("thanhTien", chiTiet.getSoLuong() * chiTiet.getDonGia());
                response.put("sanPham", product);
            } else {
                response.put("sanPham", null);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
 // Thêm endpoint mới cho /client/taikhoan
    @GetMapping("/taikhoan")
    public String showTaiKhoanPage(Model model, HttpSession session) {
        NguoiDung nguoiDung = (NguoiDung) session.getAttribute("nguoiDung");
        if (nguoiDung == null) {
            return "redirect:/login?error";
        }
        // Lấy thông tin người dùng từ cơ sở dữ liệu để đảm bảo dữ liệu mới nhất
        NguoiDung updatedNguoiDung = nguoiDungService.findByTaiKhoan(nguoiDung.getTaiKhoan());
        if (updatedNguoiDung == null) {
            return "redirect:/login?error";
        }
        model.addAttribute("nguoiDung", updatedNguoiDung);
        model.addAttribute("keyword", "");
        model.addAttribute("loaiSanPhams", loaiSanPhamService.findAll());
        return "client/taikhoan"; // Trả về trang taikhoan.html
    }

    @PostMapping("/taikhoan/update")
    public String updateTaiKhoan(@ModelAttribute("nguoiDung") NguoiDung nguoiDung, Model model, HttpSession session) {
        NguoiDung sessionNguoiDung = (NguoiDung) session.getAttribute("nguoiDung");
        if (sessionNguoiDung == null) {
            return "redirect:/login?error";
        }

        // Kiểm tra thủ công các trường bắt buộc
        if (nguoiDung.getHoTen() == null || nguoiDung.getHoTen().trim().isEmpty()) {
            model.addAttribute("error", "Họ và tên không được để trống");
            model.addAttribute("keyword", "");
            model.addAttribute("loaiSanPhams", loaiSanPhamService.findAll());
            return "client/taikhoan";
        }
        if (nguoiDung.getSdt() == null || nguoiDung.getSdt().trim().isEmpty()) {
            model.addAttribute("error", "Số điện thoại không được để trống");
            model.addAttribute("keyword", "");
            model.addAttribute("loaiSanPhams", loaiSanPhamService.findAll());
            return "client/taikhoan";
        }
        if (nguoiDung.getEmail() == null || nguoiDung.getEmail().trim().isEmpty()) {
            model.addAttribute("error", "Email không được để trống");
            model.addAttribute("keyword", "");
            model.addAttribute("loaiSanPhams", loaiSanPhamService.findAll());
            return "client/taikhoan";
        }

        try {
            // Lấy thông tin người dùng hiện tại từ database
            NguoiDung existingNguoiDung = nguoiDungService.findByTaiKhoan(sessionNguoiDung.getTaiKhoan());
            if (existingNguoiDung == null) {
                model.addAttribute("error", "Người dùng không tồn tại");
                model.addAttribute("keyword", "");
                model.addAttribute("loaiSanPhams", loaiSanPhamService.findAll());
                return "client/taikhoan";
            }

            // Cập nhật các trường từ form
            existingNguoiDung.setHoTen(nguoiDung.getHoTen());
            existingNguoiDung.setSdt(nguoiDung.getSdt());
            existingNguoiDung.setEmail(nguoiDung.getEmail());

            // Kiểm tra và cập nhật mật khẩu thủ công
            String newPassword = nguoiDung.getMatKhau();
            if (newPassword != null && !newPassword.trim().isEmpty()) {
                if (newPassword.length() < 6) {
                    model.addAttribute("error", "Mật khẩu phải ít nhất 6 ký tự");
                    model.addAttribute("keyword", "");
                    model.addAttribute("loaiSanPhams", loaiSanPhamService.findAll());
                    return "client/taikhoan";
                }
                existingNguoiDung.setMatKhau(passwordEncoder.encode(newPassword));
            }

            // Lưu bản ghi hiện tại (cập nhật)
            nguoiDungService.save(existingNguoiDung);
            session.setAttribute("nguoiDung", existingNguoiDung);
            model.addAttribute("success", "Cập nhật thông tin thành công");
        } catch (Exception e) {
            System.out.println("Lỗi khi cập nhật: " + e.getMessage());
            model.addAttribute("error", "Lỗi khi cập nhật thông tin: " + e.getMessage());
        }

        model.addAttribute("nguoiDung", nguoiDung);
        model.addAttribute("keyword", "");
        model.addAttribute("loaiSanPhams", loaiSanPhamService.findAll());
        return "client/taikhoan";
    }
}