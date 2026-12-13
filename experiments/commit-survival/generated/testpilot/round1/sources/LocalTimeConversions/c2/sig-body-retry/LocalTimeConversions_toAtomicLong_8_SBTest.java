package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import java.time.LocalTime;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalTimeConversions#toAtomicLong(Object, Converter)}.
 *
 * The original test attempted to pass a {@code String} which caused a
 * {@code ClassCastException} because {@code LocalTimeConversions.toAtomicLong}
 * expects either a {@code Long} (or other {@code Number}) or a {@code LocalTime}
 * instance. This fixed version verifies the supported conversion paths:
 *
 * <ul>
 *   <li>Conversion from a {@code Long} – the value should be wrapped directly.</li>
 *   <li>Conversion from a {@code LocalTime} – the {@code LocalTime} is converted
 *       to its nanosecond‑of‑day representation and wrapped.</li>
 * </ul>
 *
 * The {@link Converter} mock is supplied but should not be invoked for the
 * supported input types.
 */
public class LocalTimeConversions_toAtomicLong_8_SBTest {

    @Test
    public void testToAtomicLongFromLong() {
        // Arrange – a mock Converter (should not be used for a Long input)
        Converter converter = Mockito.mock(Converter.class);

        // Act – convert a Long directly
        AtomicLong atomicFromLong = LocalTimeConversions.toAtomicLong(456L, converter);

        // Assert – the AtomicLong should wrap the original long value
        assertNotNull("AtomicLong should not be null", atomicFromLong);
        assertEquals("AtomicLong should contain the original long value", 456L, atomicFromLong.get());

        // Verify that the mock Converter was never interacted with
        Mockito.verifyNoInteractions(converter);
    }

    @Test
    public void testToAtomicLongFromLocalTime() {
        // Arrange – a mock Converter (should not be used for a LocalTime input)
        Converter converter = Mockito.mock(Converter.class);
        LocalTime time = LocalTime.of(12, 34, 56, 789_000_000); // 12:34:56.789
        long expectedNanos = time.toNanoOfDay();

        // Act – convert a LocalTime instance
        AtomicLong atomicFromTime = LocalTimeConversions.toAtomicLong(time, converter);

        // Assert – the AtomicLong should contain the nanosecond‑of‑day value
        assertNotNull("AtomicLong should not be null", atomicFromTime);
        assertEquals("AtomicLong should contain the nanoseconds of the LocalTime",
                     expectedNanos, atomicFromTime.get());

        // Verify that the mock Converter was never interacted with
        Mockito.verifyNoInteractions(converter);
    }
}
