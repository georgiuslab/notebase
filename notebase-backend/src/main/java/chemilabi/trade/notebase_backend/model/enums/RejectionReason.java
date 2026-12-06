package chemilabi.trade.notebase_backend.model.enums;

import lombok.Getter;

@Getter
public enum RejectionReason {
    WRONG_SUBJECT("არასწორი საგანი"),
    JUNK_SPAM("ნაგავი/სპამი"),
    DUPLICATE("მასალა უკვე არსებობს"),
    LOW_QUALITY("დაბალი ხარისხი"),
    OTHER("სხვა");

    private final String labelKa;
    RejectionReason(String labelKa) {
        this.labelKa = labelKa;
    }

}
