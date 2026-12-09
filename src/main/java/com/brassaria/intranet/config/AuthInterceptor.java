package com.brassaria.intranet.config;

import com.brassaria.intranet.model.Perfil;
import com.brassaria.intranet.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Autorização: leitura (GET) é pública; escrita exige ADMIN.
 * Exceções são marcadas no controller com @AreaLogada ou @SomenteAdmin.
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final AuthService auth;

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        if ("OPTIONS".equals(req.getMethod())) return true;

        // decide pelo controller que o Spring escolheu, não pelo texto da URL
        Class<?> controller = handler instanceof HandlerMethod h ? h.getBeanType() : Object.class;
        boolean areaLogada = controller.isAnnotationPresent(AreaLogada.class);
        boolean somenteAdmin = controller.isAnnotationPresent(SomenteAdmin.class);
        boolean leitura = "GET".equals(req.getMethod()) || "HEAD".equals(req.getMethod());
        if (leitura && !areaLogada && !somenteAdmin) return true;

        var sessao = auth.sessao(req.getHeader("Authorization")).orElse(null);
        if (sessao == null) {
            res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Faça login para continuar");
            return false;
        }
        if (!areaLogada && sessao.perfil() != Perfil.ADMIN) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Apenas administradores");
            return false;
        }
        req.setAttribute("usuarioId", sessao.usuarioId());
        return true;
    }
}