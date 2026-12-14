package org.yaroslaavl.userservice.util;

import lombok.experimental.UtilityClass;
import org.yaroslaavl.eventcontract.avro.Notification;
import org.yaroslaavl.userservice.database.entity.User;

import java.util.Map;

@UtilityClass
public class NotificationStore {

    public static Notification userBlockNotification(User user, String blockTime) {
        return Notification.newBuilder()
                .setTargetUserId(user.getKeycloakId())
                .setEntityType("SYSTEM")
                .setNotificationType("EMAIL")
                .setContent("user_temporary_block")
                .setContentVariables(Map.of(
                        "email", user.getEmail(),
                        "unblock_date", blockTime
                ))
                .build();
    }

    public static Notification recruiterRegistrationApprove(User user) {
        return Notification.newBuilder()
                .setTargetUserId(user.getKeycloakId())
                .setEntityType("SYSTEM")
                .setNotificationType("EMAIL")
                .setContent("recruiter_registration_approve")
                .setContentVariables(Map.of(
                        "email", user.getEmail()
                ))
                .build();
    }

    public static Notification userRegistered(User user) {
        return Notification.newBuilder()
                .setTargetUserId(user.getKeycloakId())
                .setEntityType("SYSTEM_USER_REGISTRATION")
                .setNotificationType("DASHBOARD_APP")
                .setContentVariables(Map.of(
                        "firstName", user.getFirstName()
                ))
                .build();
    }
}
