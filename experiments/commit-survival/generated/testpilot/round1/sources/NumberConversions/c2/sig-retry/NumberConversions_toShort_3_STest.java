package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toShort(Object, Converter)}.
 */
public class NumberConversions_toShort_3_STest {

    @Test
    public void testToShort() {
        // ----- 1. Direct conversion of numeric types -----
        // Create a mock Converter that will be used for the null‑value test.
        // It returns 0 when asked to convert a null reference to Short.
        Converter nullHandlingConverter = Mockito.mock(Converter.class);
        // generic stub – for any non‑null object return 55 (will be overridden for null)
        Mockito.when(nullHandlingConverter.convert(Mockito.any(), Mockito.eq(Short.class)))
               .thenReturn((short) 55);
        // specific stub – for a null source return 0
        Mockito.when(nullHandlingConverter.convert(Mockito.isNull(), Mockito.eq(Short.class)))
               .thenReturn((short) 0);

        assertEquals((short) 0, NumberConversions.toShort(null, nullHandlingConverter));
        assertEquals((short) 42, NumberConversions.toShort((short) 42, null));
        assertEquals((short) 123, NumberConversions.toShort(123, null));               // Integer
        assertEquals((short) -7, NumberConversions.toShort(-7L, null));               // Long
        assertEquals((short) 12, NumberConversions.toShort(12.9f, null));             // Float (truncates)
        assertEquals((short) -3, NumberConversions.toShort(-3.7d, null));            // Double (truncates)

        // ----- 2. Conversion from a numeric String -----
        assertEquals((short) 255, NumberConversions.toShort("255", null));
        assertEquals((short) -128, NumberConversions.toShort("-128", null));

        // ----- 3. Use of a Converter for non‑numeric objects -----
        // Create a mock Converter that will be asked to convert a custom object to Short.
        Converter mockConverter = Mockito.mock(Converter.class);
        class CustomObj {}
        CustomObj custom = new CustomObj();

        // When the mock is asked to convert any object to Short, return 55.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Short.class)))
               .thenReturn((short) 55);

        // The NumberConversions method should delegate to the Converter for this type.
        short resultFromConverter = NumberConversions.toShort(custom, mockConverter);
        assertEquals((short) 55, resultFromConverter);

        // Verify that the converter was indeed called exactly once with the custom object.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(custom, Short.class);
    }
}
