package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToAtomicLong_39_SBTest {

    @Test
    public void testConvertToAtomicLong() {
        // 1. Convert from Long
        Long fromLong = 123L;
        AtomicLong atomicFromLong = Converter.convertToAtomicLong(fromLong);
        assertNotNull("Conversion from Long should not be null", atomicFromLong);
        assertEquals("AtomicLong value should match Long input", 123L, atomicFromLong.get());

        // 2. Convert from Integer
        Integer fromInt = 45;
        AtomicLong atomicFromInt = Converter.convertToAtomicLong(fromInt);
        assertNotNull("Conversion from Integer should not be null", atomicFromInt);
        assertEquals("AtomicLong value should match Integer input", 45L, atomicFromInt.get());

        // 3. Convert from numeric String
        String fromString = "678";
        AtomicLong atomicFromString = Converter.convertToAtomicLong(fromString);
        assertNotNull("Conversion from String should not be null", atomicFromString);
        assertEquals("AtomicLong value should match numeric String input", 678L, atomicFromString.get());

        // 4. Convert from null
        AtomicLong atomicFromNull = Converter.convertToAtomicLong(null);
        assertNull("Conversion from null should return null", atomicFromNull);

        // 5. Convert from an existing AtomicLong (should return the same instance)
        AtomicLong original = new AtomicLong(999L);
        AtomicLong atomicFromAtomic = Converter.convertToAtomicLong(original);
        assertSame("Conversion from AtomicLong should return the same instance", original, atomicFromAtomic);
    }
}
