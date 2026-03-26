package com.BlogPostApplication.BlogApplication.Config;


import com.BlogPostApplication.BlogApplication.SecurityJwt.Jwtauthfilter;
import com.BlogPostApplication.BlogApplication.Service.MyUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class webSecurityConfig {

    @Autowired
    private MyUserDetailsService myUserDetailsService;

    @Autowired
    private Jwtauthfilter jwtAuthFilter;

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurity(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/api/**")

                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))


                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/posts", "/api/posts/**", "/api/comments/**").permitAll()
                        .requestMatchers("/api/posts/**", "/api/comments/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/posts/**").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/posts/**").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/posts/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/comments").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/comments/**").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/comments/**").authenticated()
                        .anyRequest().authenticated()
                )

//                .userDetailsService(myUserDetailsService)

                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        httpSecurity
//                csrf(csrf -> csrf.disable())
//
//                .sessionManagement(session ->
//                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

//                .exceptionHandling(ex -> ex
//                        .authenticationEntryPoint((request,
//                                                   response,
//                                                   authException) -> {
//                            if (request.getRequestURI().startsWith("/api/")) {
//                                response.setContentType("application/json");
//                                response.setStatus(401);
//                                response.getWriter().write("{\"error\": \"Unauthorized\"}");
//                            } else {
//                                response.sendRedirect("/login");
//                            }
//                        })
//                )
                .authorizeHttpRequests(authorize -> authorize

//                        .requestMatchers("/api/auth/**").permitAll()
//                        .requestMatchers("/api/posts/**", "/api/comments/**").authenticated()


                        .requestMatchers("/", "/post/**", "/login", "/register", "/js/**", "/css/**")
                        .permitAll()

                        .requestMatchers("/create", "/save", "/edit/**", "/update/**", "/delete/**")
                        .hasAnyAuthority("ROLE_AUTHOR", "ROLE_ADMIN")

                        .requestMatchers("/addComment").permitAll()
                        .requestMatchers("/updateComment", "/deleteComment").authenticated()

                        .requestMatchers("/admin/**").hasAuthority("ROLE_ADMIN")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )
//                .userDetailsService(myUserDetailsService)

//                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);


                .logout(logout -> logout
                        .logoutSuccessUrl("/login")
                        .permitAll()
                );



        return httpSecurity.build();
    }
}
