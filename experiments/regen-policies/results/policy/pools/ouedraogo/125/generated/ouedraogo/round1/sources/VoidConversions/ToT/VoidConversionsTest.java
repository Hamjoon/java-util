package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.VoidConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class VoidConversionsTest {

    /** Helper to create a non‑null Converter instance. */
    private static Converter createConverter() {
        // ConverterOptions has a public no‑arg constructor in the library.
        // Using the default options is sufficient for these tests because
        // VoidConversions does not actually consult the Converter.
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    /* -------------------------------------------------------------
     * toNull() tests
     * ------------------------------------------------------------- */

    @Test
    public void toNullReturnsNull_ForVariousInputs() {
        Converter conv = createConverter();

        // typical non‑null source values
        assertNull(VoidConversions.toNull("string", conv));
        assertNull(VoidConversions.toNull(123, conv));
        assertNull(VoidConversions.toNull(new Object(), conv));

        // null source value
        assertNull(VoidConversions.toNull(null, conv));

        // also verify that a null Converter does not cause a NPE
        assertNull(VoidConversions.toNull("anything", null));
    }

    /* -------------------------------------------------------------
     * toBoolean() tests
     * ------------------------------------------------------------- */

    @Test
    public void toBooleanAlwaysReturnsFalse() {
        Converter conv = createConverter();

        // a selection of different source objects
        assertSame(Boolean.FALSE, VoidConversions.toBoolean("true", conv));
        assertSame(Boolean.FALSE, VoidConversions.toBoolean(Boolean.TRUE, conv));
        assertSame(Boolean.FALSE, VoidConversions.toBoolean(1, conv));
        assertSame(Boolean.FALSE, VoidConversions.toBoolean(null, conv));

        // also with a null Converter
        assertSame(Boolean.FALSE, VoidConversions.toBoolean("anything", null));
    }

    @Test
    public void toBooleanReturnsDistinctInstanceFromTrue() {
        // Ensure the method never returns Boolean.TRUE under any circumstance.
        Converter conv = createConverter();
        assertNotEquals(Boolean.TRUE, VoidConversions.toBoolean("true", conv));
        assertNotEquals(Boolean.TRUE, VoidConversions.toBoolean(null, conv));
    }

    /* -------------------------------------------------------------
     * toCharacter() tests
     * ------------------------------------------------------------- */

    @Test
    public void toCharacterAlwaysReturnsMinValue() {
        Converter conv = createConverter();

        assertEquals(Character.MIN_VALUE, (char) VoidConversions.toCharacter("a", conv));
        assertEquals(Character.MIN_VALUE, (char) VoidConversions.toCharacter(123, conv));
        assertEquals(Character.MIN_VALUE, (char) VoidConversions.toCharacter(null, conv));

        // null Converter should also be safe
        assertEquals(Character.MIN_VALUE, (char) VoidConversions.toCharacter("anything", null));
    }

    @Test
    public void toCharacterIsNotAffectedByInputRange() {
        // Even when the source is a character that is the max value,
        // the conversion still yields MIN_VALUE.
        Converter conv = createConverter();
        assertEquals(Character.MIN_VALUE, (char) VoidConversions.toCharacter(Character.MAX_VALUE, conv));
    }
}
