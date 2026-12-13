package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#convertToBoolean(Object)}.
 *
 * The test covers the most common conversion scenarios:
 * <ul>
 *   <li>Null input returns {@code null}</li>
 *   <li>Boolean values are returned unchanged</li>
 *   <li>Numeric values – zero is {@code false}, any non‑zero is {@code true}</li>
 *   <li>String values – a set of recognised true/false literals</li>
 *   <li>Unrecognised strings result in {@code null}</li>
 * </ul>
 */
public class Converter_convertToBoolean_34_STest {

    @Test
    public void testConvertToBoolean() {
        // null input
        assertNull("null should convert to null", Converter.convertToBoolean(null));

        // Boolean inputs
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(Boolean.TRUE));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(Boolean.FALSE));

        // Numeric inputs
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(1));          // int
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(0));         // int
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(42L));       // long
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(0L));       // long
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(3.14));       // double
        assertEquals(Boolean.FALSE, Converter.convertToBoolean(0.0));     // double

        // String inputs – true literals
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("true"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("TRUE"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("yes"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("YES"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("y"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("Y"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("1"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("on"));
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("ON"));

        // String inputs – false literals
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("false"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("FALSE"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("no"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("NO"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("n"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("N"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("0"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("off"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("OFF"));

        // Unrecognised string – should return null
        assertNull("Unrecognised string should convert to null",
                Converter.convertToBoolean("maybe"));
        assertNull("Empty string should convert to null",
                Converter.convertToBoolean(""));
        assertNull("Whitespace only should convert to null",
                Converter.convertToBoolean("   "));

        // Object with a meaningful toString()
        Object custom = new Object() {
            @Override public String toString() { return "yes"; }
        };
        assertEquals(Boolean.TRUE, Converter.convertToBoolean(custom));
    }
}
