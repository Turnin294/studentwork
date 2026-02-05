package com.xmy.studentwork.config;

import cn.hutool.core.util.StrUtil;
import com.xmy.studentwork.common.util.JwtUtils;
import com.xmy.studentwork.service.impl.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final UserDetailsServiceImpl userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        log.info("Processing request: {}, AuthHeader: {}", request.getRequestURI(), authHeader);

        if (StrUtil.isNotBlank(authHeader)) {
            // 兼容有没有 Bearer 前缀的情况
            String token = authHeader.startsWith("Bearer ") ? authHeader.substring(7) : authHeader;

            // 校验 Token
            if (jwtUtils.verify(token)) {
                String username = jwtUtils.getUsername(token);
                log.info("Token verified. Username: {}", username);

                if (StrUtil.isNotBlank(username) && SecurityContextHolder.getContext().getAuthentication() == null) {
                    // 加载用户信息
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                    // 构建认证对象
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // 放入上下文
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    log.info("User authenticated: {}", username);
                }
            } else {
                log.warn("Token verify failed or expired.");
            }
        } else {
            log.info("No valid Authorization header found for {}", request.getRequestURI());
        }
        chain.doFilter(request, response);
    }
}
