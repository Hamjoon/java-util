package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link AtomicBooleanConversions#toFloat(Object, Converter)}.
 *
 * The original test attempted to verify delegation to a {@link Converter}
 * for non‑{@link AtomicBoolean} inputs, but the current implementation of
 * {@code AtomicBooleanConversions.toFloat} casts the source argument to
 * {@code AtomicBoolean} before any delegation logic is applied. This results
 * in a {@code ClassCastException} when a non‑AtomicBoolean value (e.g. a
 * {@code String}) is supplied. Consequently, the delegation behaviour cannot
 * be exercised with the existing implementation.
 *
 * The fixed test therefore focuses on the supported use‑case: converting
 * {@link AtomicBoolean} values to {@link Float}. It verifies that {@code true}
 * maps to {@code 1.0f} and {@code false} maps to {@code 0.0f}.
 */
public class AtomicBooleanConversions_toFloat_5_STest {

    @Test
    public void testToFloat_TrueValue() {
        AtomicBoolean trueAb = new AtomicBoolean(true);
        Float result = AtomicBooleanConversions.toFloat(trueAb, null);
        assertEquals(Float.valueOf(1.0f), result);
    }

    @Test
    public void testToFloat_FalseValue() {
        AtomicBoolean falseAb = new AtomicBoolean(false);
        Float result = AtomicBooleanConversions.toFloat(falseAb, null);
        assertEquals(Float.valueOf(0.0f), result);
    }
}
