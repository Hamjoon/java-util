package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Date;

public class DateConversions_toLong_2_SBTest {

    @Test
    public void testToLong() {
        // Normal case – a Date instance should be converted to its epoch milliseconds
        Date now = new Date();
        long expected = now.getTime();

        // Converter argument is not used by the implementation, but we test both null and a mock
        assertEquals(expected, DateConversions.toLong(now, null));

        Converter mockConverter = Mockito.mock(Converter.class);
        assertEquals(expected, DateConversions.toLong(now, mockConverter));

        // Null input should result in a NullPointerException (the cast to Date fails)
        try {
            DateConversions.toLong(null, null);
            fail("Expected NullPointerException for null 'from' argument");
        } catch (NullPointerException e) {
            // expected
        }

        // Non‑Date input should cause a ClassCastException
        try {
            DateConversions.toLong("not a date", null);
            fail("Expected ClassCastException for non‑Date 'from' argument");
        } catch (ClassCastException e) {
            // expected
        }
    }
}
