package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@code informAdditionalUsage} method of {@link TrackingMap}.
 */
public class TrackingMap_informAdditionalUsage_18_SDTest {

    @Test
    public void testInformAdditionalUsage() {
        // ----- set‑up first TrackingMap (the target) -----
        Map<String, Integer> backing1 = new HashMap<>();
        TrackingMap<String, Integer> target = new TrackingMap<>(backing1);
        // put a value but do NOT read it – therefore it should NOT be in keysRead yet
        target.put("targetKey", 100);

        // ----- set‑up second TrackingMap (the source) -----
        Map<String, Integer> backing2 = new HashMap<>();
        TrackingMap<String, Integer> source = new TrackingMap<>(backing2);
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);

        // Access a few keys on the source map – this should register them as read
        assertEquals(Integer.valueOf(1), source.get("a"));          // read “a”
        assertTrue(source.containsKey("b"));                       // read “b”
        // Do NOT touch “c” – it should stay absent from the read‑keys set

        // Verify source's internal read‑keys set before informing the target
        Set<String> sourceRead = source.getKeysRead();
        assertTrue("source should have recorded key 'a'", sourceRead.contains("a"));
        assertTrue("source should have recorded key 'b'", sourceRead.contains("b"));
        assertFalse("source should NOT have recorded key 'c'", sourceRead.contains("c"));

        // ----- invoke the method under test -----
        target.informAdditionalUsage(source);

        // Verify that the target now knows about the keys read in the source
        Set<String> targetRead = target.getKeysRead();
        assertTrue("target should now contain key 'a' from source", targetRead.contains("a"));
        assertTrue("target should now contain key 'b' from source", targetRead.contains("b"));
        // key 'c' was never read in source, so it must not appear in target
        assertFalse("target must NOT contain key 'c' (never read in source)", targetRead.contains("c"));
        // The original key put into target should still be absent because it was never read
        assertFalse("target should not contain its own untouched key", targetRead.contains("targetKey"));
    }
}
