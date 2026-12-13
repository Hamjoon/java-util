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
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Instant instant = Instant.ofEpochMilli(123_456_789L);

        // Act & Assert – normal conversion
        long epochMilli = InstantConversions.toLong(instant, mockConverter);
        assertEquals(123_456_789L, epochMilli);

        // Act & Assert – non‑Instant argument should cause ClassCastException
        try {
            InstantConversions.toLong("not an instant", mockConverter);
            fail("Expected ClassCastException for non‑Instant argument");
        } catch (ClassCastException expected) {
            // expected
        }

        // Act & Assert – null argument should cause NullPointerException
        try {
            InstantConversions.toLong(null, mockConverter);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
