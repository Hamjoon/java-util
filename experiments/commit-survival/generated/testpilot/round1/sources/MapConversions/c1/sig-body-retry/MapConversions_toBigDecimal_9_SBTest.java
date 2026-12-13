package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link MapConversions#toBigDecimal(Object, Converter)}.
 *
 * The original test passed a {@code String} directly, but the implementation
 * casts the source to a {@code Map}, causing a {@code ClassCastException}.
 * This version supplies a {@code Map} containing the value to be converted.
 */
public class MapConversions_toBigDecimal_9_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: create a mock Converter that knows how to convert a String to BigDecimal
        Converter converter = Mockito.mock(Converter.class);
        String stringValue = "123.45";
        BigDecimal expected = new BigDecimal("123.45");

        // The MapConversions implementation extracts the value from the map using the key "value"
        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put("value", stringValue);

        // Mock the conversion of the extracted string to BigDecimal
        Mockito.when(converter.convert(stringValue, BigDecimal.class)).thenReturn(expected);

        // Act: invoke the method under test with the map source
        BigDecimal result = MapConversions.toBigDecimal(sourceMap, converter);

        // Assert: the result should be the BigDecimal produced by the mock Converter
        assertEquals("Converted value should match the expected BigDecimal", expected, result);

        // Additional sanity check: a null source should yield null (no conversion attempted)
        assertNull("Null source should return null", MapConversions.toBigDecimal(null, converter));
    }
}
