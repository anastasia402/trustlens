package com.trustlens.auth.application.port.in;

import com.trustlens.auth.application.dto.LoginCommand;
import com.trustlens.auth.application.dto.AuthenticationResult;

public interface AuthenticationUseCase {

    AuthenticationResult authenticate(LoginCommand command);
}
