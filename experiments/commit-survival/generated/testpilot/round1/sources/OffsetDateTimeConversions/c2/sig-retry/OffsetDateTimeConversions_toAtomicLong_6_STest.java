package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toAtomicLong_6_STest {

    @Test
    public void testToAtomicLong_WithOffsetDateTime() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class); // not used for this path
        OffsetDateTime odt = OffsetDateTime.of(2020, 1, 2, 3, 4, 5, 0, ZoneOffset.UTC);
        long expectedMillis = odt.toInstant().toEpochMilli();

        // Act
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(odt, mockConverter);

        // Assert
        assertNotNull("Result should not be null for OffsetDateTime input", result);
        assertEquals("AtomicLong value should match epoch‑millis of the OffsetDateTime",
                expectedMillis, result.get());
    }

    @Test
    public void testToAtomicLong_WithNumber_isNotSupported() {
        // The current implementation of OffsetDateTimeConversions.toAtomicLong only accepts
        // OffsetDateTime instances. Supplying a Number (e.g., Long) should therefore result
        // in a ClassCastException. This test verifies that behaviour.
        Converter mockConverter = Mockito.mock(Converter.class);
        Long plainLong = 123_456L;

        try {
            OffsetDateTimeConversions.toAtomicLong(plainLong, mockConverter);
            fail("Expected ClassCastException when passing a Long to toAtomicLong");
        } catch (ClassCastException e) {
            // Expected path – test passes
        }
    }

    @Test
    public void testToAtomicLong_WithString_isNotSupported() {
        // Similar to the Number case, passing a String should also trigger a ClassCastException
        // because the method only handles OffsetDateTime values.
        Converter mockConverter = Mockito.mock(Converter.class);
        String numericString = "987654321";

        try {
            OffsetDateTimeConversions.toAtomicLong(numericString, mockConverter);
            fail("Expected ClassCastException when passing a String to toAtomicLong");
        } catch (ClassCastException e) {
            // Expected path – test passes
        }
    }
}
