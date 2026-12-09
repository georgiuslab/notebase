package chemilabi.trade.notebase_backend.admin.enums;

import lombok.Getter;

import java.time.Duration;

@Getter
public enum BanDuration {
    ONE_DAY(Duration.ofDays(1), false),
    SEVEN_DAYS(Duration.ofDays(7), false),
    THIRTY_DAYS(Duration.ofDays(30), false),
    PERMANENT(null, true);

    private final Duration duration;
    private final boolean permanent;

    BanDuration(Duration duration, boolean permanent) {
        this.duration = duration;
        this.permanent = permanent;
    }
}