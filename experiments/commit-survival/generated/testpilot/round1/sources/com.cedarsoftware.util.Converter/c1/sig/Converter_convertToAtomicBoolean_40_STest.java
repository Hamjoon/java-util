package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class Converter_convertToAtomicBoolean_40_STest {

    @Test
    public void testConvertToAtomicBoolean() {
        // Prepare a set of inputs and the expected boolean value of the resulting AtomicBoolean
        Map<Object, Boolean> inputs = new LinkedHashMap<>();
        inputs.put(Boolean.TRUE, true);
        inputs.put(Boolean.FALSE, false);
        inputs.put("true", true);
        inputs.put("false", false);
        inputs.put(1, true);
        inputs.put(0, false);
        inputs.put(new AtomicBoolean(true), true);
        inputs.put(new AtomicBoolean(false), false);

        // Verify each conversion yields an AtomicBoolean with the expected primitive value
        for (Map.Entry<Object, Boolean> entry : inputs.entrySet()) {
            Object from = entry.getKey();
            Boolean expected = entry.getValue();

            AtomicBoolean result = Converter.convertToAtomicBoolean(from);
            assertNotNull("Result should not be null for input: " + from, result);
            assertEquals("Converted value mismatch for input: " + from, expected, result.get());
        }

        // Verify that a null input returns null (the documented behaviour of the converter)
        assertNull("Result should be null when converting a null reference",
                Converter.convertToAtomicBoolean(null));
    }
}
