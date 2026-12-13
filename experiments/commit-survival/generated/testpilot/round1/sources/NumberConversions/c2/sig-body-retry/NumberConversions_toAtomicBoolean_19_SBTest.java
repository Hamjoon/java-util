package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;

/**
 * Tests for {@link NumberConversions#toAtomicBoolean(Object, Converter)}.
 */
public class NumberConversions_toAtomicBoolean_19_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // -----------------------------------------------------------------
        // 1. Null input should be interpreted as zero → false.
        //    The method under test expects a Converter to handle the null
        //    case, otherwise it will try to call longValue() on a null
        //    reference and throw NPE.  We therefore provide a mock Converter
        //    that returns 0L for a null input.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(isNull(), eq(Long.class))).thenReturn(0L);
        AtomicBoolean fromNull = NumberConversions.toAtomicBoolean(null, mockConverter);
        assertNotNull("Result must never be null", fromNull);
        assertFalse("Null input should produce false", fromNull.get());

        // -----------------------------------------------------------------
        // 2. String representations of numbers.
        //    No custom Converter is needed – the method can handle strings
        //    directly.
        // -----------------------------------------------------------------
        assertTrue("Non‑zero numeric string should be true",
                NumberConversions.toAtomicBoolean("42", null).get());
        assertFalse("Zero numeric string should be false",
                NumberConversions.toAtomicBoolean("0", null).get());

        // -----------------------------------------------------------------
        // 3. Mocked Converter for a custom object returning a non‑zero long.
        // -----------------------------------------------------------------
        Object customTrue = new Object();
        Mockito.when(mockConverter.convert(customTrue, eq(Long.class))).thenReturn(7L);
        AtomicBoolean fromCustomTrue = NumberConversions.toAtomicBoolean(customTrue, mockConverter);
        assertTrue("Custom object converted to non‑zero long should be true", fromCustomTrue.get());

        // -----------------------------------------------------------------
        // 4. Mocked Converter for a custom object returning zero.
        // -----------------------------------------------------------------
        Object customFalse = new Object();
        Mockito.when(mockConverter.convert(customFalse, eq(Long.class))).thenReturn(0L);
        AtomicBoolean fromCustomFalse = NumberConversions.toAtomicBoolean(customFalse, mockConverter);
        assertFalse("Custom object converted to zero should be false", fromCustomFalse.get());
    }
}
