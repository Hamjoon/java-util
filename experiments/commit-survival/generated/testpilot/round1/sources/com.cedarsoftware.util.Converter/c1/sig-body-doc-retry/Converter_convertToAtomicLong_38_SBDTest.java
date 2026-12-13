package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class Converter_convertToAtomicLong_38_SBDTest {

    @Test
    public void testConvertToAtomicLong_NullInput() {
        // null input should return null
        assertNull("Null input must return null", Converter.convertToAtomicLong(null));
    }

    @Test
    public void testConvertToAtomicLong_FromLong() {
        // Long input should be converted preserving the value
        AtomicLong fromLong = Converter.convertToAtomicLong(123L);
        assertNotNull("Conversion from Long should not be null", fromLong);
        assertEquals("AtomicLong value should match Long input", 123L, fromLong.get());
    }

    @Test
    public void testConvertToAtomicLong_FromInteger() {
        // Integer input should be converted preserving the value
        AtomicLong fromInt = Converter.convertToAtomicLong(42);
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicLong value should match Integer input", 42L, fromInt.get());
    }

    @Test
    public void testConvertToAtomicLong_FromNumericString() {
        // String numeric input should be parsed and converted
        AtomicLong fromString = Converter.convertToAtomicLong("9876543210");
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals("AtomicLong value should match parsed String input", 9876543210L, fromString.get());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertToAtomicLong_FromNonNumericString_ShouldThrow() {
        // Non‑numeric String should cause an IllegalArgumentException
        Converter.convertToAtomicLong("not-a-number");
    }
}
