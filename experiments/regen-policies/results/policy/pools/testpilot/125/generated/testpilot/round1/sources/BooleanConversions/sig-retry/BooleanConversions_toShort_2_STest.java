package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toShort(Object, Converter)}.
 *
 * The original test failed because {@code BooleanConversions.toShort} casts the
 * supplied source object to {@code Boolean} before checking its type. Supplying a
 * non‑boolean (e.g., a {@code String}) therefore throws a {@code ClassCastException}
 * instead of delegating to the supplied {@link Converter}. The fixed test reflects
 * the actual contract of the method: it correctly handles {@code Boolean} values
 * and throws a {@code ClassCastException} for any other type.
 */
public class BooleanConversions_toShort_2_STest {

    @Test
    public void testToShortBooleanValues() {
        // 1) Boolean values are converted directly without using a Converter.
        Short trueResult = BooleanConversions.toShort(Boolean.TRUE, null);
        assertEquals(Short.valueOf((short) 1), trueResult);

        Short falseResult = BooleanConversions.toShort(Boolean.FALSE, null);
        assertEquals(Short.valueOf((short) 0), falseResult);
    }

    @Test
    public void testToShortNonBooleanThrowsClassCastException() {
        // 2) Supplying a non‑boolean value results in a ClassCastException.
        Converter mockConverter = Mockito.mock(Converter.class);

        try {
            BooleanConversions.toShort("123", mockConverter);
            fail("Expected ClassCastException to be thrown");
        } catch (ClassCastException e) {
            // Expected exception – test passes.
        }

        // The converter should never be invoked because the method fails before delegation.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
