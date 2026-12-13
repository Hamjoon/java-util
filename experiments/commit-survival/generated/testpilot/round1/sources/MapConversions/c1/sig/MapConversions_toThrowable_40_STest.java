package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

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

        // Minimal Converter implementation that can turn a map into a Throwable.
        // The real library Converter has many overloads; we only need the one used
        // by MapConversions#toThrowable for nested conversion.
        Converter converter = new Converter() {
            @Override
            @SuppressWarnings("unchecked")
            public <T> T convert(Object from, Class<T> to) {
                if (to == Throwable.class && from instanceof Map) {
                    Map<String, Object> m = (Map<String, Object>) from;
                    String msg = (String) m.get("message");
                    // Use a generic Exception for the purpose of the test
                    return (T) new Exception(msg);
                }
                // For any other conversion request, return null (not used in this test)
                return null;
            }
        };

        // Invoke the method under test
        Throwable result = MapConversions.toThrowable(mainMap, converter);

        // Verify that the resulting Throwable has the expected message and cause
        assertNotNull("Resulting Throwable should not be null", result);
        assertEquals("Top level error", result.getMessage());

        Throwable cause = result.getCause();
        assertNotNull("Cause should have been converted", cause);
        assertEquals("Root cause", cause.getMessage());
        // The cause should be an instance of Exception (as created by our Converter)
        assertTrue(cause instanceof Exception);
    }
}
