package com.trustlens.auth;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

@TestConfiguration(proxyBeanMethods = false)
public class TestJwtConfiguration {

    @Bean
    KeyPair testRsaKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator generator =
            KeyPairGenerator.getInstance("RSA");

        generator.initialize(2048);

        return generator.generateKeyPair();
    }

    @Bean
    @Primary
    RSAPrivateKey testRsaPrivateKey(KeyPair testRsaKeyPair) {
        return (RSAPrivateKey) testRsaKeyPair.getPrivate();
    }

    @Bean
    @Primary
    RSAPublicKey testRsaPublicKey(KeyPair testRsaKeyPair) {
        return (RSAPublicKey) testRsaKeyPair.getPublic();
    }
}
