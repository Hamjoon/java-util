package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class ConverterTest {

    /*** Null‑handling tests for primitive‑returning helpers ***/

    @Test
    public void testConvert2String_NullReturnsEmpty() {
        assertEquals("", Converter.convert2String(null));
    }

    @Test
    public void testConvertToString_NullReturnsNull() {
        assertNull(Converter.convertToString(null));
    }

    @Test
    public void testConvert2BigDecimal_NullReturnsZero() {
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(null));
    }

    @Test
    public void testConvertToBigDecimal_NullReturnsNull() {
        assertNull(Converter.convertToBigDecimal(null));
    }

    @Test
    public void testConvert2BigInteger_NullReturnsZero() {
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(null));
    }

    @Test
    public void testConvertToBigInteger_NullReturnsNull() {
        assertNull(Converter.convertToBigInteger(null));
    }

    @Test
    public void testConvert2char_NullReturnsZeroChar() {
        assertEquals('\u0000', Converter.convert2char(null));
    }

    @Test
    public void testConvert2byte_NullReturnsZero() {
        assertEquals((byte) 0, Converter.convert2byte(null));
    }

    @Test
    public void testConvert2short_NullReturnsZero() {
        assertEquals((short) 0, Converter.convert2short(null));
    }

    @Test
    public void testConvert2int_NullReturnsZero() {
        assertEquals(0, Converter.convert2int(null));
    }

    @Test
    public void testConvert2long_NullReturnsZero() {
        assertEquals(CommonValues.LONG_ZERO, Converter.convert2long(null));
    }

    @Test
    public void testConvert2float_NullReturnsZero() {
        assertEquals(CommonValues.FLOAT_ZERO, Converter.convert2float(null), 0.0f);
    }

    @Test
    public void testConvert2double_NullReturnsZero() {
        assertEquals(CommonValues.DOUBLE_ZERO, Converter.convert2double(null), 0.0);
    }

    @Test
    public void testConvert2boolean_NullReturnsFalse() {
        assertFalse(Converter.convert2boolean(null));
    }

    @Test
    public void testConvert2AtomicInteger_NullReturnsZeroAtomic() {
        AtomicInteger ai = Converter.convert2AtomicInteger(null);
        assertNotNull(ai);
        assertEquals(0, ai.get());
    }

    @Test
    public void testConvert2AtomicLong_NullReturnsZeroAtomic() {
        AtomicLong al = Converter.convert2AtomicLong(null);
        assertNotNull(al);
        assertEquals(0L, al.get());
    }

    @Test
    public void testConvert2AtomicBoolean_NullReturnsFalseAtomic() {
        AtomicBoolean ab = Converter.convert2AtomicBoolean(null);
        assertNotNull(ab);
        assertFalse(ab.get());
    }

    /*** Positive conversion tests – verify that non‑null values are passed through ***/

    @Test
    public void testConvertToString_NonNull() {
        assertEquals("123", Converter.convertToString(123));
    }

    @Test
    public void testConvertToString_FromUUID() {
        UUID uuid = UUID.randomUUID();
        String s = Converter.convertToString(uuid);
        assertEquals(uuid.toString(), s);
    }

    @Test
    public void testConvertToBigDecimal_FromString() {
        BigDecimal bd = Converter.convertToBigDecimal("12.34");
        assertEquals(new BigDecimal("12.34"), bd);
    }

    @Test
    public void testConvertToBigInteger_FromString() {
        BigInteger bi = Converter.convertToBigInteger("9876543210");
        assertEquals(new BigInteger("9876543210"), bi);
    }

    @Test
    public void testConvertToInteger_FromString() {
        Integer i = Converter.convertToInteger("42");
        assertEquals(Integer.valueOf(42), i);
    }

    @Test
    public void testConvertToLong_FromString() {
        Long l = Converter.convertToLong("1234567890123");
        assertEquals(Long.valueOf(1234567890123L), l);
    }

    @Test
    public void testConvertToBoolean_FromStringTrue() {
        Boolean b = Converter.convertToBoolean("true");
        assertTrue(b);
    }

    @Test
    public void testConvertToBoolean_FromStringFalse() {
        Boolean b = Converter.convertToBoolean("false");
        assertFalse(b);
    }

    @Test
    public void testConvertToChar_FromString() {
        Character c = Converter.convertToCharacter("Z");
        assertEquals(Character.valueOf('Z'), c);
    }

    @Test
    public void testConvertToAtomicInteger_FromString() {
        AtomicInteger ai = Converter.convertToAtomicInteger("77");
        assertEquals(77, ai.get());
    }

    @Test
    public void testConvertToAtomicLong_FromString() {
        AtomicLong al = Converter.convertToAtomicLong("123456");
        assertEquals(123456L, al.get());
    }

    @Test
    public void testConvertToAtomicBoolean_FromString() {
        AtomicBoolean ab = Converter.convertToAtomicBoolean("true");
        assertTrue(ab.get());
    }

    /*** Custom conversion registration and usage ***/

    @Test
    public void testAddCustomConversion_StringToUpperCase() {
        // Register a conversion that turns a String into its upper‑case representation.
        Convert<String> toUpper = (from, conv) -> ((String) from).toUpperCase();
        Converter.addConversion(String.class, String.class, toUpper);

        String result = Converter.convert("mixedCase", String.class);
        assertEquals("MIXEDCASE", result);
    }

    @Test
    public void testAddCustomConversion_StringToCustomObject() {
        // Simple POJO for test purposes
        class Wrapper {
            final String value;
            Wrapper(String v) { this.value = v; }
            @Override public boolean equals(Object o) {
                return (o instanceof Wrapper) && ((Wrapper) o).value.equals(this.value);
            }
        }

        Convert<Wrapper> toWrapper = (from, conv) -> new Wrapper(((String) from).trim());
        Converter.addConversion(String.class, Wrapper.class, toWrapper);

        Wrapper w = Converter.convert("  hello  ", Wrapper.class);
        assertEquals(new Wrapper("hello"), w);
    }

    /*** Exception handling – illegal arguments ***/

    @Test(expected = IllegalArgumentException.class)
    public void testConvert_NullTargetClassThrows() {
        // The underlying converter should reject a null target type.
        Converter.convert("test", null);
    }

    /*** Simple type support queries – sanity checks ***/

    @Test
    public void testIsSimpleTypeConversionSupported_KnownPair() {
        // String → Integer is a standard simple conversion.
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Integer.class));
    }

    @Test
    public void testIsSimpleTypeConversionSupported_ArrayPairReturnsFalse() {
        // Array‑to‑array conversions are *not* considered “simple”.
        assertFalse(Converter.isSimpleTypeConversionSupported(String[].class, Integer[].class));
    }

    @Test
    public void testIsConversionSupportedFor_Identity() {
        // Converting a type to itself must always be supported.
        assertTrue(Converter.isConversionSupportedFor(UUID.class, UUID.class));
    }

    @Test
    public void testIsDirectConversionSupported_KnownPair() {
        // Direct conversion check for a common pair.
        assertTrue(Converter.isDirectConversionSupported(String.class, Double.class));
    }
}
