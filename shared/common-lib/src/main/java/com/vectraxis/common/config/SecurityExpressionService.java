package com.vectraxis.common.config;

import com.vectraxis.common.security.SecurityUtils;
import org.springframework.stereotype.Component;

@Component("securityUtils")
public class SecurityExpressionService {

    public boolean isMfaVerified() {
        try {
            return SecurityUtils.isMfaVerified();
        } catch (IllegalStateException e) {
            return false;
        }
    }
}
