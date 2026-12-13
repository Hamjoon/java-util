package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import com.cedarsoftware.util.convert.LongConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.time.LocalTime;

/**
 * Tests the {@code AtomicIntegerConversions.toLocalTime(Object, Converter)} method.
 * The test verifies that the method correctly delegates to {@code LongConversions.toLocalTime}
 * by comparing the returned {@link LocalTime} with the value produced by the direct call
 * to {@code LongConversions.toLocalTime}.
 */
public class AtomicIntegerConversions_toLocalTime_2_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange: an AtomicInteger with a known value and a dummy Converter.
        AtomicInteger atomicInt = new AtomicInteger(12_345);
        Converter dummyConverter = new Converter() {
            // No conversion logic is required for this test because
            // LongConversions.toLocalTime does not invoke any methods on the Converter
            // for the simple long‑to‑LocalTime conversion used here.
        };

        // Act: invoke the method under test.
        LocalTime actual = AtomicIntegerConversions.toLocalTime(atomicInt, dummyConverter);

        // Compute the expected result by calling the delegated method directly.
        LocalTime expected = LongConversions.toLocalTime(12_345L, dummyConverter);

        // Assert: the two results must be equal.
        assertEquals("AtomicIntegerConversions should delegate to LongConversions correctly",
                     expected, actual);
    }
}
