package com.dockit.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.dockit.common.enums.MemberRole;
import com.dockit.common.result.R;
import com.dockit.security.DocKitUserDetailsService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final DocKitUserDetailsService userDetailsService;

    private static final String[] PUBLIC_PATHS = {
            "/", "/login", "/register", "/logout",
            "/captcha", "/find_password", "/reset_password",
            "/auth2/**",
            "/static/**", "/uploads/**",
            "/error/**",
            "/docs/**",
            "/search", "/tags", "/tag/**", "/items/**",
            "/blog/**", "/blogs/**", "/blog-*.html", "/blog-attach/**",
            // 注意：/books/**不全部公开，通过下方 authenticated 规则保护管理页
            "/api/*/content/**",
            "/attach_files/**",
    };

    // 需要登录的知识库管理路径（精确匹配，优先于阅读页的 permitAll）
    private static final String[] BOOKS_AUTH_PATHS = {
            "/books/*/edit",
            "/books/*/setting",
            "/books/*/dashboard",
            "/books/*/member/**",
            "/books/*/teams",
            "/books/*/teams/**",
            "/books/*/release",
            "/books/*/book_delete",
            "/books/*/cover",
            "/books/*/privately_owned",
            "/book",
            "/book/mine",
            "/book/create",
            "/book/copy",
    };

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, ObjectMapper objectMapper) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                    // 知识库管理路径：需要登录（优先匹配，在 permitAll 之前）
                    .requestMatchers(BOOKS_AUTH_PATHS).authenticated()
                    .requestMatchers(PUBLIC_PATHS).permitAll()
                    // 知识库阅读页（/books/{identify} 和 /books/{identify}/{docId}）：公开
                    .requestMatchers("/books/**").permitAll()
                    .requestMatchers("/manager/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                    .anyRequest().authenticated()
            )
            .formLogin(form -> form
                    .loginPage("/login")
                    .loginProcessingUrl("/login")
                    .successHandler((request, response, authentication) -> {
                        String accept = request.getHeader("Accept");
                        String xReq = request.getHeader("X-Requested-With");
                        boolean isAjax = (accept != null && accept.contains("application/json"))
                                || "XMLHttpRequest".equals(xReq);
                        // 读取 Spring Security 在 session 中保存的原始请求 URL
                        HttpSessionRequestCache requestCache = new HttpSessionRequestCache();
                        SavedRequest savedRequest = requestCache.getRequest(request, response);
                        String savedUrl = savedRequest != null ? savedRequest.getRedirectUrl() : null;
                        if (isAjax) {
                            String urlParam = request.getParameter("url");
                            String redirectUrl = urlParam != null && !urlParam.isEmpty() ? urlParam
                                    : savedUrl != null ? savedUrl : "/";
                            writeJson(response, HttpServletResponse.SC_OK, R.ok(redirectUrl), objectMapper);
                        } else {
                            String urlParam = request.getParameter("url");
                            String redirectUrl = urlParam != null && !urlParam.isEmpty() ? urlParam
                                    : savedUrl != null ? savedUrl : "/";
                            response.sendRedirect(redirectUrl);
                        }
                    })
                    .failureHandler((request, response, exception) -> {
                        String accept = request.getHeader("Accept");
                        String xReq = request.getHeader("X-Requested-With");
                        boolean isAjax = (accept != null && accept.contains("application/json"))
                                || "XMLHttpRequest".equals(xReq);
                        if (isAjax) {
                            writeJson(response, HttpServletResponse.SC_OK,
                                    R.fail(6001, "账号或密码错误"), objectMapper);
                        } else {
                            response.sendRedirect("/login?error=1");
                        }
                    })
                    .usernameParameter("account")
                    .passwordParameter("password")
            )
            .logout(logout -> logout
                    .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                    .logoutSuccessUrl("/login")
                    .invalidateHttpSession(true)
                    .deleteCookies("JSESSIONID", "SESSION")
            )
            .sessionManagement(session -> session
                    .maximumSessions(5)
                    .expiredUrl("/login?expired=1")
            )
            .csrf(csrf -> csrf
                    .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                    .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
                    .ignoringRequestMatchers("/api/**", "/mcp/**")
            )
            .exceptionHandling(ex -> ex
                    .authenticationEntryPoint((request, response, authException) -> {
                        String accept = request.getHeader("Accept");
                        if (accept != null && accept.contains(MediaType.APPLICATION_JSON_VALUE)) {
                            writeJson(response, HttpServletResponse.SC_UNAUTHORIZED,
                                    R.unauthorized("未登录或登录已过期"), objectMapper);
                        } else {
                            response.sendRedirect("/login");
                        }
                    })
                    .accessDeniedHandler((request, response, accessDeniedException) -> {
                        String accept = request.getHeader("Accept");
                        // API 请求返回 JSON，页面请求重定向到 403 页面
                        if (accept != null && accept.contains(MediaType.APPLICATION_JSON_VALUE)) {
                            writeJson(response, HttpServletResponse.SC_FORBIDDEN,
                                    R.forbidden("无权限访问"), objectMapper);
                        } else {
                            response.sendRedirect("/error/403");
                        }
                    })
            );

        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    private void writeJson(HttpServletResponse response, int status,
                           R<?> body, ObjectMapper mapper) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(mapper.writeValueAsString(body));
    }
}

