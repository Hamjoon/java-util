package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.concurrent.atomic.AtomicLong;

public class Converter_convertToAtomicLong_38_SBTest {

    @Test
    public void testConvertToAtomicLong() {
        // Convert from Long
        AtomicLong fromLong = Converter.convertToAtomicLong(123L);
        assertNotNull("Conversion from Long should not be null", fromLong);
        assertEquals("AtomicLong value should match Long input", 123L, fromLong.get());

        // Convert from Integer
        AtomicLong fromInt = Converter.convertToAtomicLong(Integer.valueOf(456));
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicLong value should match Integer input", 456L, fromInt.get());

        // Convert from String
        AtomicLong fromString = Converter.convertToAtomicLong("789");
        assertNotNull("Conversion from String should not be null", fromString);
        assertEquals("AtomicLong value should match numeric String input", 789L, fromString.get());

        // Convert from null (should return null)
        assertNull("Conversion from null should return null", Converter.convertToAtomicLong(null));

        // Convert from an existing AtomicLong (value should be preserved)
        AtomicLong original = new AtomicLong(321);
        AtomicLong fromAtomic = Converter.convertToAtomicLong(original);
        assertNotNull("Conversion from AtomicLong should not be null", fromAtomic);
        assertEquals("AtomicLong value should be preserved", 321L, fromAtomic.get());

        // Convert from Boolean – the current implementation treats true as 1 and false as 0
        AtomicLong fromTrue = Converter.convertToAtomicLong(Boolean.TRUE);
        assertNotNull("Conversion from Boolean.TRUE should not be null", fromTrue);
        assertEquals("AtomicLong value should be 1 for Boolean.TRUE", 1L, fromTrue.get());

        AtomicLong fromFalse = Converter.convertToAtomicLong(Boolean.FALSE);
        assertNotNull("Conversion from Boolean.FALSE should not be null", fromFalse);
        assertEquals("AtomicLong value should be 0 for Boolean.FALSE", 0L, fromFalse.get());
    }
}
