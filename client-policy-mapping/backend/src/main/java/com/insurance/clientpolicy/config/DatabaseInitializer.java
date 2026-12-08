package com.insurance.clientpolicy.config;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Creates the three tables and loads fictional demo data the first time the app starts.
 * Nothing is overwritten on later runs, so saved mappings survive a restart.
 */
@Component
public class DatabaseInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseInitializer.class);

    private final JdbcTemplate jdbc;

    public DatabaseInitializer(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        createTables();
        seedClients();
        seedPolicyTypes();
        seedMappings();
    }

    private void createTables() {
        jdbc.execute("""
                CREATE TABLE IF NOT EXISTS clients (
                    client_id INTEGER PRIMARY KEY,
                    full_name TEXT NOT NULL,
                    email     TEXT NOT NULL
                )""");

        jdbc.execute("""
                CREATE TABLE IF NOT EXISTS policy_types (
                    policy_type_id INTEGER PRIMARY KEY,
                    name           TEXT NOT NULL,
                    category       TEXT NOT NULL
                )""");

        // AUTOINCREMENT so a deleted MappingID is never handed out again
        jdbc.execute("""
                CREATE TABLE IF NOT EXISTS client_policies (
                    mapping_id     INTEGER PRIMARY KEY AUTOINCREMENT,
                    client_id      INTEGER NOT NULL REFERENCES clients(client_id),
                    policy_type_id INTEGER NOT NULL REFERENCES policy_types(policy_type_id),
                    start_date     TEXT NOT NULL,
                    end_date       TEXT NOT NULL,
                    CHECK (end_date > start_date)
                )""");

        jdbc.execute("CREATE INDEX IF NOT EXISTS idx_client_policies_client ON client_policies(client_id)");
    }

    private void seedClients() {
        if (count("clients") > 0) {
            return;
        }
        List<Object[]> rows = List.of(
                new Object[] {1, "Aarav Mehta", "aarav.mehta@example.com"},
                new Object[] {2, "Diya Kulkarni", "diya.kulkarni@example.com"},
                new Object[] {3, "Rohan Iyer", "rohan.iyer@example.com"},
                new Object[] {4, "Meera Nair", "meera.nair@example.com"},
                new Object[] {5, "Kabir Singh", "kabir.singh@example.com"},
                new Object[] {6, "Ananya Rao", "ananya.rao@example.com"},
                new Object[] {7, "Vihaan Shah", "vihaan.shah@example.com"},
                new Object[] {8, "Ishita Bose", "ishita.bose@example.com"},
                new Object[] {9, "Arjun Verma", "arjun.verma@example.com"},
                new Object[] {10, "Saanvi Joshi", "saanvi.joshi@example.com"});
        jdbc.batchUpdate("INSERT INTO clients (client_id, full_name, email) VALUES (?, ?, ?)", rows);
        log.info("Seeded {} dummy clients", rows.size());
    }

    private void seedPolicyTypes() {
        if (count("policy_types") > 0) {
            return;
        }
        List<Object[]> rows = List.of(
                new Object[] {1, "Term Life", "Life"},
                new Object[] {2, "Whole Life", "Life"},
                new Object[] {3, "Individual Health", "Health"},
                new Object[] {4, "Family Floater", "Health"},
                new Object[] {5, "Motor Comprehensive", "Motor"},
                new Object[] {6, "Motor Third-Party", "Motor"},
                new Object[] {7, "Home Protection", "Property"},
                new Object[] {8, "Travel Single Trip", "Travel"},
                new Object[] {9, "Critical Illness", "Health"},
                new Object[] {10, "Personal Accident", "Accident"});
        jdbc.batchUpdate("INSERT INTO policy_types (policy_type_id, name, category) VALUES (?, ?, ?)", rows);
        log.info("Seeded {} dummy policy types", rows.size());
    }

    private void seedMappings() {
        if (count("client_policies") > 0) {
            return;
        }
        // client, policy type, start, end. A mix of expired, active and upcoming periods.
        List<Object[]> rows = List.of(
                new Object[] {1, 1, "2025-01-01", "2035-01-01"},
                new Object[] {1, 5, "2026-03-15", "2027-03-14"},
                new Object[] {2, 3, "2026-01-01", "2026-12-31"},
                new Object[] {3, 4, "2025-04-01", "2026-03-31"},
                new Object[] {3, 4, "2026-04-01", "2027-03-31"},
                new Object[] {3, 8, "2026-12-10", "2026-12-24"},
                new Object[] {4, 7, "2026-06-01", "2027-05-31"},
                new Object[] {5, 9, "2026-02-01", "2036-01-31"},
                new Object[] {6, 10, "2027-01-01", "2027-12-31"},
                new Object[] {7, 2, "2024-07-01", "2044-06-30"});
        jdbc.batchUpdate(
                "INSERT INTO client_policies (client_id, policy_type_id, start_date, end_date) VALUES (?, ?, ?, ?)",
                rows);
        log.info("Seeded {} dummy client-policy mappings", rows.size());
    }

    private int count(String table) {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
        return total == null ? 0 : total;
    }
}
