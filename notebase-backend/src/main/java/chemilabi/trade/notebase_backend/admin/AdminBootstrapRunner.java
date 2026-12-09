package chemilabi.trade.notebase_backend.admin;

import chemilabi.trade.notebase_backend.admin.service.UserRoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class AdminBootstrapRunner implements ApplicationRunner {

    private final UserRoleService userRoleService;

    @Value("${app.security.bootstrap-admin-email}")
    private String bootstrapAdminEmail;

    @Override
    public void run(ApplicationArguments args) {
        if (bootstrapAdminEmail == null || bootstrapAdminEmail.isBlank()) {
            return;
        }
        try {
            userRoleService.assignInitialAdminIfNoneExists(bootstrapAdminEmail.trim());
            log.info("Admin bootstrap check OK: {}", bootstrapAdminEmail);
        } catch (Exception e) {
            log.warn("Admin bootstrap failed: {}", e.getMessage());
        }
    }
}
