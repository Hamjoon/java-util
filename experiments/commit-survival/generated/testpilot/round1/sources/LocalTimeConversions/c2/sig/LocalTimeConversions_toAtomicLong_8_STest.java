package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalTimeConversions#toAtomicLong(Object, Converter)}.
 */
public class LocalTimeConversions_toAtomicLong_8_STest {

    @Test
    public void testToAtomicLong() {
        // Arrange – a Converter mock (the implementation does not use it for LocalTime conversion)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Arrange – a LocalTime instance with a known nanosecond‑of‑day value
        LocalTime time = LocalTime.of(1, 2, 3, 456_789_012); // 01:02:03.456789012
        long expectedNanos = time.toNanoOfDay();

        // Act – convert the LocalTime to an AtomicLong
        AtomicLong result = LocalTimeConversions.toAtomicLong(time, mockConverter);

        // Assert – the conversion yields a non‑null AtomicLong with the correct value
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong value should match the LocalTime's nanosecond‑of‑day",
                     expectedNanos, result.get());
    }
}
