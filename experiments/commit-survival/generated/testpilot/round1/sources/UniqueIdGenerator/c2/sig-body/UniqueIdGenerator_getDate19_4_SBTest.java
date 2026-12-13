package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate19(long)}.
 */
public class UniqueIdGenerator_getDate19_4_SBTest {

    @Test
    public void testGetDate19() {
        // Typical positive value
        long uniqueId = 1_234_567_890L;               // arbitrary positive id
        long expectedMillis = uniqueId / 1_000_000L; // integer division as in the method
        Date expectedDate = new Date(expectedMillis);
        Date actualDate = UniqueIdGenerator.getDate19(uniqueId);
        assertEquals("The milliseconds of the returned Date should match the calculated value",
                     expectedDate.getTime(), actualDate.getTime());

        // Zero value – should produce epoch (0 ms)
        assertEquals("Zero uniqueId should map to epoch start",
                     new Date(0L), UniqueIdGenerator.getDate19(0L));

        // Negative value – ensure the division works with sign
        long negativeId = -5_000_000L;
        long expectedNegMillis = negativeId / 1_000_000L; // yields -5
        Date expectedNegDate = new Date(expectedNegMillis);
        Date actualNegDate = UniqueIdGenerator.getDate19(negativeId);
        assertEquals("Negative uniqueId should be handled correctly",
                     expectedNegDate.getTime(), actualNegDate.getTime());
    }
}
