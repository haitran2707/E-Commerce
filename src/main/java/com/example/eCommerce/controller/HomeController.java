package com.example.eCommerce.controller;

import com.example.eCommerce.model.NguoiDung;
import com.example.eCommerce.service.NguoiDungService;
import com.example.eCommerce.service.SanPhamService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class HomeController {

    @Autowired
    private SanPhamService sanPhamService;

    @Autowired
    private NguoiDungService nguoiDungService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("sanPhams", sanPhamService.findAll());
        return "login";
    }

    @GetMapping("/client/home")
    public String homeAfterLogin(Model model) {
        model.addAttribute("sanPhams", sanPhamService.findAll());
        return "/client/home";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("nguoiDung", new NguoiDung());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("nguoiDung") @Valid NguoiDung nguoiDung, BindingResult result) {
        if (result.hasErrors()) {
            System.out.println("Lỗi binding: " + result.getAllErrors());
            return "register";
        }
        System.out.println("Quyen từ form: " + nguoiDung.getQuyen());
        nguoiDung.setMatKhau(passwordEncoder.encode(nguoiDung.getMatKhau()));
        nguoiDungService.save(nguoiDung);
        return "redirect:/login";
    }
    
//    @GetMapping("/dashboard")
//    public String dashboard(Authentication authentication) {
//        if (authentication != null && authentication.isAuthenticated()) {
//            boolean isAdmin = authentication.getAuthorities().stream()
//                    .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
//            if (isAdmin) {
//                return "redirect:/admin/index"; // ADMIN → /admin/products
//            }
//        }
//        return "redirect:/client/home"; // USER → /home
//    }
}