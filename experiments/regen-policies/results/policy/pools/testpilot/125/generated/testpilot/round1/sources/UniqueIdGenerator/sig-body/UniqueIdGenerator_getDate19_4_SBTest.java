package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

public class UniqueIdGenerator_getDate19_4_SBTest {

    @Test
    public void testGetDate19() {
        // Zero value should map to epoch (0 ms)
        Date epoch = UniqueIdGenerator.getDate19(0L);
        assertEquals(0L, epoch.getTime());

        // Typical positive value
        long uid = 1_234_567_890L;               // 1,234,567,890 / 1,000,000 = 1234
        Date typical = UniqueIdGenerator.getDate19(uid);
        assertEquals(uid / 1_000_000L, typical.getTime());

        // Large positive value (still within long range after division)
        long large = Long.MAX_VALUE - 1_000_000L; // avoid overflow when dividing
        Date largeDate = UniqueIdGenerator.getDate19(large);
        assertEquals(large / 1_000_000L, largeDate.getTime());

        // Negative value (method does not guard against negativity)
        long negative = -5_000_000L;              // -5,000,000 / 1,000,000 = -5
        Date negativeDate = UniqueIdGenerator.getDate19(negative);
        assertEquals(negative / 1_000_000L, negativeDate.getTime());
    }
}
