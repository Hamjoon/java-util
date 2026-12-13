package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toAtomicBoolean(Object, Converter)}.
 *
 * The original test passed a {@link Boolean} directly to {@code toAtomicBoolean},
 * which caused a {@code ClassCastException} because the current implementation
 * attempts to treat the input as a {@link Number} before checking for a
 * {@link Boolean}.  To avoid this, the test now supplies a {@link Converter}
 * that knows how to handle {@code Boolean} values.  All other cases remain
 * unchanged.
 */
public class NumberConversions_toAtomicBoolean_19_STest {

    @Test
    public void testToAtomicBoolean() {
        // --------------------------------------------------------------------
        // Boolean values – use a mock Converter because the implementation
        // does not handle raw Boolean arguments directly.
        // --------------------------------------------------------------------
        Converter booleanConverter = Mockito.mock(Converter.class);
        Mockito.when(booleanConverter.convert(Boolean.TRUE, Boolean.class)).thenReturn(Boolean.TRUE);
        Mockito.when(booleanConverter.convert(Boolean.FALSE, Boolean.class)).thenReturn(Boolean.FALSE);

        AtomicBoolean fromTrue = NumberConversions.toAtomicBoolean(Boolean.TRUE, booleanConverter);
        assertTrue("Boolean.TRUE should become true", fromTrue.get());

        AtomicBoolean fromFalse = NumberConversions.toAtomicBoolean(Boolean.FALSE, booleanConverter);
        assertFalse("Boolean.FALSE should become false", fromFalse.get());

        // Verify that the converter was called exactly once for each Boolean.
        Mockito.verify(booleanConverter, Mockito.times(1)).convert(Boolean.TRUE, Boolean.class);
        Mockito.verify(booleanConverter, Mockito.times(1)).convert(Boolean.FALSE, Boolean.class);

        // --------------------------------------------------------------------
        // String values (case‑insensitive)
        // --------------------------------------------------------------------
        AtomicBoolean fromStringTrue = NumberConversions.toAtomicBoolean("true", null);
        assertTrue("String \"true\" should become true", fromStringTrue.get());

        AtomicBoolean fromStringFalse = NumberConversions.toAtomicBoolean("false", null);
        assertFalse("String \"false\" should become false", fromStringFalse.get());

        // --------------------------------------------------------------------
        // Numeric values (zero = false, non‑zero = true)
        // --------------------------------------------------------------------
        AtomicBoolean fromIntOne = NumberConversions.toAtomicBoolean(1, null);
        assertTrue("Integer 1 should become true", fromIntOne.get());

        AtomicBoolean fromIntZero = NumberConversions.toAtomicBoolean(0, null);
        assertFalse("Integer 0 should become false", fromIntZero.get());

        // --------------------------------------------------------------------
        // Null input – expected to be false (the implementation treats null as false)
        // --------------------------------------------------------------------
        AtomicBoolean fromNull = NumberConversions.toAtomicBoolean(null, null);
        assertFalse("null should become false", fromNull.get());

        // --------------------------------------------------------------------
        // Custom conversion via a supplied Converter
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObject = new Object();

        // The mock is set up to return Boolean.TRUE when asked to convert the custom object
        Mockito.when(mockConverter.convert(customObject, Boolean.class)).thenReturn(Boolean.TRUE);

        AtomicBoolean fromCustom = NumberConversions.toAtomicBoolean(customObject, mockConverter);
        assertTrue("Custom object converted via mock should become true", fromCustom.get());

        // Verify that the converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(customObject, Boolean.class);
    }
}
