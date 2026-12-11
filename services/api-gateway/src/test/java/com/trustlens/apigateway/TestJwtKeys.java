package com.trustlens.apigateway;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPairGenerator;
import java.util.Base64;

final class TestJwtKeys {

    static final Path PUBLIC_KEY_PATH = generatePublicKey();

    private TestJwtKeys() {
    }

    private static Path generatePublicKey() {
        try {
            var generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);

            var keyPair = generator.generateKeyPair();

            String encoded = Base64.getMimeEncoder(
                64, new byte[]{'\n'}
            ).encodeToString(keyPair.getPublic().getEncoded());

            String pem = """
                    -----BEGIN PUBLIC KEY-----
                    %s
                    -----END PUBLIC KEY-----
                    """.formatted(encoded);

            Path path = Files.createTempFile(
                "trustlens-test-public-", ".pem"
            );

            path.toFile().deleteOnExit();
            Files.writeString(path, pem);

            return path;

        } catch (Exception exception) {
            throw new IllegalStateException(
                "Could not generate test RSA key",
                exception
            );
        }
    }
}
