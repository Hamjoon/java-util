package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link Converter#convert2boolean(Object)}.
 */
public class Converter_convert2boolean_33_STest {

    @Test
    public void testConvert2boolean() {
        // Prepare a set of inputs and the expected boolean result.
        Map<Object, Boolean> cases = new LinkedHashMap<>();
        cases.put(Boolean.TRUE, true);
        cases.put(Boolean.FALSE, false);
        cases.put("true", true);
        cases.put("TRUE", true);
        cases.put("yes", true);
        cases.put("YES", true);
        cases.put("on", true);
        cases.put("1", true);
        cases.put("false", false);
        cases.put("FALSE", false);
        cases.put("no", false);
        cases.put("NO", false);
        cases.put("off", false);
        cases.put("0", false);
        cases.put("", false);
        cases.put(1, true);
        cases.put(0, false);
        cases.put(2L, true);
        cases.put(0L, false);
        cases.put(0.0, false);
        cases.put(0.1, true);
        cases.put(null, false);
        // An object whose toString() returns a true‑like string should be treated as true.
        cases.put(new Object() {
            @Override public String toString() { return "true"; }
        }, true);

        // Execute the conversion and verify the result for each case.
        for (Map.Entry<Object, Boolean> entry : cases.entrySet()) {
            Object input = entry.getKey();
            Boolean expected = entry.getValue();
            boolean actual = Converter.convert2boolean(input);
            assertEquals(
                "convert2boolean(" + (input == null ? "null" : input.getClass().getSimpleName() + ":" + input) + ")",
                expected,
                actual
            );
        }
    }
}
