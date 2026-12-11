package com.trustlens.auth.application.port.out;

import com.trustlens.auth.domain.model.User;

public interface TokenProvider {

    String generateToken(User user);

    long getExpirationSeconds();
}
