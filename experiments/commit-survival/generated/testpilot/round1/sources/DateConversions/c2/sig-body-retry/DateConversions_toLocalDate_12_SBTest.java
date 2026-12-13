package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.*;
import java.util.Date;

public class DateConversions_toLocalDate_12_SBTest {

    @Test
    public void testToLocalDate() {
        // ---- Test conversion from a LocalDateTime (via java.util.Date) ----
        LocalDateTime ldt = LocalDateTime.of(2022, Month.DECEMBER, 31, 23, 59, 30);
        // Convert the LocalDateTime to a java.util.Date using the system default zone.
        ZonedDateTime zdtFromLdt = ldt.atZone(ZoneId.systemDefault());
        Date dateFromLdt = Date.from(zdtFromLdt.toInstant());

        // Expected LocalDate is simply the date part of the original LocalDateTime.
        LocalDate expectedFromLdt = ldt.toLocalDate();
        LocalDate actualFromLdt = DateConversions.toLocalDate(dateFromLdt, null);
        assertEquals("LocalDate derived from LocalDateTime (via Date) is incorrect",
                     expectedFromLdt, actualFromLdt);

        // ---- Test conversion from a java.util.Date directly ----
        // Create a java.util.Date representing the same instant as the above LocalDateTime.
        Date utilDate = dateFromLdt; // reuse the same Date instance

        // Expected LocalDate is the date part of the ZonedDateTime derived from the util.Date.
        LocalDate expectedFromDate = zdtFromLdt.toLocalDate();
        LocalDate actualFromDate = DateConversions.toLocalDate(utilDate, null);
        assertEquals("LocalDate derived from java.util.Date is incorrect",
                     expectedFromDate, actualFromDate);
    }
}
