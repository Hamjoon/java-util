package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toThrowable_45_SBTest {

    /**
     * Verify that {@link MapConversions#toThrowable(Object, Converter, Class)} correctly:
     * <ul>
     *   <li>chooses the class specified in the map (when it is assignable to the target type)</li>
     *   <li>instantiates the cause exception with its message</li>
     *   <li>passes message and cause to the main exception constructor</li>
     *   <li>populates additional fields (customField)</li>
     *   <li>clears the stack trace</li>
     * </ul>
     */
    @Test
    public void testToThrowable() {
        // --- arrange ---------------------------------------------------------
        Map<String, Object> map = new HashMap<>();

        // main exception data
        map.put(MapConversions.CLASS, CustomException.class.getName());
        map.put(MapConversions.MESSAGE, "main error");
        map.put("customField", "customValue"); // extra field to be populated

        // cause exception data
        map.put(MapConversions.CAUSE, CustomCauseException.class.getName());
        map.put(MapConversions.CAUSE_MESSAGE, "cause error");

        // The Converter class now requires a ConverterOptions instance.
        Converter converter = new Converter(new ConverterOptions());

        // --- act -------------------------------------------------------------
        Throwable result = MapConversions.toThrowable(map, converter, Exception.class);

        // --- assert ----------------------------------------------------------
        // type & message
        assertTrue(result instanceof CustomException);
        assertEquals("main error", result.getMessage());

        // cause
        Throwable cause = result.getCause();
        assertNotNull(cause);
        assertTrue(cause instanceof CustomCauseException);
        assertEquals("cause error", cause.getMessage());

        // custom field populated
        assertEquals("customValue", ((CustomException) result).customField);

        // stack trace cleared
        assertEquals(0, result.getStackTrace().length);
    }

    // -----------------------------------------------------------------------
    // Helper exception classes used by the test
    // -----------------------------------------------------------------------
    public static class CustomCauseException extends Exception {
        public CustomCauseException(String message) {
            super(message);
        }
    }

    public static class CustomException extends Exception {
        // field that should be populated by MapConversions.populateFields
        public String customField;

        public CustomException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
