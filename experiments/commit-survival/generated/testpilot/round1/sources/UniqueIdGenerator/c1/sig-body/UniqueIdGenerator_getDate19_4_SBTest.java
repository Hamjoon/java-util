package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

public class UniqueIdGenerator_getDate19_4_SBTest {

    @Test
    public void testGetDate19() {
        // Typical positive value
        long uid1 = 1_234_567_890L; // expected milliseconds = 1234
        Date expected1 = new Date(uid1 / 1_000_000);
        Date actual1 = UniqueIdGenerator.getDate19(uid1);
        assertEquals("Date for typical positive UID does not match", expected1, actual1);

        // Zero value
        long uid2 = 0L;
        Date expected2 = new Date(uid2 / 1_000_000);
        Date actual2 = UniqueIdGenerator.getDate19(uid2);
        assertEquals("Date for zero UID does not match", expected2, actual2);

        // Negative value (should still divide and produce a Date with negative epoch)
        long uid3 = -5_000_000L; // expected milliseconds = -5
        Date expected3 = new Date(uid3 / 1_000_000);
        Date actual3 = UniqueIdGenerator.getDate19(uid3);
        assertEquals("Date for negative UID does not match", expected3, actual3);
    }
}
