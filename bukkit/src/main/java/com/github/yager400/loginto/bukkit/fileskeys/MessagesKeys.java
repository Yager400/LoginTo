/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.loginto.bukkit.fileskeys;

import com.github.yager400.loginto.common.data.files.ValueKey;

public enum MessagesKeys implements ValueKey {

    MESSAGESVERSION                                         ("messages-version"),

    REGISTER_ALREADYREGISTERED                              ("register.already-registered"),
    REGISTER_NOREQUIREDCHARACTERERROR                       ("register.no-required-character-error"),
    REGISTER_PASSWORDLENGTHERROR                            ("register.password-length-error"),
    REGISTER_PASSWORDCONFIRMATIONMISMATCH                   ("register.password-confirmation-mismatch"),
    REGISTER_PASSWORDISTOOSIMPLE                            ("register.password-is-too-simple"),
    REGISTER_REGISTERPROMPT                                 ("register.register-prompt"),
    REGISTER_REGISTERPROMPTREQUIRECHARACTERS                ("register.register-prompt-require-characters"),
    REGISTER_REGISTRATIONSUCCESS                            ("register.registration-success"),

    LOGIN_NOTREGISTERED                                     ("login.not-registered"),
    LOGIN_ALREADYLOGGEDIN                                   ("login.already-logged-in"),
    LOGIN_WRONGPASSWORD                                     ("login.wrong-password"),
    LOGIN_LOGINPROMPT                                       ("login.login-prompt"),
    LOGIN_LOGINSUCCESS                                      ("login.login-success"),

    UNREGISTER_INVALIDPLAYER                                ("unregister.invalid-player"),
    UNREGISTER_CANNOTUNREGISTERYOURSELF                     ("unregister.cannot-unregister-yourself"),
    UNREGISTER_UNREGISTERSUCCESS                            ("unregister.unregister-success"),
    UNREGISTER_ADMINUNREGISTERSUCCESS                       ("unregister.admin-unregister-success"),

    CHANGEPASSWORD_WRONGOTPCODE                             ("changepassword.wrong-otp-code"),
    CHANGEPASSWORD_NOTREGISTERED                            ("changepassword.not-registered"),
    CHANGEPASSWORD_NOREQUIREDCHARACTERSERROR                ("changepassword.no-required-character-error"),
    CHANGEPASSWORD_PASSWORDLENGTHERROR                      ("changepassword.password-length-error"),
    CHANGEPASSWORD_PASSWORDISTOOSIMPLE                      ("changepassword.password-is-too-simple"),
    CHANGEPASSWORD_NOOTPCODEFOUND                           ("changepassword.no-otp-code-found"),
    CHANGEPASSWORD_LEGACY_WRONGOLDPASSWORD                  ("changepassword.legacy.wrong-old-password"),
    CHANGEPASSWORD_PASSWORDCHANGED                          ("changepassword.password-changed"),

    OTP_OTPALREADYCREATED                                   ("otp.otp-already-created"),
    OTP_MAP_OTPALERTMAP                                     ("otp.map.otp-alert-map"),
    OTP_URL_OTPALERTURL                                     ("otp.url.otp-alert-url"),
    OTP_URL_OTPSENDURL                                      ("otp.url.otp-send-url"),

    PREMIUM_CRACKED_ALREADYCRACKED                          ("premium.cracked.already-cracked"),
    PREMIUM_CRACKED_CRACKEDWARN                             ("premium.cracked.cracked-warn"),
    PREMIUM_CRACKED_CRACKEDSUCCESS                          ("premium.cracked.cracked-success"),
    PREMIUM_PREMIUM_ALREADYPREMIUM                          ("premium.premium.already-premium"),
    PREMIUM_PREMIUM_PREMIUMWARN                             ("premium.premium.premium-warn"),
    PREMIUM_PREMIUM_PREMIUMSUCCESS                          ("premium.premium.premium-success"),
    PREMIUM_REGISTRATION_AUTOREGISTERPREMIUM                ("premium.registration.auto-register-premium"),
    PREMIUM_REGISTRATION_AUTOREGISTERBEDROCK                ("premium.registration.auto-register-bedrock"),
    PREMIUM_LOGIN_AUTOLOGINPREMIUM                          ("premium.login.auto-login-premium"),
    PREMIUM_LOGIN_AUTOLOGINBEDROCK                          ("premium.login.auto-login-bedrock"),

    SESSIONS_LOGGEDINWITHSESSION                            ("sessions.logged-in-with-session"),

    DURINGLOGIN_EXECUTECOMMANDPRELOGIN                      ("during-login.execute-command-pre-login"),
    DURINGLOGIN_KICKEDFORLONGWAITING                        ("during-login.kicked-for-long-waiting"),
    DURINGLOGIN_KICKEDFORFAILINGTHELOGIN                    ("during-login.kicked-for-failing-the-login"),
    DURINGLOGIN_ANOTHERPLAYERWITHSAMENAME                   ("during-login.another-player-with-same-name"),
    DURINGLOGIN_CHATTINGBEFORELOGIN                         ("during-login.chatting-before-login"),
    DURINGLOGIN_PREMIUM_SKIPPEDAUTHENTICATION               ("during-login.premium.skipped-authentication"),
    DURINGLOGIN_PREMIUM_JAVAPLAYERMARKEDASBEDROCK           ("during-login.premium.java-player-marked-as-bedrock"),
    DURINGLOGIN_PREMIUM_LOGGEDINWITHDIFFERENTUUID           ("during-login.premium.logged-in-with-different-uuid"),
    DURINGLOGIN_PREMIUM_MOJANGLIMITINGYOURSERVER            ("during-login.premium.mojang-limiting-your-server"),
    DURINGLOGIN_PREMIUM_UNEXPECTEDSERVERENCRYPTIONERROR     ("during-login.premium.unexpected-server-encryption-error"),
    DURINGLOGIN_PREMIUM_DIFFERENTENCRYPTIONINFORMATION      ("during-login.premium.different-encryption-information"),
    DURINGLOGIN_PREMIUM_NOSESSIONDATAFROMMOJANG             ("during-login.premium.no-session-data-from-mojang"),
    DURINGLOGIN_PREMIUM_SESSIONVERIFICATIONERROR            ("during-login.premium.session-verification-error"),
    DURINGLOGIN_PREMIUM_ERRORWHILEVERIFYINGENCRYPTIONDATA   ("during-login.premium.error-while-verifying-encryption-data");

    private final String s;

    MessagesKeys(String s) {
        this.s = s;
    }

    @Override
    public String value() {
        return s;
    }
}
