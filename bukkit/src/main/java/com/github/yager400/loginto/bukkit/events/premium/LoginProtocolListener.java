/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.loginto.bukkit.events.premium;

import com.github.retrooper.packetevents.event.PacketHandler;
import com.github.retrooper.packetevents.event.PacketListener;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.player.ClientVersion;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.yager400.loginto.bukkit.events.premium.v1.LegacyAuthProtocol;
import com.github.yager400.loginto.bukkit.events.premium.v2.AuthProtocol;

public class LoginProtocolListener implements PacketListener {

    private final LegacyAuthProtocol legacyAuthProtocol = new LegacyAuthProtocol();
    private final AuthProtocol authProtocol = new AuthProtocol();

    @PacketHandler
    public void onPacketReceive(PacketReceiveEvent event) {
        User user = event.getUser();
        if (user.getClientVersion().isOlderThanOrEquals(ClientVersion.V_26_3)) {
            this.legacyAuthProtocol.handle(event);
        } else {
            this.authProtocol.handle(event);
        }
    }
}
