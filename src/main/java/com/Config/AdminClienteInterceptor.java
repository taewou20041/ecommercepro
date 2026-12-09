package com.Config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
//gg
@Component
public class AdminClienteInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null && auth.isAuthenticated()) {
            boolean esAdmin = auth.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .anyMatch(r -> r.equals("ROLE_ADMIN"));

            String uri = request.getRequestURI();

            // Si es ADMIN y está intentando acceder a rutas de cliente, redirigir a admin panel
            if (esAdmin && (uri.equals("/") || uri.startsWith("/carrito") || uri.startsWith("/mi-cuenta") || uri.equals("/mis-pedidos"))) {
                response.sendRedirect("/admin/panel");
                return false;
            }
        }

        return true;
    }
}

