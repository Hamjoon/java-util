package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId19()}.
 *
 * The test manipulates the internal static state of {@code UniqueIdGenerator}
 * via reflection to make the behavior deterministic:
 * <ul>
 *   <li>Sets a known {@code serverId} (42) so the low‑order digits are predictable.</li>
 *   <li>Resets the counters {@code lastTimeMillis19}, {@code count2} and {@code lastGeneratedId19}.</li>
 *   <li>Verifies monotonic increase and that the low‑order part always equals the server id.</li>
 *   <li>Simulates the situation where {@code count2} reaches its limit (9 999) and ensures the
 *       generator waits for the next millisecond, resets the counter and continues producing larger ids.</li>
 * </ul>
 */
public class UniqueIdGenerator_getUniqueId19_2_SBTest {

    @Test
    public void testGetUniqueId19() throws Exception {
        Class<?> clazz = UniqueIdGenerator.class;

        // -----------------------------------------------------------------
        // 1. Initialise internal static fields to a known state
        // -----------------------------------------------------------------
        // serverId is declared as "static final int".  We need to strip the FINAL
        // modifier before we can change its value via reflection.
        Field serverIdField = clazz.getDeclaredField("serverId");
        serverIdField.setAccessible(true);
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(serverIdField, serverIdField.getModifiers() & ~Modifier.FINAL);
        serverIdField.setInt(null, 42);               // a small value < 100

        Field lastTimeField = clazz.getDeclaredField("lastTimeMillis19");
        lastTimeField.setAccessible(true);
        long now = System.currentTimeMillis();
        lastTimeField.setLong(null, now);               // start from "now"

        Field countField = clazz.getDeclaredField("count2");
        countField.setAccessible(true);
        countField.setInt(null, 0);                     // reset counter

        Field lastGeneratedField = clazz.getDeclaredField("lastGeneratedId19");
        lastGeneratedField.setAccessible(true);
        lastGeneratedField.setLong(null, 0L);           // no previous id

        // -----------------------------------------------------------------
        // 2. Basic monotonicity & server‑id embedding
        // -----------------------------------------------------------------
        long id1 = UniqueIdGenerator.getUniqueId19();
        long id2 = UniqueIdGenerator.getUniqueId19();

        assertTrue("Second id should be greater than first", id2 > id1);
        assertEquals("Low‑order part must equal serverId (42)", 42L, id1 % 100);
        assertEquals("Low‑order part must equal serverId (42)", 42L, id2 % 100);

        // When both calls happen inside the same millisecond the difference is exactly 100.
        // If the clock ticked between calls the difference will be larger, but never smaller.
        long diff = id2 - id1;
        assertTrue("Difference between successive ids must be at least 100", diff >= 100);

        // -----------------------------------------------------------------
        // 3. Simulate the count‑overflow path (count2 reaches 10 000)
        // -----------------------------------------------------------------
        // Force count2 to 9 999 and keep the timestamp unchanged.
        countField.setInt(null, 9_999);
        lastTimeField.setLong(null, System.currentTimeMillis());

        long idAfterOverflow = UniqueIdGenerator.getUniqueId19(); // should trigger waitForNextMillis

        // After the overflow the internal counter must have been reset to 0.
        int countAfter = countField.getInt(null);
        assertEquals("Counter should reset to 0 after reaching its limit", 0, countAfter);

        // The timestamp component (high part) must have advanced to the next millisecond.
        long timestampPartPrev = id2 / 1_000_000;
        long timestampPartNow = idAfterOverflow / 1_000_000;
        assertTrue("Timestamp part must advance after overflow", timestampPartNow > timestampPartPrev);

        // Server id must still be present in the low‑order digits.
        assertEquals("Low‑order part must still equal serverId (42) after overflow",
                     42L, idAfterOverflow % 100);
    }
}
