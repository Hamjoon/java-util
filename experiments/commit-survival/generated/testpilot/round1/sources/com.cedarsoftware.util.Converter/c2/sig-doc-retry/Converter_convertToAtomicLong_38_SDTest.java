package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class Converter_convertToAtomicLong_38_SDTest {

    @Test
    public void testConvertToAtomicLong() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToAtomicLong(null));

        // Long input
        Long longVal = 12345L;
        AtomicLong atomicFromLong = Converter.convertToAtomicLong(longVal);
        assertNotNull("AtomicLong from Long should not be null", atomicFromLong);
        assertThat(atomicFromLong.get(), is(longVal));

        // Integer input
        Integer intVal = 6789;
        AtomicLong atomicFromInt = Converter.convertToAtomicLong(intVal);
        assertNotNull("AtomicLong from Integer should not be null", atomicFromInt);
        assertThat(atomicFromInt.get(), is(intVal.longValue()));

        // String numeric input
        String strVal = "13579";
        AtomicLong atomicFromString = Converter.convertToAtomicLong(strVal);
        assertNotNull("AtomicLong from numeric String should not be null", atomicFromString);
        assertThat(atomicFromString.get(), is(Long.parseLong(strVal)));

        // Non‑numeric String input – should throw IllegalArgumentException
        String badStr = "not-a-number";
        assertThrows("Non‑numeric String should cause IllegalArgumentException",
                IllegalArgumentException.class,
                () -> Converter.convertToAtomicLong(badStr));

        // Boolean input – should throw IllegalArgumentException (no sensible conversion)
        Boolean boolVal = Boolean.TRUE;
        assertThrows("Boolean input should cause IllegalArgumentException",
                IllegalArgumentException.class,
                () -> Converter.convertToAtomicLong(boolVal));
    }
}
