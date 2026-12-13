package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToAtomicLong_40_SBTest {

    @Test
    public void testConvertToAtomicLong() {
        // Null input should return null
        assertNull("convertToAtomicLong(null) should return null", Converter.convertToAtomicLong(null));

        // Convert from Long
        Long longVal = 123L;
        AtomicLong fromLong = Converter.convertToAtomicLong(longVal);
        assertNotNull("Result should not be null for Long input", fromLong);
        assertEquals("AtomicLong value should match Long input", longVal.longValue(), fromLong.get());

        // Convert from Integer
        Integer intVal = 456;
        AtomicLong fromInt = Converter.convertToAtomicLong(intVal);
        assertNotNull("Result should not be null for Integer input", fromInt);
        assertEquals("AtomicLong value should match Integer input", intVal.longValue(), fromInt.get());

        // Convert from numeric String
        String strVal = "789";
        AtomicLong fromString = Converter.convertToAtomicLong(strVal);
        assertNotNull("Result should not be null for numeric String input", fromString);
        assertEquals("AtomicLong value should match numeric String input", Long.parseLong(strVal), fromString.get());

        // Convert from an existing AtomicLong – should return an AtomicLong with the same value
        AtomicLong original = new AtomicLong(10L);
        AtomicLong fromAtomic = Converter.convertToAtomicLong(original);
        assertNotNull("Result should not be null for AtomicLong input", fromAtomic);
        assertEquals("When converting an AtomicLong, the value should be preserved", original.get(), fromAtomic.get());
        // If the implementation returns the same instance, this will also pass; otherwise we only require equal value.
    }
}
