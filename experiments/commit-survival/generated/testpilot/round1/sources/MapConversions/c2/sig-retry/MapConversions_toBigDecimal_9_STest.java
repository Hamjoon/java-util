package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.MapConversions;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toBigDecimal(Object, Converter)}.
 */
public class MapConversions_toBigDecimal_9_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – create a mock Converter that knows how to turn a numeric String into a BigDecimal
        Converter converter = Mockito.mock(Converter.class);
        String numericString = "123.456";
        BigDecimal expected = new BigDecimal(numericString);
        Mockito.when(converter.convert(numericString, BigDecimal.class)).thenReturn(expected);

        // The MapConversions implementation expects a Map with a "value" entry.
        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put("value", numericString);

        // Act – convert the Map using the method under test
        BigDecimal actual = MapConversions.toBigDecimal(sourceMap, converter);

        // Assert – the result matches the expected BigDecimal and the converter was invoked correctly
        assertEquals("The converted BigDecimal should match the expected value", expected, actual);
        Mockito.verify(converter, Mockito.times(1)).convert(numericString, BigDecimal.class);

        // Additional scenario – a null source should yield null without invoking the converter
        assertNull("Converting a null source should return null", MapConversions.toBigDecimal(null, converter));

        // No further interactions with the mock after the null case
        Mockito.verifyNoMoreInteractions(converter);
    }
}
