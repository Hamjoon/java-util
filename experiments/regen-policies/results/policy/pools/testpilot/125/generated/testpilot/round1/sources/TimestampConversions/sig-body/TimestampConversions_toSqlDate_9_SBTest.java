package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Timestamp;
import java.sql.Date;

/**
 * Tests for {@link TimestampConversions#toSqlDate(Object, Converter)}.
 */
public class TimestampConversions_toSqlDate_9_SBTest {

    @Test
    public void testToSqlDate() {
        // ----- Normal conversion -----
        long expectedMillis = 1622548800000L; // 2021-06-01 12:00:00 UTC
        Timestamp ts = new Timestamp(expectedMillis);
        Converter mockConverter = Mockito.mock(Converter.class);

        Date sqlDate = TimestampConversions.toSqlDate(ts, mockConverter);
        assertNotNull("Resulting java.sql.Date should not be null", sqlDate);
        assertEquals("The time value of the java.sql.Date should match the Timestamp",
                     expectedMillis, sqlDate.getTime());

        // ----- Invalid input (not a Timestamp) -----
        Object notATimestamp = new Object();
        try {
            TimestampConversions.toSqlDate(notATimestamp, mockConverter);
            fail("Expected ClassCastException when passing a non‑Timestamp object");
        } catch (ClassCastException e) {
            // Expected exception – test passes
        }
    }
}
