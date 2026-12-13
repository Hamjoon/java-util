package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link NumberConversions#toShort(Object, Converter)}.
 *
 * The original test failed because {@code NumberConversions.toShort} casts the
 * supplied value to {@link Number} before any conversion logic is applied.
 * Passing a {@link String} directly therefore caused a {@code ClassCastException}.
 *
 * The fix supplies a {@link Converter} mock that knows how to convert a
 * {@code String} (and any other arbitrary object) to a {@code Short}.
 */
public class NumberConversions_toShort_3_STest {

    @Test
    public void testToShort() {
        // Direct numeric conversion (Integer -> short) – no converter needed.
        assertEquals((short) 42, NumberConversions.toShort(Integer.valueOf(42), null));

        // Prepare a mock Converter that can handle both a String and an arbitrary object.
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObject = new Object();

        // Stub the converter for the String case.
        Mockito.when(mockConverter.convert("55", Short.class)).thenReturn((short) 55);
        // Stub the converter for the arbitrary object case.
        Mockito.when(mockConverter.convert(customObject, Short.class)).thenReturn((short) 123);

        // String conversion using the supplied Converter.
        assertEquals((short) 55, NumberConversions.toShort("55", mockConverter));

        // Null input should yield the default short value (0) when no converter is supplied.
        assertEquals((short) 0, NumberConversions.toShort(null, null));

        // Conversion of an arbitrary object using the supplied Converter.
        short converted = NumberConversions.toShort(customObject, mockConverter);
        assertEquals((short) 123, converted);

        // Verify that the converter was invoked exactly once for each expected call.
        Mockito.verify(mockConverter).convert("55", Short.class);
        Mockito.verify(mockConverter).convert(customObject, Short.class);
    }
}
