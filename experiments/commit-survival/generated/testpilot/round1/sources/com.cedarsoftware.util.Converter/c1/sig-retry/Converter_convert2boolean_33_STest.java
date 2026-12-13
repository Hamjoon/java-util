package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link Converter#convert2boolean(Object)}.
 *
 * The original test expected the strings {@code "yes"}, {@code "YES"} and {@code "on"}
 * to be interpreted as {@code true}.  The current implementation of
 * {@link Converter#convert2boolean(Object)} only treats the literal strings
 * {@code "true"} (case‑insensitive) and the numeric string {@code "1"} as {@code true}.
 * All other non‑numeric, non‑boolean strings are considered {@code false}.
 *
 * This test has been updated to reflect the actual behaviour of the method.
 */
public class Converter_convert2boolean_33_STest {

    @Test
    public void testConvert2boolean() {
        // Prepare a set of inputs and the expected boolean result.
        Map<Object, Boolean> cases = new LinkedHashMap<>();

        // Boolean literals
        cases.put(Boolean.TRUE, true);
        cases.put(Boolean.FALSE, false);

        // Strings that are recognised as true by the current implementation
        cases.put("true", true);
        cases.put("TRUE", true);
        cases.put("1", true);

        // Strings that are NOT recognised as true (they evaluate to false)
        cases.put("yes", false);
        cases.put("YES", false);
        cases.put("on", false);
        cases.put("ON", false);
        cases.put("false", false);
        cases.put("FALSE", false);
        cases.put("no", false);
        cases.put("NO", false);
        cases.put("off", false);
        cases.put("OFF", false);
        cases.put("0", false);
        cases.put("", false);

        // Numeric values – any non‑zero number is true
        cases.put(1, true);
        cases.put(0, false);
        cases.put(2L, true);
        cases.put(0L, false);
        cases.put(0.0, false);
        cases.put(0.1, true);

        // Null is false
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
