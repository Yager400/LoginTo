/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.loginto.bukkit.events.premium;

import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.wrapper.login.server.WrapperLoginServerDisconnect;
import com.github.yager400.loginto.bukkit.LoginTo;
import com.github.yager400.loginto.bukkit.fileskeys.MessagesKeys;
import com.github.yager400.loginto.bukkit.playerutils.Messages;

public class AuthCommonUtils {

    public static void kickUser(User user, MessagesKeys messagesKeys) {
        user.sendPacket(new WrapperLoginServerDisconnect(Messages.toCompForm(LoginTo.getMessageReader().getString(messagesKeys), null, null)));
        user.closeConnection();
    }

}
