package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import java.util.Date;

public class DateConversions_toLocalDate_12_SBTest {

    @Test
    public void testToLocalDate() {
        // ---- Test conversion from a LocalDateTime ----
        LocalDateTime ldt = LocalDateTime.of(2022, Month.DECEMBER, 31, 23, 59, 30);
        // The method should convert the LocalDateTime to a ZonedDateTime using the system default zone,
        // then extract the LocalDate part.
        LocalDate expectedFromLdt = ldt.toLocalDate();
        LocalDate actualFromLdt = DateConversions.toLocalDate(ldt, null);
        assertEquals("LocalDate derived from LocalDateTime is incorrect", expectedFromLdt, actualFromLdt);

        // ---- Test conversion from a java.util.Date ----
        // Create a java.util.Date representing the same instant as the above LocalDateTime in the system default zone.
        ZonedDateTime zdt = ldt.atZone(ZoneId.systemDefault());
        Date utilDate = Date.from(zdt.toInstant());

        // Expected LocalDate is the date part of the ZonedDateTime derived from the util.Date.
        LocalDate expectedFromDate = zdt.toLocalDate();
        LocalDate actualFromDate = DateConversions.toLocalDate(utilDate, null);
        assertEquals("LocalDate derived from java.util.Date is incorrect", expectedFromDate, actualFromDate);
    }
}
