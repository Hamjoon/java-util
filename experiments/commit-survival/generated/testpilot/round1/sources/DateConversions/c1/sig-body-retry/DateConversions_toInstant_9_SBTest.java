package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Date;          // java.util.Date
// java.sql.Date is referenced with its fully‑qualified name to avoid a name clash

public class DateConversions_toInstant_9_SBTest {

    @Test
    public void testToInstant() {
        // Arrange – a mock Converter (the method does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣ java.util.Date case
        Date utilDate = new Date(1_600_000_000_000L); // an arbitrary epoch‑millis value
        Instant instantFromUtil = DateConversions.toInstant(utilDate, mockConverter);
        assertEquals("Instant from java.util.Date should match Date.toInstant()",
                     utilDate.toInstant(), instantFromUtil);

        // 2️⃣ java.sql.Date case
        java.sql.Date sqlDate = new java.sql.Date(1_600_000_000_000L);
        Instant instantFromSql = DateConversions.toInstant(sqlDate, mockConverter);
        // The implementation creates a new java.util.Date(sqlDate.getTime())
        Instant expectedSqlInstant = new Date(sqlDate.getTime()).toInstant();
        assertEquals("Instant from java.sql.Date should be based on its epoch millis",
                     expectedSqlInstant, instantFromSql);

        // 3️⃣ Verify the converter is never touched
        Mockito.verifyZeroInteractions(mockConverter);

        // 4️⃣ Null input should throw NullPointerException (cast succeeds, but .toInstant() on null fails)
        try {
            DateConversions.toInstant(null, mockConverter);
            fail("Expected NullPointerException when passing null as the source object");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
