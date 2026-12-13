package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import java.sql.Date;
import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toSqlDate_9_SBTest {

    @Test
    public void testToSqlDate() {
        // Given a known epoch millisecond value (2021-06-01T00:00:00Z)
        long epochMillis = 1622505600000L; // 2021-06-01 00:00:00 UTC

        // When converting the long value to java.sql.Date via the static method
        Date sqlDate = OffsetDateTimeConversions.toSqlDate(epochMillis, null);

        // Then the resulting java.sql.Date should contain the exact same millisecond value
        assertNotNull("Resulting Date should not be null", sqlDate);
        assertEquals("The sqlDate should represent the same epoch milliseconds as the input",
                     epochMillis, sqlDate.getTime());
    }
}
