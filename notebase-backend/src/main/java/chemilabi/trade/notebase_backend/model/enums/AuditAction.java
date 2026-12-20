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
    REJECT_REPORT("საჩივრის უარყოფა"),
    DELETE_USER("იუზერის წაშლა"),
    CREATE_FACULTY("ფაკულტეტის დამატება"),
    UPDATE_FACULTY("ფაკულტეტის რედაქტირება"),
    DELETE_FACULTY("ფაკულტეტის წაშლა"),
    CREATE_SUBJECT("საგნის დამატება"),
    UPDATE_SUBJECT("საგნის რედაქტირება"),
    DELETE_SUBJECT("საგნის წაშლა"),
    CREATE_TAG("თეგის დამატება"),
    UPDATE_TAG("თეგის რედაქტირება"),
    DELETE_TAG("თეგის წაშლა");

    private final String labelKa;

    AuditAction(String labelKa) {
        this.labelKa = labelKa;
    }
}
