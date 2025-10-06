package com.example.springbootauth0;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.client.*;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // ✅ Phân quyền: cho phép truy cập trang chủ và file tĩnh mà không cần đăng nhập
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/public/**", "/css/**", "/js/**").permitAll()
                        .anyRequest().authenticated()
                )
                // ✅ Đăng nhập bằng OIDC (Auth0)
                .oauth2Login(oauth2 -> oauth2
                        .loginPage("/") // Trang gốc là trang login
                        .defaultSuccessUrl("/profile", true) // Sau khi đăng nhập thành công → chuyển tới /profile
                )
                // ✅ Đăng xuất quay về trang chủ
                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                );

        return http.build();
    }

    // ✅ Bean quản lý Authorized Client (để truy cập token và refresh token)
    @Bean(name = "customAuthorizedClientManager")
    public OAuth2AuthorizedClientManager authorizedClientManager(
            ClientRegistrationRepository clients) {

        OAuth2AuthorizedClientProvider provider = OAuth2AuthorizedClientProviderBuilder.builder()
                .authorizationCode()
                .refreshToken()
                .build();

        var manager = new AuthorizedClientServiceOAuth2AuthorizedClientManager(
                clients, new InMemoryOAuth2AuthorizedClientService(clients));
        manager.setAuthorizedClientProvider(provider);
        return manager;
    }
}
