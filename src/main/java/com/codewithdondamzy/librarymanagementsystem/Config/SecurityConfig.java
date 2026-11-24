package com.codewithdondamzy.librarymanagementsystem.Config;

import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@AllArgsConstructor
public class SecurityConfig {

    private final UserDetailsService userDetailsService; //this loads user information
    private final JwtFilter jwtFilter; //this injects a custom filter that checks Jwt token in every request
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http // configure security behavior
                .cors(cors ->cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable) //disable csrf since this is an API not a form based login
                .authorizeHttpRequests(requests-> requests //defines which path anyone can access without logging in
                        .requestMatchers(
                                "/LibraryMgtSysTest/createUser",
                                "/LibraryMgtSysTest/loginUser",
                                "/LibraryMgtSysTest/dashboardStat",
                                "/LibraryMgtSysTest/createBook",
                                "/LibraryMgtSysTest/createFine",
                                "/LibraryMgtSysTest/createLibraryCategory",
                                "/LibraryMgtSysTest/createLibrary",
                                "/LibraryMgtSysTest/createLibrarian",
                                "/LibraryMgtSysTest/getAllLibraries")
                        //allow public endpoint to be accessed freely
                        .permitAll()
                        .anyRequest().authenticated()) // every other request must be authenticated
                .authenticationProvider(authenticationProvider()) //tell spring security which authentication provider to use
//                http.formLogin(Customizer.withDefaults())
                //allow basic auth or custom jwt based auth
//                .httpBasic(Customizer.withDefaults())
//                Make sessions stateless i.e.; every request must carry its own Jwt
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//                add my jwt filter before the username and password filter
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
//        build and return the security filter chain
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:5172","http://localhost:5173","http://localhost:5174","http://localhost:5175",
                "http://localhost:5176","http://localhost:5177","http://localhost:5178","http://localhost:5179","http://localhost:5181","http://localhost:5182","http://localhost:5183",
                "http://localhost:5184","http://localhost:5185","http://localhost:5186",
                "http://localhost:5187","http://localhost:5188","http://localhost:5189","http://localhost:5190"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
//  To use hand-coded details without a database, use this

//    @Bean
//    public UserDetailsService userDetailsService() {
//        return new InMemoryUserDetailsManager();
//    }

//    To connect with data from the database and authenticate the user, use this
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setPasswordEncoder(new BCryptPasswordEncoder());
        provider.setUserDetailsService(userDetailsService);
        return provider;
    }

//    create a bean of Authentication manager to manage the authentication provider

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
