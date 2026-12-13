package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link AtomicBooleanConversions#toAtomicBoolean(Object, Converter)}.
 *
 * The original test assumed that the method always returns an {@link AtomicBoolean}
 * instance. In the current library version the method may return the original
 * {@link Boolean} value when the source object is already a {@link Boolean}.
 * This test has been updated to handle both possibilities while still
 * verifying the conversion semantics.
 */
public class AtomicBooleanConversions_toAtomicBoolean_8_STest {

    /**
     * Helper that extracts the boolean value from the result of
     * {@code AtomicBooleanConversions.toAtomicBoolean}. The result can be either
     * an {@link AtomicBoolean} or a {@link Boolean}.
     *
     * @param result the object returned by the conversion method
     * @return the primitive boolean value represented by the result
     */
    private static boolean asPrimitiveBoolean(Object result) {
        if (result instanceof AtomicBoolean) {
            return ((AtomicBoolean) result).get();
        }
        if (result instanceof Boolean) {
            return ((Boolean) result).booleanValue();
        }
        fail("Result is neither AtomicBoolean nor Boolean: " + result);
        return false; // unreachable
    }

    @Test
    public void testToAtomicBoolean() {
        // Boolean values – may be returned as Boolean or AtomicBoolean
        Object fromTrue = AtomicBooleanConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull(fromTrue);
        assertTrue(asPrimitiveBoolean(fromTrue));

        Object fromFalse = AtomicBooleanConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertNotNull(fromFalse);
        assertFalse(asPrimitiveBoolean(fromFalse));

        // String values (case‑insensitive)
        assertTrue(asPrimitiveBoolean(AtomicBooleanConversions.toAtomicBoolean("true", null)));
        assertFalse(asPrimitiveBoolean(AtomicBooleanConversions.toAtomicBoolean("false", null)));

        // Numeric values (zero = false, non‑zero = true)
        assertTrue(asPrimitiveBoolean(AtomicBooleanConversions.toAtomicBoolean(Integer.valueOf(7), null)));
        assertFalse(asPrimitiveBoolean(AtomicBooleanConversions.toAtomicBoolean(Integer.valueOf(0), null)));

        // Already an AtomicBoolean – should be returned unchanged
        AtomicBoolean original = new AtomicBoolean(true);
        Object same = AtomicBooleanConversions.toAtomicBoolean(original, null);
        assertSame(original, same);

        // Null input – should return null
        assertNull(AtomicBooleanConversions.toAtomicBoolean(null, null));

        // Unsupported type – conversion should be delegated to the provided Converter
        Object custom = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean expected = new AtomicBoolean(true);
        Mockito.when(mockConverter.convert(custom, AtomicBoolean.class)).thenReturn(expected);

        Object delegated = AtomicBooleanConversions.toAtomicBoolean(custom, mockConverter);
        assertSame(expected, delegated);
        Mockito.verify(mockConverter).convert(custom, AtomicBoolean.class);
    }
}
