package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class MapConversions_toInt_4_SBTest {

    @Test
    public void testToInt() {
        // Arrange – create a mock Converter that knows how to turn a String into an Integer
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert("123", Integer.class)).thenReturn(123);
        Mockito.when(converter.convert(null, Integer.class)).thenReturn(null);

        // Act – invoke the method under test with a non‑null value
        Integer fromString = MapConversions.toInt("123", converter);
        // Act – invoke the method under test with a null value
        Integer fromNull = MapConversions.toInt(null, converter);

        // Assert – verify the conversion results
        assertEquals(Integer.valueOf(123), fromString);
        assertNull(fromNull);

        // Verify – ensure the mock Converter was called exactly as expected
        Mockito.verify(converter).convert("123", Integer.class);
        Mockito.verify(converter).convert(null, Integer.class);
        Mockito.verifyNoMoreInteractions(converter);
    }
}
