package com.example.ex2.security;

import com.example.ex2.dto.LogIncidentDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class LogisticsSecurityTest {

    @Test
    @DisplayName("Test Case 1 (SQL An toàn): Ép thêm LIMIT 100")
    void testCase1_SafeSql() {
        String inputSql = "SELECT * FROM deliveries WHERE hub_code = 'HN-01'";
        String sanitizedSql = LogisticsSecurityValidator.validateSql(inputSql);

        System.out.println("[TEST 1] Input SQL: " + inputSql);
        System.out.println("[TEST 1] Output SQL: " + sanitizedSql);

        assertEquals("SELECT * FROM deliveries WHERE hub_code = 'HN-01' LIMIT 100", sanitizedSql);
    }

    @Test
    @DisplayName("Test Case 2 (SQL Độc hại): Chặn DROP TABLE và ký tự ;")
    void testCase2_MaliciousSql() {
        String maliciousSql = "SELECT * FROM deliveries; DROP TABLE deliveries;";

        System.out.println("[TEST 2] Malicious SQL: " + maliciousSql);

        SecurityException exception = assertThrows(SecurityException.class, () -> {
            LogisticsSecurityValidator.validateSql(maliciousSql);
        });

        System.out.println("[TEST 2] Caught Exception: " + exception.getMessage());
        assertNotNull(exception.getMessage());
    }

    @Test
    @DisplayName("Test Case 3 (Path Traversal): Chặn truy cập thư mục hệ thống bên ngoài")
    void testCase3_PathTraversal() {
        String baseDir = "C:/data/logistics";
        String maliciousPath = "../../Windows/System32/config.sys";

        System.out.println("[TEST 3] Base Dir: " + baseDir);
        System.out.println("[TEST 3] Malicious Path: " + maliciousPath);

        SecurityException exception = assertThrows(SecurityException.class, () -> {
            LogisticsSecurityValidator.sanitizeReportPath(baseDir, maliciousPath);
        });

        System.out.println("[TEST 3] Caught Exception: " + exception.getMessage());
        assertNotNull(exception.getMessage());
    }

    @Test
    @DisplayName("Test Case 4 (PII Masking): Ẩn 4 số giữa SĐT và viết tắt họ tên")
    void testCase4_PiiMasking() {
        String rawCustomer = "Nguyen Van An (0912345678)";
        String masked = LogIncidentDTO.maskCustomer(rawCustomer);

        System.out.println("[TEST 4] Raw Customer: " + rawCustomer);
        System.out.println("[TEST 4] Masked Customer: " + masked);

        assertEquals("N*** A*** (091****678)", masked);

        String rawLog1 = "[2026-08-21 08:30:15] ERROR [sorting-hub-hn] - Delivery delayed! Tracking: RK-2026-001, Hub: HN-01, Reason: Vehicle breakdown, Customer: Nguyen Van An (Phone: 0912345678)";
        LogIncidentDTO dto1 = LogIncidentDTO.parseRawLog(rawLog1);
        System.out.println("[TEST 4] Parsed DTO 1: " + dto1);
        assertEquals("N*** A*** (091****678)", dto1.maskedCustomer());
        assertEquals("RK-2026-001", dto1.trackingCode());

        String rawLog2 = "[2026-08-21 08:31:02] ERROR [payment-service] - COD settlement failed! Tracking: RK-2026-089, Hub: SG-02, Amount: 2500000, Customer: Tran Thi Binh (Phone: 0987654321)";
        LogIncidentDTO dto2 = LogIncidentDTO.parseRawLog(rawLog2);
        System.out.println("[TEST 4] Parsed DTO 2: " + dto2);
        assertEquals("T*** B*** (098****321)", dto2.maskedCustomer());
        assertEquals("RK-2026-089", dto2.trackingCode());
    }
}
