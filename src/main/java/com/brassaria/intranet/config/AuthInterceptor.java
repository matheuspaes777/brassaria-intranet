package com.brassaria.intranet.config;

import com.brassaria.intranet.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** Leitura (GET) é pública; escrita na API exige "Authorization: Bearer <token>". */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final AuthService auth;

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        if ("GET".equals(req.getMethod()) || "OPTIONS".equals(req.getMethod())) return true;
        String header = req.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ") && auth.tokenValido(header.substring(7))) return true;
        res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Faça login para continuar");
        return false;
    }
}
