package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toString(Object, Converter)}.
 */
public class MapConversions_toString_11_STest {

    @Test
    public void testToString_withString_throwsClassCastException() {
        // Arrange – create a mock Converter
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        try {
            MapConversions.toString("hello world", mockConverter);
            fail("Expected ClassCastException to be thrown");
        } catch (ClassCastException e) {
            // Expected exception – verify that the converter was never invoked
            Mockito.verify(mockConverter, Mockito.never())
                   .convert(Mockito.any(), Mockito.eq(String.class));
        }
    }

    @Test
    public void testToString_withInteger_usesConverter() {
        // Arrange – create a mock Converter
        Converter mockConverter = Mockito.mock(Converter.class);

        // Stub the converter to return a specific string when converting an Integer
        Mockito.when(mockConverter.convert(Mockito.eq(123), Mockito.eq(String.class)))
               .thenReturn("123");

        // Act – when the source object is not a String, the converter should be used
        Integer fromInteger = 123;
        String resultInteger = MapConversions.toString(fromInteger, mockConverter);
        assertEquals("123", resultInteger);

        // Verify that the converter was called exactly once with the Integer and String.class
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(fromInteger), Mockito.eq(String.class));
    }
}
