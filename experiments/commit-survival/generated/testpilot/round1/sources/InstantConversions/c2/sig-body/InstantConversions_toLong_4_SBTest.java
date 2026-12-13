package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;

public class InstantConversions_toLong_4_SBTest {

    @Test
    public void testToLong() {
        // -------------------------------------------------
        // 1. Normal conversion – Instant to epoch milli value
        // -------------------------------------------------
        Instant instant = Instant.ofEpochMilli(123_456_789L);
        Converter mockConverter = Mockito.mock(Converter.class); // not used by the method
        long epochMilli = InstantConversions.toLong(instant, mockConverter);
        assertEquals(123_456_789L, epochMilli);

        // -------------------------------------------------
        // 2. Null source – should throw NullPointerException
        // -------------------------------------------------
        try {
            InstantConversions.toLong(null, mockConverter);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException expected) {
            // expected path
        }

        // -------------------------------------------------
        // 3. Wrong type – should throw ClassCastException
        // -------------------------------------------------
        try {
            InstantConversions.toLong("not an instant", mockConverter);
            fail("Expected ClassCastException when source is not an Instant");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
