package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ByteConversionsTest {

    /** Helper to create a simple Converter instance – the implementation does not use it. */
    private static Converter createConverter() {
        // ConverterOptions has a public no‑arg constructor according to the public API.
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------------------
       Normal/typical conversions
       ------------------------------------------------------------- */

    @Test
    public void toCharacter_convertsZeroByteToCharZero() {
        Byte b = 0;
        Character result = ByteConversions.toCharacter(b, createConverter());
        assertThat(result, is((char)0));
    }

    @Test
    public void toCharacter_convertsPositiveByteToCorrespondingChar() {
        Byte b = 65; // ASCII 'A'
        Character result = ByteConversions.toCharacter(b, createConverter());
        assertThat(result, is('A'));
    }

    @Test
    public void toCharacter_convertsByteMaxValue() {
        Byte b = Byte.MAX_VALUE; // 127
        Character result = ByteConversions.toCharacter(b, createConverter());
        assertThat(result, is((char)127));
    }

    /* -------------------------------------------------------------
       Edge cases – negative byte values (sign‑extension behavior)
       ------------------------------------------------------------- */

    @Test
    public void toCharacter_convertsNegativeOneByte() {
        Byte b = -1; // 0xFF -> char 0x00FF (255)
        Character result = ByteConversions.toCharacter(b, createConverter());
        assertThat((int) result.charValue(), is(255));
    }

    @Test
    public void toCharacter_convertsByteMinValue() {
        Byte b = Byte.MIN_VALUE; // -128 -> 0xFF80 -> 65408
        Character result = ByteConversions.toCharacter(b, createConverter());
        assertThat((int) result.charValue(), is(65408));
    }

    /* -------------------------------------------------------------
       Null and type‑mismatch handling
       ------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void toCharacter_nullFromThrowsNPE() {
        ByteConversions.toCharacter(null, createConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toCharacter_nonByteFromThrowsClassCastException() {
        Integer notAByte = Integer.valueOf(10);
        ByteConversions.toCharacter(notAByte, createConverter());
    }

    /* -------------------------------------------------------------
       Converter argument is ignored – ensure method works with null
       ------------------------------------------------------------- */

    @Test
    public void toCharacter_nullConverterIsIgnored() {
        Byte b = 42;
        // The method never dereferences the converter, so passing null is safe.
        Character result = ByteConversions.toCharacter(b, null);
        assertThat(result, is((char)42));
    }

    /* -------------------------------------------------------------
       Private constructor – ensure class cannot be instantiated
       ------------------------------------------------------------- */

    @Test(expected = IllegalAccessException.class)
    public void privateConstructor_isNotInstantiable() throws Exception {
        // Attempt to instantiate via reflection; should fail because the constructor is private.
        java.lang.reflect.Constructor<ByteConversions> ctor =
                ByteConversions.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ctor.newInstance();
    }
}
