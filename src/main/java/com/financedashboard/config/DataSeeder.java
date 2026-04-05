package com.financedashboard.config;

import com.financedashboard.domain.entity.FinancialRecord;
import com.financedashboard.domain.entity.User;
import com.financedashboard.domain.enums.RecordType;
import com.financedashboard.domain.enums.Role;
import com.financedashboard.repository.FinancialRecordRepository;
import com.financedashboard.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Populates the H2 database with sample users and financial records
 * on application startup so the system is immediately usable without
 * manual data entry.
 *
 * Seeded users:
 *   admin   / admin123    (ADMIN)
 *   analyst / analyst123  (ANALYST)
 *   viewer  / viewer123   (VIEWER)
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final FinancialRecordRepository recordRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      FinancialRecordRepository recordRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.recordRepository = recordRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return; // already seeded
        }

        // Initial users
        User admin = createUser("admin", "admin@financedashboard.com", "admin123", Role.ADMIN);
        User analyst = createUser("analyst", "analyst@financedashboard.com", "analyst123", Role.ANALYST);
        User viewer = createUser("viewer", "viewer@financedashboard.com", "viewer123", Role.VIEWER);

        // Sample financial records
        createRecord(new BigDecimal("5000.00"), RecordType.INCOME, "Salary",
                LocalDate.of(2025, 1, 5), "January salary", admin);
        createRecord(new BigDecimal("1200.00"), RecordType.EXPENSE, "Rent",
                LocalDate.of(2025, 1, 3), "Office rent for January", admin);
        createRecord(new BigDecimal("350.00"), RecordType.EXPENSE, "Utilities",
                LocalDate.of(2025, 1, 10), "Electricity and internet", admin);
        createRecord(new BigDecimal("750.00"), RecordType.INCOME, "Freelance",
                LocalDate.of(2025, 1, 15), "Web design project", analyst);
        createRecord(new BigDecimal("120.00"), RecordType.EXPENSE, "Subscriptions",
                LocalDate.of(2025, 1, 20), "Software subscriptions", analyst);

        createRecord(new BigDecimal("5200.00"), RecordType.INCOME, "Salary",
                LocalDate.of(2025, 2, 5), "February salary", admin);
        createRecord(new BigDecimal("1200.00"), RecordType.EXPENSE, "Rent",
                LocalDate.of(2025, 2, 3), "Office rent for February", admin);
        createRecord(new BigDecimal("400.00"), RecordType.EXPENSE, "Travel",
                LocalDate.of(2025, 2, 12), "Client meeting travel", analyst);
        createRecord(new BigDecimal("200.00"), RecordType.EXPENSE, "Food",
                LocalDate.of(2025, 2, 18), "Team lunch", admin);
        createRecord(new BigDecimal("1500.00"), RecordType.INCOME, "Consulting",
                LocalDate.of(2025, 2, 25), "Tax consulting engagement", analyst);

        createRecord(new BigDecimal("5000.00"), RecordType.INCOME, "Salary",
                LocalDate.of(2025, 3, 5), "March salary", admin);
        createRecord(new BigDecimal("1200.00"), RecordType.EXPENSE, "Rent",
                LocalDate.of(2025, 3, 3), "Office rent for March", admin);
        createRecord(new BigDecimal("85.00"), RecordType.EXPENSE, "Office Supplies",
                LocalDate.of(2025, 3, 8), "Printer cartridges and paper", analyst);
        createRecord(new BigDecimal("300.00"), RecordType.EXPENSE, "Marketing",
                LocalDate.of(2025, 3, 14), "Social media ads", admin);
        createRecord(new BigDecimal("2000.00"), RecordType.INCOME, "Freelance",
                LocalDate.of(2025, 3, 20), "Mobile app project payment", analyst);

        createRecord(new BigDecimal("5100.00"), RecordType.INCOME, "Salary",
                LocalDate.of(2025, 4, 5), "April salary", admin);
        createRecord(new BigDecimal("600.00"), RecordType.EXPENSE, "Insurance",
                LocalDate.of(2025, 4, 1), "Quarterly business insurance", admin);
        createRecord(new BigDecimal("150.00"), RecordType.EXPENSE, "Food",
                LocalDate.of(2025, 4, 10), "Client dinner", analyst);

        System.out.println("=== Database seeded with sample data ===");
        System.out.println("Users: admin/admin123, analyst/analyst123, viewer/viewer123");
    }

    private User createUser(String username, String email, String rawPassword, Role role) {
        User user = new User(username, email, passwordEncoder.encode(rawPassword), role);
        return userRepository.save(user);
    }

    private void createRecord(BigDecimal amount, RecordType type, String category,
                               LocalDate date, String description, User createdBy) {
        FinancialRecord record = new FinancialRecord(
                amount, type, category, date, description, createdBy);
        recordRepository.save(record);
    }
}
