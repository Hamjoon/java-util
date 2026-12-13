package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class VoidConversionsTest {

    /* ----------------------------------------------------------------------
     *  Public method signatures extracted from VoidConversions
     * ----------------------------------------------------------------------
     *
     *  static Object   toNull(Object from, Converter converter)
     *  static Boolean  toBoolean(Object from, Converter converter)
     *  static Character toCharacter(Object from, Converter converter)
     *
     * ---------------------------------------------------------------------- */

    // ----------------------------------------------------------------------
    //  Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testToNullReturnsNull() {
        // any input should result in null
        assertNull(VoidConversions.toNull(null, null));
        assertNull(VoidConversions.toNull("any string", new Converter(new ConverterOptions())));
        assertNull(VoidConversions.toNull(12345, null));
        assertNull(VoidConversions.toNull(new Object(), new Converter(new ConverterOptions())));
    }

    @Test
    public void testToBooleanAlwaysReturnsFalse() {
        // regardless of the input, the method must always return Boolean.FALSE
        assertSame(Boolean.FALSE, VoidConversions.toBoolean(null, null));
        assertSame(Boolean.FALSE, VoidConversions.toBoolean("true", new Converter(new ConverterOptions())));
        assertSame(Boolean.FALSE, VoidConversions.toBoolean(Boolean.TRUE, null));
        assertSame(Boolean.FALSE, VoidConversions.toBoolean(0, new Converter(new ConverterOptions())));
        // also verify that the returned object is the canonical Boolean.FALSE instance
        Boolean result = VoidConversions.toBoolean(new Object(), null);
        assertTrue(result.booleanValue() == false);
        assertThat(result, sameInstance(Boolean.FALSE));
    }

    @Test
    public void testToCharacterAlwaysReturnsMinValue() {
        // regardless of the input, the method must always return Character.MIN_VALUE
        assertEquals(Character.MIN_VALUE, (char) VoidConversions.toCharacter(null, null));
        assertEquals(Character.MIN_VALUE, (char) VoidConversions.toCharacter("any", new Converter(new ConverterOptions())));
        assertEquals(Character.MIN_VALUE, (char) VoidConversions.toCharacter(123, null));
        assertEquals(Character.MIN_VALUE, (char) VoidConversions.toCharacter(new Object(), new Converter(new ConverterOptions())));
    }

    // ----------------------------------------------------------------------
    //  Edge‑case and exception‑handling tests
    // ----------------------------------------------------------------------

    @Test
    public void testToNullWithComplexObjects() {
        // Pass a complex object graph – method should still return null and never throw
        class Dummy { int x = 5; }
        Dummy dummy = new Dummy();
        assertNull(VoidConversions.toNull(dummy, null));
        assertNull(VoidConversions.toNull(dummy, new Converter(new ConverterOptions())));
    }

    @Test
    public void testToBooleanWithAllPrimitiveWrapperTypes() {
        // Verify that every primitive wrapper still yields Boolean.FALSE
        assertSame(Boolean.FALSE, VoidConversions.toBoolean(Byte.valueOf((byte)1), null));
        assertSame(Boolean.FALSE, VoidConversions.toBoolean(Short.valueOf((short)2), null));
        assertSame(Boolean.FALSE, VoidConversions.toBoolean(Integer.valueOf(3), null));
        assertSame(Boolean.FALSE, VoidConversions.toBoolean(Long.valueOf(4L), null));
        assertSame(Boolean.FALSE, VoidConversions.toBoolean(Float.valueOf(5.0f), null));
        assertSame(Boolean.FALSE, VoidConversions.toBoolean(Double.valueOf(6.0), null));
        assertSame(Boolean.FALSE, VoidConversions.toBoolean(Character.valueOf('a'), null));
    }

    @Test
    public void testToCharacterWithAllPrimitiveWrapperTypes() {
        // Verify that every primitive wrapper still yields Character.MIN_VALUE
        assertEquals(Character.MIN_VALUE, (char) VoidConversions.toCharacter(Byte.valueOf((byte)1), null));
        assertEquals(Character.MIN_VALUE, (char) VoidConversions.toCharacter(Short.valueOf((short)2), null));
        assertEquals(Character.MIN_VALUE, (char) VoidConversions.toCharacter(Integer.valueOf(3), null));
        assertEquals(Character.MIN_VALUE, (char) VoidConversions.toCharacter(Long.valueOf(4L), null));
        assertEquals(Character.MIN_VALUE, (char) VoidConversions.toCharacter(Float.valueOf(5.0f), null));
        assertEquals(Character.MIN_VALUE, (char) VoidConversions.toCharacter(Double.valueOf(6.0), null));
        assertEquals(Character.MIN_VALUE, (char) VoidConversions.toCharacter(Boolean.TRUE, null));
    }

    @Test
    public void testMethodsNeverThrowWhenConverterIsNull() {
        // Explicitly verify that a null Converter does not cause NPE
        assertNull(VoidConversions.toNull("test", null));
        assertSame(Boolean.FALSE, VoidConversions.toBoolean("test", null));
        assertEquals(Character.MIN_VALUE, (char) VoidConversions.toCharacter("test", null));
    }

    @Test
    public void testMethodsNeverThrowWhenFromIsNull() {
        // Explicitly verify that a null "from" argument does not cause NPE
        assertNull(VoidConversions.toNull(null, new Converter(new ConverterOptions())));
        assertSame(Boolean.FALSE, VoidConversions.toBoolean(null, new Converter(new ConverterOptions())));
        assertEquals(Character.MIN_VALUE, (char) VoidConversions.toCharacter(null, new Converter(new ConverterOptions())));
    }

    // ----------------------------------------------------------------------
    //  Additional sanity checks (type safety)
    // ----------------------------------------------------------------------

    @Test
    public void testReturnTypesAreExactlyAsDeclared() {
        Object nullResult = VoidConversions.toNull("anything", null);
        assertTrue(nullResult == null);

        Boolean boolResult = VoidConversions.toBoolean("anything", null);
        assertTrue(boolResult instanceof Boolean);
        assertEquals(Boolean.FALSE, boolResult);

        Character charResult = VoidConversions.toCharacter("anything", null);
        assertTrue(charResult instanceof Character);
        assertEquals(Character.valueOf(Character.MIN_VALUE), charResult);
    }
}
