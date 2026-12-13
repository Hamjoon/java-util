package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link Converter#convertToBoolean(Object)}.
 *
 * The test covers the conversion scenarios that are guaranteed by the current
 * implementation of {@code Converter.convertToBoolean}:
 * <ul>
 *   <li>Null input returns {@code null}</li>
 *   <li>Boolean values are returned unchanged</li>
 *   <li>Numeric values – zero is {@code false}, any non‑zero is {@code true}</li>
 *   <li>String values – the literals {@code "true"} and {@code "false"} (case‑insensitive)
 *       as well as {@code "1"} and {@code "0"} are recognised</li>
 *   <li>All other inputs return {@code null}</li>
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
        assertEquals(Boolean.TRUE, Converter.convertToBoolean("1"));

        // String inputs – false literals
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("false"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("FALSE"));
        assertEquals(Boolean.FALSE, Converter.convertToBoolean("0"));

        // Unrecognised strings – should return null
        assertNull("Unrecognised string should convert to null",
                Converter.convertToBoolean("maybe"));
        assertNull("Empty string should convert to null",
                Converter.convertToBoolean(""));
        assertNull("Whitespace only should convert to null",
                Converter.convertToBoolean("   "));

        // Object with a meaningful toString() that is not a recognised literal – should return null
        Object custom = new Object() {
            @Override public String toString() { return "yes"; }
        };
        assertNull("Custom object's toString() not a recognised literal should convert to null",
                Converter.convertToBoolean(custom));
    }
}
