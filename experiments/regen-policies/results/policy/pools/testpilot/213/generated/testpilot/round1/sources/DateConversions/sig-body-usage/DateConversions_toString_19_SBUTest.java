package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import java.util.Date;
import java.time.Instant;
import static org.junit.Assert.*;

public class DateConversions_toString_19_SBUTest {

    @Test
    public void testToString() {
        // ---- happy path: a proper java.util.Date instance ----
        long epochMillis = 1622547801234L;               // a deterministic timestamp
        Date date = new Date(epochMillis);

        // The method under test does not use the Converter argument, so we can pass null.
        String formatted = DateConversions.toString(date, null);

        // The returned string should be a valid ISO‑8601 instant that represents the same instant.
        Instant parsed = Instant.parse(formatted);
        assertEquals("The formatted string should represent the same instant as the original Date",
                     date.toInstant(), parsed);

        // ---- error path: passing a non‑Date object should result in a ClassCastException ----
        try {
            DateConversions.toString("not a date", null);
            fail("Expected ClassCastException when a non‑Date object is supplied");
        } catch (ClassCastException expected) {
            // Expected exception – test passes
        }
    }
}
