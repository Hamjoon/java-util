package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link Converter#convertToBoolean(Object)}.
 */
public class Converter_convertToBoolean_35_SDTest {

    @Test
    public void testConvertToBoolean() {
        // Prepare a set of inputs and the expected Boolean results.
        Map<Object, Boolean> testCases = new LinkedHashMap<>();
        testCases.put(null, null);                     // null should stay null
        testCases.put(Boolean.TRUE, Boolean.TRUE);    // Boolean true stays true
        testCases.put(Boolean.FALSE, Boolean.FALSE);  // Boolean false stays false
        testCases.put(Integer.valueOf(1), Boolean.TRUE);   // numeric 1 → true
        testCases.put(Integer.valueOf(0), Boolean.FALSE);  // numeric 0 → false
        testCases.put(Long.valueOf(1L), Boolean.TRUE);     // long 1 → true
        testCases.put(Long.valueOf(0L), Boolean.FALSE);    // long 0 → false
        testCases.put("true", Boolean.TRUE);          // string true (any case) → true
        testCases.put("TRUE", Boolean.TRUE);
        testCases.put("false", Boolean.FALSE);        // string false (any case) → false
        testCases.put("FALSE", Boolean.FALSE);
        testCases.put("yes", Boolean.TRUE);           // yes / no → true / false
        testCases.put("no", Boolean.FALSE);
        testCases.put("on", Boolean.TRUE);            // on / off → true / false
        testCases.put("off", Boolean.FALSE);
        testCases.put("1", Boolean.TRUE);             // numeric strings
        testCases.put("0", Boolean.FALSE);
        testCases.put("  true  ", Boolean.TRUE);      // trimmed whitespace
        testCases.put("  FALSE  ", Boolean.FALSE);

        // Execute the conversion and verify each result.
        for (Map.Entry<Object, Boolean> entry : testCases.entrySet()) {
            Object input = entry.getKey();
            Boolean expected = entry.getValue();
            Boolean actual = Converter.convertToBoolean(input);
            if (expected == null) {
                assertNull("Expected null for input: " + input, actual);
            } else {
                assertEquals("Incorrect conversion for input: " + input, expected, actual);
            }
        }
    }
}
