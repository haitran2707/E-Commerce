package com.example.eCommerce.config;

import com.example.eCommerce.model.NguoiDung;
import com.example.eCommerce.service.NguoiDungService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private NguoiDungService nguoiDungService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        HttpSession session = request.getSession();
        String username = authentication.getName();
        NguoiDung nguoiDung = nguoiDungService.findByTaiKhoan(username);
        if (nguoiDung == null) {
            System.out.println("NguoiDung not found for username: " + username);
            response.sendRedirect("/login?error");
            return;
        }
        session.setAttribute("nguoiDung", nguoiDung);
        System.out.println("Saved nguoiDung to session: " + nguoiDung.getMaND() + ", Quyen: " + nguoiDung.getQuyen());

        // Chuyển hướng dựa trên vai trò
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ADMIN"));
        if (isAdmin) {
            System.out.println("Redirecting to /admin/index for user: " + username);
            response.sendRedirect("/admin/index");
        } else {
            System.out.println("Redirecting to /client/home for user: " + username);
            response.sendRedirect("/client/home");
        }
    }
}