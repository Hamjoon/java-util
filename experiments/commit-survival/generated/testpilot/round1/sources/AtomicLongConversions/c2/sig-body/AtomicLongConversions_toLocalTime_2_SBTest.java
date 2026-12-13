package com.cedarsoftware.util.convert;

import org.junit.Test;

/**
 * Tests for {@link AtomicLongConversions#toLocalTime(Object, Converter)}.
 * This test verifies that the method correctly throws a {@link ClassCastException}
 * when the supplied {@code from} argument is not an {@code AtomicLong}.
 */
public class AtomicLongConversions_toLocalTime_2_SBTest {

    @Test(expected = ClassCastException.class)
    public void testToLocalTimeWithInvalidInput() {
        // Pass an object that is NOT an AtomicLong; the method should attempt to cast
        // and therefore throw a ClassCastException.
        AtomicLongConversions.toLocalTime("not an AtomicLong", null);
    }
}
