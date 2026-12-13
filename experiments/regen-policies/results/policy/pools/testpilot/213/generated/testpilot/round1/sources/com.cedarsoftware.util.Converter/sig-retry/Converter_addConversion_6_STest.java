package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converter#addConversion(Class, Class, Convert)}.
 */
public class Converter_addConversion_6_STest {

    @Test
    public void testAddConversion() {
        // Arrange – create two mock conversion functions for String → Integer
        @SuppressWarnings("unchecked")
        Convert<Integer> firstMock = (Convert<Integer>) Mockito.mock(Convert.class);
        @SuppressWarnings("unchecked")
        Convert<Integer> secondMock = (Convert<Integer>) Mockito.mock(Convert.class);

        // The first mock will return 111, the second mock will return 222
        Mockito.when(firstMock.convert(
                Mockito.any(),
                Mockito.<Class<Integer>>eq(Integer.class),
                Mockito.any()))
               .thenReturn(111);
        Mockito.when(secondMock.convert(
                Mockito.any(),
                Mockito.<Class<Integer>>eq(Integer.class),
                Mockito.any()))
               .thenReturn(222);

        // Act – register the first conversion
        Convert<?> previous = Converter.addConversion(String.class, Integer.class, firstMock);

        // Assert – there was no previous conversion
        assertNull("First registration should return null (no previous conversion)", previous);

        // Act – use the newly registered conversion
        Integer result1 = Converter.convert("any string", Integer.class);

        // Assert – the result comes from the first mock
        assertEquals("Result should be the value supplied by the first mock conversion",
                Integer.valueOf(111), result1);

        // Act – register a second conversion for the same source/target pair
        Convert<?> returnedPrevious = Converter.addConversion(String.class, Integer.class, secondMock);

        // Assert – the method should return the previously registered conversion (firstMock)
        assertSame("addConversion should return the previously registered Convert instance",
                firstMock, returnedPrevious);

        // Act – convert again, now the second mock should be used
        Integer result2 = Converter.convert("another string", Integer.class);

        // Assert – the result now comes from the second mock
        assertEquals("Result should be the value supplied by the second mock conversion",
                Integer.valueOf(222), result2);
    }
}
