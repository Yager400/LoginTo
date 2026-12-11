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
import org.bouncycastle.util.Arrays;

import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Random;

public class SecretKeysUtils {
    public final SecretKey kSC, kCS;
    public final byte[] ivSC = new byte[16], ivCS = new byte[16];
    public final byte[] dI;
    public final String serverId;

    public SecretKeysUtils(PrivateKey serverPriK, PublicKey serverPubK, PublicKey clientPubK,
                           String requestServerId, String username, int protocol,
                           long salt, boolean authenticate) throws Exception {
        byte[] secret = EncryptionUtils.computeSecret(serverPriK, clientPubK);
        byte[] hkdfSalt = ByteBuffer.allocate(32)
                .putLong(salt)
                .putLong(3195254534265565831L)
                .putLong(8302438179253405948L)
                .putLong(6794457759077931664L)
                .array();

        String auth = "a=" + requestServerId + ";b=" + username;
        String conn = auth + ";protocol=" + protocol;

        kSC = new SecretKeySpec(hkdf(secret, hkdfSalt, "a_to_b;" + conn, 16), "AES");
        kCS = new SecretKeySpec(hkdf(secret, hkdfSalt, "b_to_a;" + conn, 16), "AES");
        byte[] kA = hkdf(secret, hkdfSalt, "authenticate;" + auth, 32);
        byte[] kI = hkdf(secret, hkdfSalt, "verify;" + auth, 32);

        byte[] plus = {'+'};
        byte[] server = serverPubK.getEncoded();
        byte[] client = clientPubK.getEncoded();

        dI = hmac(kI,
                ByteBuffer.allocate(4).putInt(protocol).array(), plus,
                ByteBuffer.allocate(8).putLong(salt).array(), plus,
                new byte[] {(byte) (authenticate ? 1 : 2)}, plus,
                requestServerId.getBytes(StandardCharsets.UTF_8), plus, server, plus,
                username.getBytes(StandardCharsets.UTF_8), plus, client);

        byte[] dA = hmac(kA, server, plus, client);
        serverId = com.google.common.io.BaseEncoding.base32Hex().encode(dA, 0, 25);

        Random random = new Random(Arrays.hashCode(dI));
        random.nextBytes(ivSC);
        random.nextBytes(ivCS);
    }

    private static byte[] hkdf(byte[] ikm, byte[] salt, String info, int length) {
        HKDFBytesGenerator generator = new HKDFBytesGenerator(new SHA256Digest());
        generator.init(new HKDFParameters(ikm, salt, info.getBytes(StandardCharsets.UTF_8)));
        byte[] out = new byte[length];
        generator.generateBytes(out, 0, length);
        return out;
    }

    private static byte[] hmac(byte[] key, byte[]... parts) throws GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        for (byte[] part : parts) mac.update(part);
        return mac.doFinal();
    }
}
