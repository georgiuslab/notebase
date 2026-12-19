package chemilabi.trade.notebase_backend.admin.enums;

import lombok.Getter;

import java.time.Duration;

@Getter
public enum BanDuration {
    ONE_DAY(Duration.ofDays(1), false, "1 დღე"),
    SEVEN_DAYS(Duration.ofDays(7), false, "7 დღე"),
    THIRTY_DAYS(Duration.ofDays(30), false, "30 დღე"),
    PERMANENT(null, true, "სამუდამოდ");

    private final Duration duration;
    private final boolean permanent;
    private final String labelKa;

    BanDuration(Duration duration, boolean permanent, String labelKa) {
        this.duration = duration;
        this.permanent = permanent;
        this.labelKa = labelKa;
    }
}