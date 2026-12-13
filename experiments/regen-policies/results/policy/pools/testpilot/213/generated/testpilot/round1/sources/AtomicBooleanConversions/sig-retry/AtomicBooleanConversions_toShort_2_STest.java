package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link AtomicBooleanConversions#toShort(Object, Converter)}.
 */
public class AtomicBooleanConversions_toShort_2_STest {

    @Test
    public void testToShortTrue() {
        // true → 1
        Short resultTrue = AtomicBooleanConversions.toShort(new AtomicBoolean(true), null);
        assertEquals(Short.valueOf((short) 1), resultTrue);
    }

    @Test
    public void testToShortFalse() {
        // false → 0
        Short resultFalse = AtomicBooleanConversions.toShort(new AtomicBoolean(false), null);
        assertEquals(Short.valueOf((short) 0), resultFalse);
    }

    @Test
    public void testToShortNullInput() {
        // The implementation throws NPE when the AtomicBoolean argument is null.
        // Verify that this behaviour is as expected.
        assertThrows(NullPointerException.class,
                () -> AtomicBooleanConversions.toShort(null, null));
    }
}
