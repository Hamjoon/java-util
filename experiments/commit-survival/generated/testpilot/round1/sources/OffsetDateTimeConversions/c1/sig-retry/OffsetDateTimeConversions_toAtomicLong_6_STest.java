package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toAtomicLong_6_STest {

    @Test
    public void testToAtomicLong() {
        // 1. Null input should throw NullPointerException (the current implementation does not handle null)
        assertThrows(NullPointerException.class,
                () -> OffsetDateTimeConversions.toAtomicLong(null, null));

        // 2. Numeric input should be wrapped in an AtomicLong with the same value
        Integer intValue = 12345;
        AtomicLong atomicFromInt = OffsetDateTimeConversions.toAtomicLong(intValue, null);
        assertNotNull(atomicFromInt);
        assertEquals(intValue.longValue(), atomicFromInt.get());

        // 3. OffsetDateTime input should be converted to epoch milliseconds
        OffsetDateTime odt = OffsetDateTime.of(2020, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        long expectedMillis = odt.toInstant().toEpochMilli();

        AtomicLong atomicFromOdt = OffsetDateTimeConversions.toAtomicLong(odt, null);
        assertNotNull(atomicFromOdt);
        assertEquals(expectedMillis, atomicFromOdt.get());
    }
}
