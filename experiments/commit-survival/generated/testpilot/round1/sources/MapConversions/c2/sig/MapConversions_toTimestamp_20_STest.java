package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Date;
import java.sql.Timestamp;

/**
 * Tests for {@link MapConversions#toTimestamp(Object, Converter)}.
 */
public class MapConversions_toTimestamp_20_STest {

    @Test
    public void testToTimestamp() {
        // -----------------------------------------------------------------
        // 1. Convert a java.util.Date to a java.sql.Timestamp
        // -----------------------------------------------------------------
        Date date = new Date(1622548800123L);               // 2021‑06‑01 12:00:00.123 UTC
        Timestamp tsFromDate = MapConversions.toTimestamp(date, null);
        assertNotNull("Timestamp conversion from Date should not be null", tsFromDate);
        assertEquals("Timestamp should have the same epoch millis as the source Date",
                     date.getTime(), tsFromDate.getTime());

        // -----------------------------------------------------------------
        // 2. Pass an existing java.sql.Timestamp – the method should return an
        //    equal Timestamp (it may return the same instance or a new one,
        //    but the value must be identical).
        // -----------------------------------------------------------------
        Timestamp original = new Timestamp(1622548800456L); // 2021‑06‑01 12:00:00.456 UTC
        Timestamp tsFromTimestamp = MapConversions.toTimestamp(original, null);
        assertNotNull("Timestamp conversion from Timestamp should not be null", tsFromTimestamp);
        assertEquals("Resulting Timestamp must be equal to the original Timestamp",
                     original, tsFromTimestamp);
    }
}
