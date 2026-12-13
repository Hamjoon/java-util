package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;

import static org.junit.Assert.*;

public class UniqueIdGenerator_getUniqueId_1_SBDTest {

    /**
     * Verifies that {@code UniqueIdGenerator.getUniqueId()} returns a
     * monotonically‑increasing value, that the embedded server‑id is stable
     * and within the expected range (0‑99), and that the timestamp component
     * advances when the per‑millisecond sequence wraps from 999 back to 0.
     */
    @Test
    public void testGetUniqueId() {
        // generate a first id
        long first = UniqueIdGenerator.getUniqueId();

        // sanity checks on the first id
        long firstTimestamp = first / 100_000L;
        long firstSequence  = (first / 100L) % 1_000L;
        long firstServerId  = first % 100L;

        assertTrue("timestamp should be positive", firstTimestamp > 0);
        assertTrue("sequence should be in [0,999]", firstSequence >= 0 && firstSequence <= 999);
        assertTrue("serverId should be in [0,99]", firstServerId >= 0 && firstServerId <= 99);

        // generate a second id and verify monotonic increase
        long second = UniqueIdGenerator.getUniqueId();
        assertTrue("second id must be greater than first", second > first);

        long secondTimestamp = second / 100_000L;
        long secondSequence  = (second / 100L) % 1_000L;
        long secondServerId  = second % 100L;

        // server id must stay the same across calls
        assertEquals("serverId must be constant", firstServerId, secondServerId);

        // either the sequence has incremented within the same millisecond,
        // or we have crossed a millisecond boundary.
        if (firstTimestamp == secondTimestamp) {
            assertEquals("sequence should increment by 1 within same millisecond",
                    firstSequence + 1, secondSequence);
        } else {
            // timestamp advanced – sequence should have wrapped to 0
            assertEquals("when timestamp advances, sequence must start at 0", 0, secondSequence);
            assertTrue("timestamp must increase", secondTimestamp > firstTimestamp);
        }

        // now push the generator to the point where the per‑millisecond
        // sequence wraps (i.e., after 1000 ids in the same millisecond).
        // We keep generating until we observe a timestamp change caused by the wrap.
        long previous = second;
        long previousTimestamp = secondTimestamp;
        long previousSequence = secondSequence;
        boolean wrapObserved = false;

        for (int i = 0; i < 2000; i++) { // generous upper bound
            long next = UniqueIdGenerator.getUniqueId();
            long nextTimestamp = next / 100_000L;
            long nextSequence  = (next / 100L) % 1_000L;
            long nextServerId  = next % 100L;

            // server id must stay constant
            assertEquals("serverId must stay constant during loop", firstServerId, nextServerId);

            // monotonic increase overall
            assertTrue("ids must be strictly increasing", next > previous);

            if (nextTimestamp != previousTimestamp) {
                // we have crossed a millisecond boundary – this should happen
                // when the sequence counter wrapped from 999 to 0.
                assertTrue("timestamp must increase", nextTimestamp > previousTimestamp);
                assertEquals("sequence after wrap must be 0", 0, nextSequence);
                wrapObserved = true;
                break;
            } else {
                // still same millisecond – sequence should increment by 1
                long expectedSeq = (previousSequence + 1) % 1_000L;
                assertEquals("sequence should increment by 1 within same millisecond",
                        expectedSeq, nextSequence);
            }

            previous = next;
            previousTimestamp = nextTimestamp;
            previousSequence = nextSequence;
        }

        assertTrue("The sequence wrap (timestamp change) should have been observed", wrapObserved);
    }
}
