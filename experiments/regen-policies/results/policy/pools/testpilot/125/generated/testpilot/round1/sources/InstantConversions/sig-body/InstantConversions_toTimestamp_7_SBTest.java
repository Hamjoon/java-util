package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import java.sql.Timestamp;
import java.time.Instant;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class InstantConversions_toTimestamp_7_SBTest {

    @Test
    public void testToTimestamp() {
        // Normal conversion from Instant to Timestamp
        Instant instant = Instant.now();
        Timestamp expected = Timestamp.from(instant);
        Timestamp actual = InstantConversions.toTimestamp(instant, null);
        assertEquals(expected, actual);

        // Conversion when a Converter is supplied (should be ignored)
        Converter mockConverter = Mockito.mock(Converter.class);
        Timestamp actualWithMock = InstantConversions.toTimestamp(instant, mockConverter);
        assertEquals(expected, actualWithMock);

        // Passing a non‑Instant should result in a ClassCastException
        try {
            InstantConversions.toTimestamp("not an instant", null);
            fail("Expected ClassCastException when converting a non‑Instant object");
        } catch (ClassCastException e) {
            // Expected exception
        }
    }
}
