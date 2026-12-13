/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.loginto.bukkit.events.premium.v2;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.util.crypto.SignatureData;
import com.github.retrooper.packetevents.wrapper.login.client.WrapperLoginClientEncryptionResponse;
import com.github.retrooper.packetevents.wrapper.login.client.WrapperLoginClientLoginStart;
import com.github.retrooper.packetevents.wrapper.login.server.WrapperLoginServerEncryptionRequest;
import com.github.yager400.loginto.bukkit.LoginTo;
import com.github.yager400.loginto.bukkit.events.premium.AuthCommonUtils;
import com.github.yager400.loginto.bukkit.fileskeys.ConfigKeys;
import com.github.yager400.loginto.bukkit.fileskeys.MessagesKeys;
import com.github.yager400.loginto.common.data.PremiumCache;
import com.github.yager400.loginto.common.players.AuthenticatedPlayer;
import com.github.yager400.loginto.common.players.PlayerProtocolUtils;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.security.*;
import java.util.*;

// Big thanks to this blog post: https://tis.codes/snapshots/26-4-snapshot-9
 // and to the Velocity team

public class AuthProtocol {

    private final Map<User, loginUser> onLoginUsers = new HashMap<>();

    private final Plugin plugin;
    private final PremiumCache cacheDB;
    private final SecureRandom random;

    public AuthProtocol() {
        Security.addProvider(new BouncyCastleProvider());
        this.plugin = LoginTo.getInstance();
        this.random = new SecureRandom();

        this.cacheDB = new PremiumCache(plugin.getDataFolder().toPath(), LoginTo.getConfigReader().getInt(ConfigKeys.SETTINGS_PREMIUM_CACHEDURATION));
    }

    public void handle(PacketReceiveEvent event) {

        PacketTypeCommon packetType = event.getPacketType();

        User user = event.getUser();

        if (packetType == PacketType.Login.Client.LOGIN_START) {
            WrapperLoginClientLoginStart packetLoginStart = new WrapperLoginClientLoginStart(event);

            if (Bukkit.getPluginManager().getPlugin("floodgate") != null) {

                boolean success = FloodgateUtils.bedrockHandler(event, plugin);

                if (success) {
                    return;
                }

            }

            // If this server is in online-mode, all players will 100% be premium
            if (Bukkit.getOnlineMode()) {
                UUID playerOnlineUUID = packetLoginStart.getPlayerUUID().orElse(new UUID(0L, 0L));
                PlayerProtocolUtils.addAuthenticatedPlayer(playerOnlineUUID, new AuthenticatedPlayer(
                        playerOnlineUUID,
                    true,
                    false
                ));
                return;
            }

            List<?> playerBypassList = LoginTo.getConfigReader().getList(ConfigKeys.SETTINGS_PREMIUM_PREMIUMBYPASSLIST);
            String pName = packetLoginStart.getUsername();
            UUID offlineUUID = PlayerProtocolUtils.generateUUIDFromUsername(pName);
            // If one day it will be possible to set the player's server uuid, use this method
            /*
            UUID offlineUUID = (LoginTo.getConfigReader().getBoolean(ConfigKeys.SETTINGS_PREMIUM_USEPREMIUMUUID))
                    ? PlayerProtocolUtils.getUUIDFromName(pName, playerBypassList, cacheDB) // Premium/Cracked uuid from cache
                    : PlayerProtocolUtils.generateUUIDFromUsername(pName); // Offline UUID
             */


            // Skip the player if their name is on the bypass check list
            for (Object bypassPlayerName : playerBypassList) {
                if (String.valueOf(bypassPlayerName).equals(pName)) {
                    // User can bypass the premium authentication even if the name is premium (still requires /login <password>)
                    PlayerProtocolUtils.addAuthenticatedPlayer(offlineUUID, new AuthenticatedPlayer(
                       offlineUUID,
                       false,
                       false
                    ));
                    return;
                }
            }

            event.setCancelled(true);
            LoginTo.getFoliaLib().getScheduler().runAsync(wrappedTask -> {
                //Execute an http request to mojang servers for knowing if the players if premium or not, returns the response code code
                int mojangNameApiResCode = PlayerProtocolUtils.getMojangAccountType(pName, cacheDB);

                //Check if mojang is rate limiting this ip
                if (mojangNameApiResCode == 429) {
                    AuthCommonUtils.kickUser(user, MessagesKeys.DURINGLOGIN_PREMIUM_MOJANGLIMITINGYOURSERVER);
                    plugin.getLogger().severe(String.format("IMPORTANT: Mojang is limiting your server's ip, the server won't know if the username is premium or not, the player %s disconnected", pName));
                    return;
                }

                boolean databaseContainsPlayer = LoginTo.getDatabase().databaseContainsPlayer(offlineUUID);
                // Treat player as cracked if not premium and either Mojang auth failed or player is already known as cracked in the database
                if (!LoginTo.getDatabase().isPremium(offlineUUID) && (mojangNameApiResCode != 200
                        || (LoginTo.getDatabase().isCracked(offlineUUID) && databaseContainsPlayer))) {
                    plugin.getLogger().info("Cracked");
                    //Run this in sync mode to avoid problems

                    LoginTo.getFoliaLib().getScheduler().runNextTick(wrappedTask1 -> {
                        PlayerProtocolUtils.addAuthenticatedPlayer(offlineUUID, new AuthenticatedPlayer(
                                offlineUUID,
                                false,
                                false
                        ));
                        ProtocolUtils.receiveFakeStartPacket(pName, null, event.getChannel(), offlineUUID, user);
                    });
                    return;
                }

                try {
                    KeyPair pair = EncryptionUtils.generateKeyPair();
                    long salt = -this.random.nextLong();
                    Optional<SignatureData> signDataOpt = packetLoginStart.getSignatureData();
                    SignatureData signData;
                    signData = signDataOpt.orElse(null);

                    onLoginUsers.put(user, new loginUser(
                            pName,
                            offlineUUID,
                            pair,
                            signData,
                            salt,
                            EncryptionUtils.generateNonce()
                    ));

                    WrapperLoginServerEncryptionRequest packetEncReq;
                    packetEncReq = new WrapperLoginServerEncryptionRequest(
                            salt,
                            "server",
                            pair.getPublic(),
                            true
                    );

                    PacketEvents.getAPI().getProtocolManager().sendPacket(event.getChannel(), packetEncReq);

                    // Map cleaning, this is used because, if the player is cracked, he will get disconnected at this point
                    LoginTo.getFoliaLib().getScheduler().runLater(() -> {
                        onLoginUsers.remove(user);
                    }, 200);

                } catch (Exception e) {
                    AuthCommonUtils.kickUser(user, MessagesKeys.DURINGLOGIN_PREMIUM_UNEXPECTEDSERVERENCRYPTIONERROR);
                    onLoginUsers.remove(user);
                    plugin.getLogger().severe("Error while authenticating the user!");
                    throw new RuntimeException(e);
                }
            });
        }

        if (packetType == PacketType.Login.Client.ENCRYPTION_RESPONSE) {
            // Return this method if the server is already in online mode, meaning that the enc req wal already sent by this server
            if (Bukkit.getOnlineMode()) return;

            event.setCancelled(true);
            try {
                WrapperLoginClientEncryptionResponse packetResponse = new WrapperLoginClientEncryptionResponse(event);
                loginUser userTarget = onLoginUsers.get(user);
                PublicKey clientPubK = EncryptionUtils.getClientPubKey(packetResponse.getClientKeyBytes());
                SecretKeysUtils secretKeysUtils = new SecretKeysUtils(
                        userTarget.pair.getPrivate(), userTarget.pair.getPublic(), clientPubK,
                        "server",
                        userTarget.name,
                        user.getPacketVersion().getProtocolVersion(),
                        userTarget.salt,
                        true
                );

                if (!MessageDigest.isEqual(secretKeysUtils.dI, packetResponse.getSignature())) {
                    AuthCommonUtils.kickUser(user, MessagesKeys.DURINGLOGIN_PREMIUM_DIFFERENTENCRYPTIONINFORMATION);
                    return;
                }

                LoginTo.getFoliaLib().getScheduler().runAsync(wrappedTask -> {
                    try {
                        String sessionURL = String.format(
                                "https://sessionserver.mojang.com/session/minecraft/hasJoined?username=%s&serverId=%s",
                                userTarget.name,
                                secretKeysUtils.serverId
                        );
                        URL url = URI.create(sessionURL).toURL();
                        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                        connection.setRequestMethod("GET");
                        connection.connect();
                        int status = connection.getResponseCode();
                        LoginTo.getFoliaLib().getScheduler().runNextTick(wrappedTask2 -> {
                            if (status != 200) {
                                //Instead of letting the player connect as cracked, they shouldn't be able to use this username,
                                 //so the connection is closed
                                plugin.getLogger().warning(String.format("The user %s tried to join the server with a premium username, but his instance is cracked", userTarget.name));
                                AuthCommonUtils.kickUser(user, MessagesKeys.DURINGLOGIN_PREMIUM_NOSESSIONDATAFROMMOJANG);
                                return;
                            } else {
                                plugin.getLogger().info("Premium");
                                PlayerProtocolUtils.addAuthenticatedPlayer(userTarget.uuid, new AuthenticatedPlayer(
                                        userTarget.uuid,
                                        true,
                                        false
                                ));

                                if (!LoginTo.getDatabase().playerHaveRecord(userTarget.uuid, "isPremium")) {
                                    LoginTo.getDatabase().updatePremium(userTarget.uuid, true);
                                }
                            }

                            ProtocolUtils.receiveFakeStartPacket(userTarget.name, userTarget.signData, event.getChannel(), userTarget.uuid, user);
                            onLoginUsers.remove(user);

                            //Clean up if the player disconnect after the server verified them
                            LoginTo.getFoliaLib().getScheduler().runLater(() -> {
                                PlayerProtocolUtils.getAuthenticatedPlayer(userTarget.uuid);
                            }, 200);
                        });
                    } catch (IOException e) {
                        AuthCommonUtils.kickUser(user, MessagesKeys.DURINGLOGIN_PREMIUM_SESSIONVERIFICATIONERROR);
                        onLoginUsers.remove(user);
                        plugin.getLogger().severe("Error while verifying the server hash with mojang");
                        throw new RuntimeException(e);
                    }
                });
            } catch (Exception e) {
                AuthCommonUtils.kickUser(user, MessagesKeys.DURINGLOGIN_PREMIUM_ERRORWHILEVERIFYINGENCRYPTIONDATA);
                onLoginUsers.remove(user);
                plugin.getLogger().severe("Error while verifying the encryption response");
                throw new RuntimeException(e);
            }
        }

    }


    /**
     * Class for storing temporary the user that is trying to authenticate<br>
     */
    private class loginUser {
        String name;
        UUID uuid;
        KeyPair pair;
        SignatureData signData;
        long salt;
        byte[] nonce;

        /**
         * Disclaimer: Do not initialize this class with the generic packet data, first wrap that packet using the Wrapper
         *
         * @param name        The player's username
         * @param uuid        The player's uuid
         * @param pair        The player's RSA key pair (used for sharing the secret)
         * @param verifyToken Unique 4 byte verification token that will be sent to the player for encryption
         */
        public loginUser(String name, UUID uuid, KeyPair pair, SignatureData signData, long salt, byte[] nonce) {
            this.name = name;
            this.uuid = uuid;
            this.pair = pair;
            this.signData = signData;
            this.salt = salt;
            this.nonce = nonce;
        }
    }


}