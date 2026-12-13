/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.loginto.common.utils;

import java.util.logging.Logger;

public class LoggingUtils {

    private static Logger LOGGER;

    public static void init(Logger logger) {
        if (LOGGER == null) {
            LOGGER = logger;
        }
    }

    public static void info(String message, Object... replacements) {
        LOGGER.info(String.format(message, replacements));
    }

    public static void warn(String message, Object... replacements) {
        LOGGER.warning(String.format(message, replacements));
    }

    public static void err(String message, Object... replacements) {
        LOGGER.severe(String.format(message, replacements));
    }

    public static void throwable(String errorMessage, Throwable throwable) {
        LOGGER.severe(errorMessage);
        LOGGER.severe("More information about this error:");
        LOGGER.severe("Message: " + throwable.getMessage());
        LOGGER.severe("Message (localized): " + throwable.getLocalizedMessage());
        LOGGER.severe("Cause: " + throwable.getCause());
    }

}
