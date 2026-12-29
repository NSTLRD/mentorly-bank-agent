package com.mentorly.bankagent.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.security.core.annotation.AuthenticationPrincipal;

/** The customer id that Keycloak signed inside the token. The browser cannot change it. */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@AuthenticationPrincipal(expression = "claims['" + CurrentCustomer.CLAIM + "']")
public @interface CurrentCustomer {

    String CLAIM = "customer_id";
}
