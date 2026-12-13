package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2AtomicBoolean_41_STest {

    @Test
    public void testConvert2AtomicBoolean() {
        // Prepare a set of inputs and the expected boolean value after conversion
        Map<Object, Boolean> cases = new LinkedHashMap<>();
        cases.put(Boolean.TRUE, true);
        cases.put(Boolean.FALSE, false);
        cases.put("true", true);
        cases.put("TRUE", true);
        cases.put("false", false);
        cases.put("FALSE", false);
        cases.put("TrUe", true);
        cases.put("FaLsE", false);
        cases.put(1, true);
        cases.put(0, false);
        cases.put(1L, true);
        cases.put(0L, false);
        cases.put((short) 1, true);
        cases.put((short) 0, false);
        cases.put((byte) 1, true);
        cases.put((byte) 0, false);
        cases.put(null, null); // expected null result for null input

        for (Map.Entry<Object, Boolean> entry : cases.entrySet()) {
            Object input = entry.getKey();
            Boolean expected = entry.getValue();

            AtomicBoolean result = Converter.convert2AtomicBoolean(input);
            if (expected == null) {
                assertNull("Input: " + input, result);
            } else {
                assertNotNull("Input: " + input, result);
                assertEquals("Input: " + input, expected.booleanValue(), result.get());
            }
        }

        // Verify that an unsupported type throws an IllegalArgumentException
        try {
            Converter.convert2AtomicBoolean(new Object());
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException e) {
            // expected path
            assertTrue(e.getMessage().contains("cannot convert"));
        }
    }
}
