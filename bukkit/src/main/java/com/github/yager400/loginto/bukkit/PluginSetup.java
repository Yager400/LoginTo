/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.loginto.bukkit;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.EventManager;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.yager400.loginto.bukkit.commands.*;
import com.github.yager400.loginto.bukkit.events.*;
import com.github.yager400.loginto.bukkit.events.premium.LoginProtocolListener;
import com.github.yager400.loginto.bukkit.fileskeys.ConfigKeys;
import com.github.yager400.loginto.bukkit.fileskeys.MessagesKeys;
import com.github.yager400.loginto.bukkit.playerutils.DialogsHandler;
import com.github.yager400.loginto.common.data.database.Database;
import com.github.yager400.loginto.common.data.database.connectors.MySQLConnector;
import com.github.yager400.loginto.common.data.database.connectors.SQLiteConnector;
import com.github.yager400.loginto.common.data.dependencies.CommonLibraries;
import com.github.yager400.loginto.common.data.files.FilesManager;
import com.github.yager400.loginto.common.data.files.YamlReader;
import com.github.yager400.loginto.common.utils.Updates;
import com.github.yager400.loginto.common.utils.WebHooks;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.byteflux.libby.BukkitLibraryManager;
import net.byteflux.libby.Library;
import net.byteflux.libby.LibraryManager;
import org.bukkit.Bukkit;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.*;
import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.function.Supplier;

public class PluginSetup {

    private static class DatabaseInit {
        public static Database initMySQLDatabase(String host, int port, String username, String password, String database) {

            return new Database(
                    MySQLConnector.getConfig(host, port, username, password, database ),
                    null,
                    "mysql"
            );

        }
        public static Database initSQLiteDatabase() {

            return new Database(
                    SQLiteConnector.getConfig(LoginTo.getInstance().getDataFolder()),
                    Paths.get(LoginTo.getInstance().getDataFolder().getAbsolutePath()),
                    "sqlite"
            );

        }
    }

    public static Database initDatabase(YamlReader reader) {
        return (reader.getString(ConfigKeys.DATASTORE_DATABASETYPE).equalsIgnoreCase("sqlite"))
                ? PluginSetup.DatabaseInit.initSQLiteDatabase()
                : PluginSetup.DatabaseInit.initMySQLDatabase(
                reader.getString(ConfigKeys.DATASTORE_HOST),
                reader.getInt(ConfigKeys.DATASTORE_PORT),
                reader.getString(ConfigKeys.DATASTORE_USER),
                reader.getString(ConfigKeys.DATASTORE_PASSWORD),
                reader.getString(ConfigKeys.DATASTORE_DATABASE)
        );
    }

    public static void saveFiles() {

        Plugin plugin = LoginTo.getInstance();

        FilesManager.makePluginDataFolder(plugin.getDataFolder().toPath());
        FilesManager.downloadRockYou(plugin.getDataFolder().toPath());

        Map<String, Path> files = new HashMap<>();
        files.put("bukkit-config.yml", Paths.get(plugin.getDataFolder().getAbsolutePath(), "config.yml"));
        files.put("bukkit-messages.yml", Paths.get(plugin.getDataFolder().getAbsolutePath(), "messages.yml"));
        files.put("webhooks.yml", Paths.get(plugin.getDataFolder().getAbsolutePath(), "webhooks.yml"));

        FilesManager.saveFiles(files, false);
    }

    public static void downloadDependencies(boolean installPacketEvent) {

        Plugin plugin = LoginTo.getInstance();

        plugin.getLogger().warning("If you get any exception due to a missing, broken or wrong library, delete the folder /lib into the LoginTo folder.");

        LibraryManager manager = new BukkitLibraryManager(plugin);

        CommonLibraries.downloadLibraries(manager);

        if (installPacketEvent) {
            PluginSetup.downloadPELibs(manager);
        }

        manager.loadLibrary(Library.builder()
                .groupId("org{}bouncycastle")
                .artifactId("bcprov-jdk15to18")
                .version("1.87")
                .repository("https://repo1.maven.org/maven2/")
                .relocate("org{}bouncycastle", "com{}github{}yager400{}loginto{}libs{}bouncycastle")
                .build()
        );

    }

    private static void downloadPELibs(LibraryManager manager) {
        String version = ((Supplier<String>) () -> {
            // Fallback version used only if the fetch request fails.
             // Represents the latest version available at build time.
            String latestStaticVersion = "2.15.0";
            URI url = URI.create("https://api.github.com/repos/retrooper/packetevents/releases/latest");
            StringBuilder responseBody = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(url.toURL().openStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    responseBody.append(line);
                }
            } catch (Exception e) {
                LoginTo.getInstance().getLogger().severe("Error while fetching the latest PacketEvents version, using " + latestStaticVersion);
                return latestStaticVersion;
            }
            JsonObject json;
            try {
                json = JsonParser.parseString(responseBody.toString()).getAsJsonObject();
            } catch (NoSuchMethodError e) {
                // Use this for older gson versions
                json = new com.google.gson.JsonParser().parse(responseBody.toString()).getAsJsonObject();
            }
            return json.get("name").getAsString();
        }).get();

        LoginTo.getInstance().getLogger().info("Latest version of PacketEvents found: " + version);

        Library packeteventsAPI = Library.builder()
                .groupId("com.github.retrooper")
                .artifactId("packetevents-api")
                .version(version)
                .repository("https://repo.codemc.io/repository/maven-releases/")
                .relocate("net{}kyori", "com{}github{}yager400{}loginto{}libs{}kyori")
                .build();
        manager.loadLibrary(packeteventsAPI);

        Library packetEventsNettyCommon = Library.builder()
                .groupId("com.github.retrooper")
                .artifactId("packetevents-netty-common")
                .version(version)
                .repository("https://repo.codemc.io/repository/maven-releases/")
                .relocate("net{}kyori", "com{}github{}yager400{}loginto{}libs{}kyori")
                .build();
        manager.loadLibrary(packetEventsNettyCommon);

        Library packetevents = Library.builder()
                .groupId("com.github.retrooper")
                .artifactId("packetevents-spigot")
                .version(version)
                .repository("https://repo.codemc.io/repository/maven-releases/")
                .relocate("net{}kyori", "com{}github{}yager400{}loginto{}libs{}kyori")
                .build();
        manager.loadLibrary(packetevents);
    }

    public static class PluginEventAndCommand {
        public static void initializeCommands() {
            JavaPlugin plugin = LoginTo.getJavaPlugin();
            plugin.getCommand("register").setExecutor(new RegisterCommand());
            plugin.getCommand("register").setExecutor(new RegisterCommand());
            plugin.getCommand("login").setExecutor(new LoginCommand());
            plugin.getCommand("login").setExecutor(new LoginCommand());
            plugin.getCommand("unregister").setExecutor(new UnRegisterCommand());
            plugin.getCommand("unregister").setExecutor(new UnRegisterCommand());
            plugin.getCommand("changepassword").setExecutor(new ChangePasswordCommand());
            plugin.getCommand("changepassword").setExecutor(new ChangePasswordCommand());
            plugin.getCommand("premium").setExecutor(new PremiumCommand());
            plugin.getCommand("premium").setExecutor(new PremiumCommand());
            plugin.getCommand("cracked").setExecutor(new CrackedCommand());
            plugin.getCommand("cracked").setExecutor(new CrackedCommand());
            plugin.getCommand("loginto").setExecutor(new LoginToCommand());
            plugin.getCommand("loginto").setExecutor(new LoginToCommand());
            plugin.getCommand("otp").setExecutor(new OTPCommand());
            plugin.getCommand("otp").setExecutor(new OTPCommand());

            PluginManager manager = Bukkit.getPluginManager();

            if (!LoginTo.getConfigReader().getBoolean(ConfigKeys.SETTINGS_PREMIUM_ENABLED)) {
                Permission premiumMePerm =      manager.getPermission("loginto.premium.me");
                Permission premiumOtherPerm =   manager.getPermission("loginto.premium.other");
                Permission crackedMePerm =      manager.getPermission("loginto.cracked.me");
                Permission crackedOtherPerm =   manager.getPermission("loginto.cracked.other");
                if (premiumMePerm != null)      premiumMePerm.setDefault(PermissionDefault.FALSE);
                if (premiumOtherPerm != null)   premiumOtherPerm.setDefault(PermissionDefault.FALSE);
                if (crackedMePerm != null)      crackedMePerm.setDefault(PermissionDefault.FALSE);
                if (crackedOtherPerm != null)   crackedOtherPerm.setDefault(PermissionDefault.FALSE);
            }
            if (!LoginTo.getConfigReader().getBoolean(ConfigKeys.SETTINGS_OTP_ENABLED)) {
                Permission otpCodePerm =    manager.getPermission("loginto.otp");
                if (otpCodePerm != null)    otpCodePerm.setDefault(PermissionDefault.FALSE);
            }
        }

        public static void initializeListeners() {
            Plugin plugin = LoginTo.getInstance();
            PluginManager pluginManager = plugin.getServer().getPluginManager();
            pluginManager.registerEvents(new CancelledEvents(), plugin);
            pluginManager.registerEvents(new JoinEvent(), plugin);
            pluginManager.registerEvents(new LoggedFromAnotherLocationEvent(), plugin);
            pluginManager.registerEvents(new PreCommandProcessEvent(), plugin);
            pluginManager.registerEvents(new QuitEvent(), plugin);
        }

        public static void initializePacketEventListeners() {
            EventManager eventManager = PacketEvents.getAPI().getEventManager();
            eventManager.registerListener(new InventoryHiderPE(), PacketListenerPriority.LOWEST);
            if (LoginTo.getConfigReader().getBoolean(ConfigKeys.SETTINGS_PREMIUM_ENABLED) && !LoginTo.getConfigReader().getBoolean(ConfigKeys.SETTINGS_PROXY_BRIDGEBUKKITPROXY)) {
                eventManager.registerListener(new LoginProtocolListener(), PacketListenerPriority.LOWEST);
                if (Bukkit.getPluginManager().getPlugin("floodgate") == null) {
                    LoginTo.getInstance().getLogger().warning("No floodgate detected! If a bedrock player joins the server, they will be kicked.");
                }
            }
            eventManager.registerListener(new DialogsHandler());
        }
    }

    public static YamlReader getYamlRead(File file) {
        return new YamlReader(file);
    }

    public static void setWebhookUrl(String url) {
        WebHooks.setWebHookUrl(url);
    }

    public static class UpdateUtils {
        public static void startUpdateCheckerCycle() {
            if (LoginTo.getConfigReader().getBoolean(ConfigKeys.SETTINGS_CHECKFORUPDATES)) {
                Updates.checkForUpdates(LoginTo.getInstance().getDescription().getVersion(), updateData -> {
                    LoginTo.getInstance().getLogger().info("A new update for LoginTo is out! Check it on https://modrinth.com/plugin/login-to \n(This is a periodic message)");
                },
                () -> {
                    LoginTo.getInstance().getLogger().severe("Unable to check for updates");
                });
            }
        }

        public static void checkForFileUpdates() {
            try {
                FilesManager.updateYamlFile(
                        new File(LoginTo.getInstance().getDataFolder(), "config.yml"),
                        "bukkit-config.yml",
                        ConfigKeys.CONFIGVERSION
                );
                FilesManager.updateYamlFile(
                        new File(LoginTo.getInstance().getDataFolder(), "messages.yml"),
                        "bukkit-messages.yml",
                        MessagesKeys.MESSAGESVERSION
                );
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

}
