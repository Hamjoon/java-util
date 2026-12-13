package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import static org.junit.Assert.*;

public class MapConversions_toThrowable_40_SBTest {

    @Test
    public void testToThrowable() {
        // Arrange – build a map that describes an IllegalStateException with a cause
        CompactMap<String, Object> map = new CompactMap<>();
        map.put(MapConversions.CLASS, "java.lang.IllegalStateException");
        map.put(MapConversions.MESSAGE, "illegal state occurred");

        // nested map describing the cause (NullPointerException)
        CompactMap<String, Object> causeMap = new CompactMap<>();
        causeMap.put(MapConversions.CLASS, "java.lang.NullPointerException");
        causeMap.put(MapConversions.MESSAGE, "null pointer inside");

        map.put(MapConversions.CAUSE, causeMap);

        // Use a real Converter instance (the library’s default implementation)
        Converter converter = new Converter(new ConverterOptions());

        // Act – reconstruct the Throwable from the map, targeting the generic Exception class
        Throwable result = MapConversions.toThrowable(map, converter, Exception.class);

        // Assert – the correct concrete type is used
        assertTrue("Result should be an IllegalStateException", result instanceof IllegalStateException);
        // Assert – the message from the map is set
        assertEquals("illegal state occurred", result.getMessage());
        // Assert – the cause is correctly instantiated and attached
        assertNotNull("Cause should not be null", result.getCause());
        assertTrue("Cause should be a NullPointerException", result.getCause() instanceof NullPointerException);
        assertEquals("null pointer inside", result.getCause().getMessage());
        // Assert – the stack trace has been cleared as per implementation
        assertEquals("Stack trace should be cleared", 0, result.getStackTrace().length);
    }
}
