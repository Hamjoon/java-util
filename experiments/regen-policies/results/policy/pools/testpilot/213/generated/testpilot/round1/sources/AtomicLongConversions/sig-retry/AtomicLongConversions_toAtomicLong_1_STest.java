package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicLongConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Tests for {@link AtomicLongConversions#toAtomicLong(Object, Converter)}.
 */
public class AtomicLongConversions_toAtomicLong_1_STest {

    @Test
    public void testToAtomicLong() {
        // 1. Null source should return null (no conversion needed)
        assertNull(AtomicLongConversions.toAtomicLong(null, null));

        // -----------------------------------------------------------------
        // 2. Converting a Number (Long) – the library does not handle Number
        //    directly, so we provide a Converter that knows how to do it.
        // -----------------------------------------------------------------
        Converter numberConverter = Mockito.mock(Converter.class);
        AtomicLong expectedFromLong = new AtomicLong(42L);
        Mockito.when(numberConverter.convert(Mockito.eq(Long.valueOf(42L)), Mockito.eq(AtomicLong.class)))
               .thenReturn(expectedFromLong);

        AtomicLong fromLong = AtomicLongConversions.toAtomicLong(Long.valueOf(42L), numberConverter);
        assertNotNull("Conversion of Long should not be null", fromLong);
        assertEquals("Converted value should match the source Long", 42L, fromLong.get());
        // Verify that the converter was actually used.
        Mockito.verify(numberConverter, Mockito.times(1))
               .convert(Long.valueOf(42L), AtomicLong.class);

        // -----------------------------------------------------------------
        // 3. Converting a Number (Integer) – also requires a Converter.
        // -----------------------------------------------------------------
        AtomicLong expectedFromInt = new AtomicLong(7L);
        Mockito.when(numberConverter.convert(Mockito.eq(Integer.valueOf(7)), Mockito.eq(AtomicLong.class)))
               .thenReturn(expectedFromInt);

        AtomicLong fromInt = AtomicLongConversions.toAtomicLong(Integer.valueOf(7), numberConverter);
        assertNotNull("Conversion of Integer should not be null", fromInt);
        assertEquals("Converted value should match the source Integer", 7L, fromInt.get());
        Mockito.verify(numberConverter, Mockito.times(1))
               .convert(Integer.valueOf(7), AtomicLong.class);

        // -----------------------------------------------------------------
        // 4. Converting a numeric String – this case is handled directly by the method.
        // -----------------------------------------------------------------
        AtomicLong fromString = AtomicLongConversions.toAtomicLong("123", null);
        assertNotNull("Conversion of numeric String should not be null", fromString);
        assertEquals("Parsed value should be correct", 123L, fromString.get());

        // -----------------------------------------------------------------
        // 5. When the source type is not directly supported, the provided Converter
        //    should be invoked. We mock a Converter that returns a predefined
        //    AtomicLong for a specific input.
        // -----------------------------------------------------------------
        Converter customConverter = Mockito.mock(Converter.class);
        AtomicLong customExpected = new AtomicLong(999L);
        Mockito.when(customConverter.convert(Mockito.eq("999"), Mockito.eq(AtomicLong.class)))
               .thenReturn(customExpected);

        AtomicLong fromCustom = AtomicLongConversions.toAtomicLong("999", customConverter);
        // The method should return exactly the instance supplied by the mock converter.
        assertSame("Converter should supply the AtomicLong instance", customExpected, fromCustom);
        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(customConverter, Mockito.times(1)).convert("999", AtomicLong.class);
    }
}
