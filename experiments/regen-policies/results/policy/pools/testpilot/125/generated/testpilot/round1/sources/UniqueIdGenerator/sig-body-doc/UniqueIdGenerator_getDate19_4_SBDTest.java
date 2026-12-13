package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.assertEquals;

public class UniqueIdGenerator_getDate19_4_SBDTest {

    @Test
    public void testGetDate19() {
        // Arrange: create a known timestamp and embed it in a 19‑digit unique id.
        long nowMillis = System.currentTimeMillis();
        // The UniqueIdGenerator#getUniqueId19() packs the timestamp in the high‑order digits,
        // multiplying by 1_000_000 and adding a sequence number. We mimic that here.
        long sequence = 42L;                     // any non‑negative sequence number
        long uniqueId = nowMillis * 1_000_000L + sequence;

        // Act: extract the date from the generated id.
        Date extracted = UniqueIdGenerator.getDate19(uniqueId);

        // Assert: the extracted date should match the original timestamp (millisecond precision).
        Date expected = new Date(nowMillis);
        assertEquals("The extracted date does not match the original timestamp", expected, extracted);
    }
}
