package com.trustlens.marketplace;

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

            String encoded = Base64
                .getMimeEncoder(64, new byte[]{'\n'})
                .encodeToString(keyPair.getPublic().getEncoded());

            Path path = Files.createTempFile(
                "marketplace-test-public-", ".pem"
            );

            Files.writeString(
                path,
                "-----BEGIN PUBLIC KEY-----\n"
                    + encoded
                    + "\n-----END PUBLIC KEY-----\n"
            );

            path.toFile().deleteOnExit();

            return path;

        } catch (Exception exception) {
            throw new IllegalStateException(
                "Could not generate test RSA key",
                exception
            );
        }
    }
}
