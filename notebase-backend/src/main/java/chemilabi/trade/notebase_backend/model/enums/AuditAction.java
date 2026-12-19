package chemilabi.trade.notebase_backend.model.enums;

import lombok.Getter;

@Getter
public enum AuditAction {
    DISABLE_USER("დაბლოკვა"),
    ENABLE_USER("განბლოკვა"),
    UPLOAD_MATERIAL("ატვირთვა"),
    DELETE_MATERIAL("წაშლა"),
    REJECT_MATERIAL("უარყოფა"),
    APPROVE_MATERIAL("დადასტურება"),
    REPORT_MATERIAL("გასაჩივრება"),
    CHANGE_ROLE("როლის შეცვლა"),
    APPROVE_REPORT("საჩივრის დადასტურება"),
    REJECT_REPORT("საჩივრის უარყოფა");

    private final String labelKa;

    AuditAction(String labelKa) {
        this.labelKa = labelKa;
    }
}
