package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

public class UniqueIdGenerator_getDate_3_SBTest {

    @Test
    public void testGetDate() {
        // Typical value
        long uid = 123_456_789L;
        Date expected = new Date(uid / 100_000);
        Date actual = UniqueIdGenerator.getDate(uid);
        assertEquals("Date should be calculated as uniqueId / 100_000", expected, actual);

        // Edge case: zero
        assertEquals("Zero uniqueId should produce epoch date", new Date(0), UniqueIdGenerator.getDate(0L));

        // Edge case: exact multiple of 100_000
        long uidExact = 500_000L; // 5 milliseconds
        assertEquals("Exact multiple should produce correct milliseconds", new Date(5), UniqueIdGenerator.getDate(uidExact));
    }
}
