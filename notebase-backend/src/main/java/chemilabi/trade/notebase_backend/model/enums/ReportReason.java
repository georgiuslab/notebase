package chemilabi.trade.notebase_backend.model.enums;

import lombok.Getter;

@Getter
public enum ReportReason {
    COPYRIGHT("საავტორო უფლებების დარღვევა"),
    INAPPROPRIATE("შეუსაბამო შინაარსი"),
    SPAM_OR_AD("სპამი ან რეკლამა"),
    WRONG_SUBJECT("არასწორი საგანი"),
    BROKEN_FILE("ფაილი არ იხსნება ან დაზიანებულია"),
    OTHER("სხვა");

    private final String labelKa;
    ReportReason(String labelKa) {
        this.labelKa = labelKa;
    }
}
