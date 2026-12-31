package ph.com.tteh.service.util;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.Year;
import java.time.format.DateTimeFormatter;

@Component
public final class IdGeneratorUtils {

    private IdGeneratorUtils() {}

    private static final String COMPANY_PREFIX = "TTEH";
    private static final String JOB_ORDER_ID_PREFIX = "JO";
    private static final String SUPPLIER_ID_PREFIX = "SUP";

    /**
     * =========================================================
     * USER ID FORMAT
     * =========================================================
     * 3LC-0326-0001
     * 3LC-0326-0002
     * 3LC-0326-0003
     */
    public String generateEmployeeId(String dateHired, long runningCode) {

        return String.format(
                "%s-%s-%04d",
                COMPANY_PREFIX,
                dateHired,
                runningCode
        );
    }

    /**
     * =========================================================
     * JOB ORDER ID FORMAT
     * =========================================================
     * JO-2026-0001
     * JO-2026-0002
     * JO-2026-0003
     */
    public String generateJobOrderId(String dateOffered, long runningCode) {

        return String.format(
                "%s-%s-%04d",
                JOB_ORDER_ID_PREFIX,
                dateOffered,
                runningCode
        );
    }

    /**
     * =========================================================
     * SUPPLIER ID FORMAT
     * =========================================================
     * SUP-2026-000001
     * SUP-2026-000002
     * SUP-2026-000003
     */
    public String generateSupplierId(long runningCode) {

        int year = Year.now().getValue();

        return String.format(
                "%s-%d-%06d",
                SUPPLIER_ID_PREFIX,
                year,
                runningCode
        );
    }

    public String invoiceNumberId() {
        return "INV-" + System.currentTimeMillis();
    }

    public String generateOrderNumber(Long orderId) {
        return "ORD-" +
                LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd")) +
                String.format("%03d", orderId);
    }
}
