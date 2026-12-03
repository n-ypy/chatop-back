package com.openclassrooms.chatop.support;

import com.openclassrooms.chatop.config.JwtConfig;
import com.openclassrooms.chatop.config.SecurityConfig;
import com.openclassrooms.chatop.exception.GlobalExceptionHandler;
import com.openclassrooms.chatop.service.JwtService;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

/**
 * À ajouter à un test {@code @WebMvcTest} pour y charger la sécurité JWT et la gestion des erreurs réelles.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Import({SecurityConfig.class, JwtConfig.class, JwtService.class, GlobalExceptionHandler.class})
@TestPropertySource(properties = {
        "app.jwt.secret=0123456789abcdef0123456789abcdef",
        "app.jwt.expiration=PT1H"})
public @interface ImportApiSecurity {
}
