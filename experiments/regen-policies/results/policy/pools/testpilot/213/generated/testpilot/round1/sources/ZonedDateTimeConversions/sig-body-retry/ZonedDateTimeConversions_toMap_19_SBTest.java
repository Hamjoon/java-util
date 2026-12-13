package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.ZonedDateTime;
import java.util.Map;

import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toMap_19_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a ZonedDateTime and a real Converter instance
        ZonedDateTime now = ZonedDateTime.now();
        Converter converter = new Converter(new ConverterOptions());

        // Act: invoke the method under test
        Map<String, Object> result = ZonedDateTimeConversions.toMap(now, converter);

        // Assert: the map should contain exactly one entry with the proper key and value
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // Retrieve the sole key produced by the conversion
        String key = result.keySet().iterator().next();
        assertNotNull("The map key must not be null", key);

        // The value should be the string representation produced by the Converter
        Object value = result.get(key);
        assertNotNull("Value for the key must not be null", value);
        assertTrue("Value should be a String", value instanceof String);

        // The expected string is the ISO‑8601 representation of the ZonedDateTime
        String expectedString = now.toString();
        assertEquals("String value should match ZonedDateTime.toString()", expectedString, value);
    }
}
