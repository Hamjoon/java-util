package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link MapConversions#toThrowable(Object, Converter)}.
 */
public class MapConversions_toThrowable_40_STest {

    @Test
    public void testToThrowable() {
        // Build a map that represents a cause Throwable
        CompactLinkedMap causeMap = new CompactLinkedMap();
        causeMap.put("message", "Root cause");

        // Build the main map that represents the Throwable to be created
        CompactLinkedMap mainMap = new CompactLinkedMap();
        mainMap.put("message", "Top level error");
        mainMap.put("cause", causeMap);

        // Use the library's default Converter (it knows how to turn a Map into a Throwable)
        Converter converter = new Converter(new ConverterOptions());

        // Invoke the method under test
        Throwable result = MapConversions.toThrowable(mainMap, converter);

        // Verify that the resulting Throwable has the expected message and cause
        assertNotNull("Resulting Throwable should not be null", result);
        assertEquals("Top level error", result.getMessage());

        Throwable cause = result.getCause();
        assertNotNull("Cause should have been converted", cause);
        assertEquals("Root cause", cause.getMessage());

        // The cause should be an instance of Exception (the default conversion creates an Exception)
        assertTrue(cause instanceof Exception);
    }
}
