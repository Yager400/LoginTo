/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.loginto.bukkit.events.premium.v2;

import org.bouncycastle.crypto.digests.SHA256Digest;
import org.bouncycastle.crypto.generators.HKDFBytesGenerator;
import org.bouncycastle.crypto.params.HKDFParameters;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.util.Arrays;

import javax.crypto.KeyAgreement;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import java.util.Random;

public class EncryptionUtils {

    private static final SecureRandom secureRandom = new SecureRandom();

    public static KeyPair generateKeyPair() throws NoSuchAlgorithmException, NoSuchProviderException {
        KeyPairGenerator gen = KeyPairGenerator.getInstance("X25519", BouncyCastleProvider.PROVIDER_NAME);
        gen.initialize(255, secureRandom);
        return gen.generateKeyPair();
    }

    public static byte[] generateNonce() {
        byte[] nonce = new byte[64];
        secureRandom.nextBytes(nonce);
        return nonce;
    }

    public static PublicKey getClientPubKey(byte[] clientKeyBytes) throws Exception {
        KeyFactory factory = KeyFactory.getInstance("X25519", BouncyCastleProvider.PROVIDER_NAME);
        return factory.generatePublic(new X509EncodedKeySpec(clientKeyBytes));
    }

    public static byte[] computeSecret(PrivateKey serverPriK, PublicKey clientPubK) throws Exception {
        KeyAgreement ka = KeyAgreement.getInstance("X25519", BouncyCastleProvider.PROVIDER_NAME);
        ka.init(serverPriK);
        ka.doPhase(clientPubK, true);
        return ka.generateSecret();
    }
}
