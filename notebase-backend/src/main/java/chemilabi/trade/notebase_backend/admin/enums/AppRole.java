package chemilabi.trade.notebase_backend.admin.enums;

import lombok.Getter;

@Getter
public enum AppRole {
    USER("სტუდენტი"),
    MODERATOR("მოდერატორი"),
    ADMIN("ადმინისტრატორი");

    private final String labelKa;

    AppRole(String labelKa) {
        this.labelKa = labelKa;
    }
}
