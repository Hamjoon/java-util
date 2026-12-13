package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link AtomicBooleanConversions#toShort(Object, Converter)}.
 */
public class AtomicBooleanConversions_toShort_2_STest {

    @Test
    public void testToShort() {
        // true → 1
        Short resultTrue = AtomicBooleanConversions.toShort(new AtomicBoolean(true), null);
        assertEquals(Short.valueOf((short) 1), resultTrue);

        // false → 0
        Short resultFalse = AtomicBooleanConversions.toShort(new AtomicBoolean(false), null);
        assertEquals(Short.valueOf((short) 0), resultFalse);

        // null input should yield null (no NPE)
        Short resultNull = AtomicBooleanConversions.toShort(null, null);
        assertNull(resultNull);
    }
}
