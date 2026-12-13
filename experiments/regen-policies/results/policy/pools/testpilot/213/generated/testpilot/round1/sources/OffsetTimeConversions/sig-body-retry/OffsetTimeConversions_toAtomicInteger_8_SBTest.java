package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicInteger;
import org.mockito.Mockito;

/**
 * Tests for {@link OffsetTimeConversions#toAtomicInteger(Object, Converter)}.
 *
 * The {@code toAtomicInteger} method is intended to convert an {@link java.time.OffsetTime}
 * instance to an {@link AtomicInteger}. The conversion performed by the library is the
 * number of seconds since midnight (i.e., the time‑of‑day expressed as an {@code int}).
 *
 * The original test attempted to pass unrelated types (Integer, String, a custom type)
 * which caused a {@code ClassCastException} because the implementation casts the input
 * to {@code OffsetTime}. This fixed version supplies a proper {@code OffsetTime}
 * instance and verifies the expected conversion result. It also checks the handling of
 * a {@code null} source value.
 */
public class OffsetTimeConversions_toAtomicInteger_8_SBTest {

    @Test
    public void testToAtomicInteger_WithValidOffsetTime() {
        // Arrange: a deterministic OffsetTime (12:34:56 UTC)
        OffsetTime offsetTime = OffsetTime.of(12, 34, 56, 0, ZoneOffset.UTC);
        // The expected number of seconds since midnight: 12*3600 + 34*60 + 56 = 45296
        int expectedSeconds = 12 * 3600 + 34 * 60 + 56;

        Converter dummyConverter = Mockito.mock(Converter.class);

        // Act
        AtomicInteger result = OffsetTimeConversions.toAtomicInteger(offsetTime, dummyConverter);

        // Assert
        assertNotNull("Result should not be null for a valid OffsetTime", result);
        assertEquals("AtomicInteger should contain the seconds‑since‑midnight value",
                     expectedSeconds, result.get());
    }

    @Test
    public void testToAtomicInteger_WithNullSource() {
        // Arrange
        Converter dummyConverter = Mockito.mock(Converter.class);

        // Act
        AtomicInteger result = OffsetTimeConversions.toAtomicInteger(null, dummyConverter);

        // Assert
        assertNull("Result should be null when the source value is null", result);
    }
}
