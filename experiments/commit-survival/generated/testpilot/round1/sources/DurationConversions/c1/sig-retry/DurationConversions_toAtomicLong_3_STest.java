package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import java.time.Duration;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests for {@link DurationConversions#toAtomicLong(Object, Converter)}.
 */
public class DurationConversions_toAtomicLong_3_STest {

    // a simple POJO used to verify that the supplied Converter is consulted
    private static class Dummy { }

    @Test
    public void testToAtomicLong() {
        // -----------------------------------------------------------------
        // 1. Conversion from a numeric String using a mock Converter
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(eq("12345"), eq(Long.class))).thenReturn(12345L);
        AtomicLong fromString = DurationConversions.toAtomicLong("12345", mockConverter);
        assertNotNull("Conversion from String should not be null", fromString);
        assertEquals("AtomicLong value from String is incorrect", 12345L, fromString.get());

        // -----------------------------------------------------------------
        // 2. Conversion from a Number (Integer) using a mock Converter
        // -----------------------------------------------------------------
        Mockito.when(mockConverter.convert(eq(Integer.valueOf(6789)), eq(Long.class))).thenReturn(6789L);
        AtomicLong fromInteger = DurationConversions.toAtomicLong(Integer.valueOf(6789), mockConverter);
        assertNotNull("Conversion from Integer should not be null", fromInteger);
        assertEquals("AtomicLong value from Integer is incorrect", 6789L, fromInteger.get());

        // -----------------------------------------------------------------
        // 3. Passing an already‑AtomicLong instance should return the same instance
        // -----------------------------------------------------------------
        AtomicLong original = new AtomicLong(555L);
        AtomicLong fromAtomic = DurationConversions.toAtomicLong(original, null);
        assertSame("When the source is already an AtomicLong the same instance should be returned",
                original, fromAtomic);

        // -----------------------------------------------------------------
        // 4. Conversion of a java.time.Duration (interpreted as milliseconds)
        // -----------------------------------------------------------------
        Duration duration = Duration.ofSeconds(2); // 2000 ms
        AtomicLong fromDuration = DurationConversions.toAtomicLong(duration, null);
        assertNotNull("Conversion from Duration should not be null", fromDuration);
        assertEquals("AtomicLong value from Duration (ms) is incorrect", 2000L, fromDuration.get());

        // -----------------------------------------------------------------
        // 5. Using a mock Converter for a type that DurationConversions does not handle directly
        // -----------------------------------------------------------------
        Dummy dummy = new Dummy();
        Converter mockConverterForDummy = Mockito.mock(Converter.class);
        Mockito.when(mockConverterForDummy.convert(eq(dummy), eq(Long.class))).thenReturn(777L);
        AtomicLong fromDummy = DurationConversions.toAtomicLong(dummy, mockConverterForDummy);
        assertNotNull("Conversion via mock Converter should not be null", fromDummy);
        assertEquals("AtomicLong value from mock Converter is incorrect", 777L, fromDummy.get());

        // Verify that the mock was actually invoked for the Dummy case
        Mockito.verify(mockConverterForDummy).convert(eq(dummy), eq(Long.class));
    }
}
