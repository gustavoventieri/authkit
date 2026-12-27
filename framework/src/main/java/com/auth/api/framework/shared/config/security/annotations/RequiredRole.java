package com.auth.api.framework.shared.config.security.annotations;


import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RequiredRole {

    /** Nomes das roles aceitas, ex.: {@code @RequiredRole(RoleDomain.ADMIN)}. */
    String[] value();
}