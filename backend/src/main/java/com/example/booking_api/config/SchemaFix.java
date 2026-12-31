package com.example.booking_api.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Databases created before the slot index stopped being unique still have the old unique index,
 * and ddl-auto=update never drops it. Without this, cancelling a slot a second time fails and the
 * payment-timeout scheduler rolls back every run.
 */
// ponytail: one-off fix; delete once every database (local, teammates, deployed) has started once.
@Component
@RequiredArgsConstructor
public class SchemaFix {

    private final JdbcTemplate jdbc;

    @EventListener(ApplicationReadyEvent.class)
    public void dropOldUniqueSlotIndex() {
        jdbc.queryForList("""
                SELECT DISTINCT index_name FROM information_schema.statistics
                WHERE table_schema = DATABASE() AND table_name = 'bookings'
                  AND non_unique = 0 AND column_name = 'status'
                """, String.class)
            .forEach(name -> jdbc.execute("ALTER TABLE `bookings` DROP INDEX `" + name + "`"));
    }
}
