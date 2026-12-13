package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class UniqueIdGenerator_getDate_3_SBDTest {

    @Test
    public void testGetDate() {
        // Typical value
        long uniqueId = 1_234_567_890L;
        Date expected = new Date(uniqueId / 100_000);
        Date actual = UniqueIdGenerator.getDate(uniqueId);
        assertEquals("Date should be calculated by dividing uniqueId by 100_000", expected, actual);

        // Zero value
        long zeroId = 0L;
        Date expectedZero = new Date(zeroId / 100_000);
        assertEquals("Zero uniqueId should produce epoch date", expectedZero, UniqueIdGenerator.getDate(zeroId));

        // Large value (close to Long.MAX_VALUE but safe for division)
        long largeId = Long.MAX_VALUE - 1_000L;
        Date expectedLarge = new Date(largeId / 100_000);
        assertEquals("Large uniqueId should be handled correctly", expectedLarge, UniqueIdGenerator.getDate(largeId));
    }
}
