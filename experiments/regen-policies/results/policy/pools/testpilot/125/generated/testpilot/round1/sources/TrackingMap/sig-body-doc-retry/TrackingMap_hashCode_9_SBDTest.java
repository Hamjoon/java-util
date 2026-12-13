package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link TrackingMap#hashCode()}.
 */
public class TrackingMap_hashCode_9_SBDTest {

    @Test
    public void testHashCode() {
        // Create two TrackingMap instances with identical content (different insertion order)
        TrackingMap<String, Integer> map1 = new TrackingMap<String, Integer>();
        TrackingMap<String, Integer> map2 = new TrackingMap<String, Integer>();

        map1.put("a", 1);
        map1.put("b", 2);

        map2.put("b", 2);
        map2.put("a", 1);

        // The hash codes must be equal because the underlying maps are equal
        assertEquals("Hash codes of equal TrackingMaps should match", map1.hashCode(), map2.hashCode());

        // Compare with a regular HashMap that has the same entries
        Map<String, Integer> reference = new HashMap<>();
        reference.put("a", 1);
        reference.put("b", 2);
        assertEquals("TrackingMap hashCode should delegate to internal map", reference.hashCode(), map1.hashCode());

        // Changing the map must change its hash code
        int oldHash = map1.hashCode();
        map1.put("c", 3);
        assertNotEquals("Hash code should change after mutation", oldHash, map1.hashCode());

        // After reverting the change, hash code should be back to the original value
        map1.remove("c");
        assertEquals("Hash code should revert after undoing the mutation", reference.hashCode(), map1.hashCode());
    }
}
