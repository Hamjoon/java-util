package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toInt(Object, Converter)}.
 */
public class MapConversions_toInt_4_STest {

    @Test
    public void testToInt() {
        // Arrange – create a mock Converter that knows how to convert a String and a null value.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq("42"), Mockito.eq(Integer.class)))
               .thenReturn(42);
        Mockito.when(mockConverter.convert(Mockito.isNull(), Mockito.eq(Integer.class)))
               .thenReturn(null);

        // Act – convert a numeric String.
        Integer fromString = MapConversions.toInt("42", mockConverter);
        // Act – convert a null reference.
        Integer fromNull = MapConversions.toInt(null, mockConverter);

        // Assert – the String conversion yields the expected Integer.
        assertEquals(Integer.valueOf(42), fromString);
        // Assert – a null source yields a null result.
        assertNull(fromNull);

        // Verify that the mock Converter was invoked exactly as expected.
        Mockito.verify(mockConverter).convert("42", Integer.class);
        Mockito.verify(mockConverter).convert(null, Integer.class);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
