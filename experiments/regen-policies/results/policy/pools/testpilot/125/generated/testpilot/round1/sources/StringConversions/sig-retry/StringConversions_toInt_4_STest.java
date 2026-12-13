package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toInt(Object, Converter)}.
 */
public class StringConversions_toInt_4_STest {

    @Test
    public void testToInt() {
        // Arrange – a mock Converter that will be consulted only for non‑String values
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObj = new Object();

        // Define mock behaviour for the custom object conversion
        Mockito.when(mockConverter.convert(customObj, Integer.class)).thenReturn(777);

        // -----------------------------------------------------------------
        // 1. Normal String conversion – should be handled directly, NOT via the mock
        // -----------------------------------------------------------------
        Integer fromString = StringConversions.toInt("123", mockConverter);
        assertEquals(Integer.valueOf(123), fromString);
        // Verify that the mock was NOT asked to convert the String value
        Mockito.verify(mockConverter, Mockito.never())
               .convert("123", Integer.class);

        // -----------------------------------------------------------------
        // 2. Conversion of a custom object – must be delegated to the mock Converter
        // -----------------------------------------------------------------
        Integer fromCustom = StringConversions.toInt(customObj, mockConverter);
        assertEquals(Integer.valueOf(777), fromCustom);
        Mockito.verify(mockConverter).convert(customObj, Integer.class);

        // -----------------------------------------------------------------
        // 3. Null input – should return null and must not cause any further interaction
        // -----------------------------------------------------------------
        Integer fromNull = StringConversions.toInt(null, mockConverter);
        assertNull(fromNull);
        // No more interactions beyond the one already verified for the custom object
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
