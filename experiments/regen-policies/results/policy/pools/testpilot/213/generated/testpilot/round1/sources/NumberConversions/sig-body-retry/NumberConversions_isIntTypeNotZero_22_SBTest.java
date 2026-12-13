package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link NumberConversions#isIntTypeNotZero(Object, Converter)}.
 *
 * The original test passed a {@code String} as the value, which caused a
 * {@code ClassCastException} because {@code NumberConversions.isIntTypeNotZero}
 * expects the supplied object to be a {@code Number} (or {@code null}) before any
 * conversion is attempted.  This fixed version supplies actual {@code Number}
 * instances and verifies the expected true/false outcomes without involving a
 * mock {@link Converter}.
 */
public class NumberConversions_isIntTypeNotZero_22_SBTest {

    @Test
    public void testIsIntTypeNotZero() {
        // Zero value – should be reported as NOT an int‑type‑not‑zero (i.e. false)
        assertFalse("Zero value should be reported as not‑int‑type‑not‑zero",
                NumberConversions.isIntTypeNotZero(0L, null));

        // Non‑zero value – should be reported as an int‑type‑not‑zero (i.e. true)
        assertTrue("Non‑zero value should be reported as int‑type‑not‑zero",
                NumberConversions.isIntTypeNotZero(42L, null));
    }
}
