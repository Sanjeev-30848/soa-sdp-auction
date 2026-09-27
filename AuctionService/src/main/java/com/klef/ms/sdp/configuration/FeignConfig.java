package com.klef.ms.sdp.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import feign.RequestInterceptor;
import jakarta.servlet.http.HttpServletRequest;
@Configuration
public class FeignConfig {

    @Bean
    public RequestInterceptor jwtInterceptor() {

        return requestTemplate -> {

            System.out.println();
            System.out.println("========== FEIGN INTERCEPTOR ==========");

            ServletRequestAttributes attributes =
                    (ServletRequestAttributes)
                    RequestContextHolder.getRequestAttributes();

            if (attributes == null) {

                System.out.println(
                    "No current HTTP request found."
                );

                return;
            }

            System.out.println(
                "Current HTTP request found."
            );

            HttpServletRequest request =
                    attributes.getRequest();

            String authorization =
                    request.getHeader("Authorization");

            if (authorization == null) {

                System.out.println(
                    "No Authorization header found."
                );

                return;
            }

            System.out.println(
                "Authorization header found."
            );

            if (authorization.startsWith("Bearer ")) {

                System.out.println(
                    "Bearer token detected."
                );

                requestTemplate.header(
                        "Authorization",
                        authorization
                );

                System.out.println(
                    "JWT forwarded to downstream service."
                );

            } else {

                System.out.println(
                    "Authorization header is not Bearer."
                );
            }

            System.out.println(
                "======================================"
            );
        };
    }

}