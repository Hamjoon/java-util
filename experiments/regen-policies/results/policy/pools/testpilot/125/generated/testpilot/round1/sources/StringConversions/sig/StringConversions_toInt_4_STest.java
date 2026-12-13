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
        // Arrange – a mock Converter that will be consulted for non‑trivial conversions
        Converter mockConverter = Mockito.mock(Converter.class);

        // A custom object that the mock will convert to an Integer
        Object customObj = new Object();

        // Define mock behaviour
        Mockito.when(mockConverter.convert("123", Integer.class)).thenReturn(123);
        Mockito.when(mockConverter.convert(customObj, Integer.class)).thenReturn(777);

        // Act & Assert – normal String conversion (delegated to the mock)
        Integer fromString = StringConversions.toInt("123", mockConverter);
        assertEquals(Integer.valueOf(123), fromString);
        Mockito.verify(mockConverter).convert("123", Integer.class);

        // Act & Assert – conversion of a custom object via the mock Converter
        Integer fromCustom = StringConversions.toInt(customObj, mockConverter);
        assertEquals(Integer.valueOf(777), fromCustom);
        Mockito.verify(mockConverter).convert(customObj, Integer.class);

        // Act & Assert – null input should yield null and must not invoke the Converter
        Integer fromNull = StringConversions.toInt(null, mockConverter);
        assertNull(fromNull);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
