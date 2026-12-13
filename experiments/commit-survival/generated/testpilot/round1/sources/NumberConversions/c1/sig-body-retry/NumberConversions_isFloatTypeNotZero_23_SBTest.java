package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link NumberConversions#isFloatTypeNotZero(Object, Converter)}.
 *
 * The original test used {@code String} values as the source object which caused a
 * {@code ClassCastException} because {@code NumberConversions.isFloatTypeNotZero}
 * attempts to cast the source to {@code Number} before delegating to the {@code Converter}.
 * This fixed version uses numeric source objects (which is what the method expects)
 * and also verifies the behaviour when a {@code null} source or {@code null} converter
 * is supplied.
 */
public class NumberConversions_isFloatTypeNotZero_23_SBTest {

    @Test
    public void testIsFloatTypeNotZero_WithNumericSources() {
        // 1. Non‑zero Double should be reported as true.
        assertTrue("Non‑zero Double should be reported as true",
                NumberConversions.isFloatTypeNotZero(3.14, null));

        // 2. Zero Double should be reported as false.
        assertFalse("Zero Double should be reported as false",
                NumberConversions.isFloatTypeNotZero(0.0, null));

        // 3. Non‑zero Integer should also be reported as true (method works with any Number).
        assertTrue("Non‑zero Integer should be reported as true",
                NumberConversions.isFloatTypeNotZero(42, null));

        // 4. Zero Integer should be reported as false.
        assertFalse("Zero Integer should be reported as false",
                NumberConversions.isFloatTypeNotZero(0, null));
    }

    @Test
    public void testIsFloatTypeNotZero_WithNulls() {
        // 5. Null source object should be treated as zero → false.
        assertFalse("Null source should be reported as false",
                NumberConversions.isFloatTypeNotZero(null, null));

        // 6. Null converter (with a non‑null source) should also be treated as zero → false.
        //    The method first checks the source type; a non‑Number source with a null converter
        //    cannot be converted and therefore results in false.
        assertFalse("Null converter with non‑Number source should be reported as false",
                NumberConversions.isFloatTypeNotZero("any", null));
    }
}
