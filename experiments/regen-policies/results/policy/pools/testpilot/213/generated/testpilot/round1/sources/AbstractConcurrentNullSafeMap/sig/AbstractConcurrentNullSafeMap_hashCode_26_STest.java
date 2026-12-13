package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeHashMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class AbstractConcurrentNullSafeMap_hashCode_26_STest {

    @Test
    public void testHashCode() {
        // Create two independent maps with identical content, including null key and null value
        ConcurrentNullSafeHashMap<String, String> map1 = new ConcurrentNullSafeHashMap<>();
        map1.put("a", "1");
        map1.put(null, "nullKey");
        map1.put("b", null);

        ConcurrentNullSafeHashMap<String, String> map2 = new ConcurrentNullSafeHashMap<>();
        map2.put("a", "1");
        map2.put(null, "nullKey");
        map2.put("b", null);

        // hashCode must be consistent for the same instance
        int firstHash = map1.hashCode();
        int secondHash = map1.hashCode();
        assertEquals("hashCode should be consistent across invocations", firstHash, secondHash);

        // Two maps that are equal (same entries) must have the same hashCode
        assertThat("Equal maps must have identical hashCode", map1.hashCode(),
                Matchers.is(map2.hashCode()));

        // Changing one map must change its hashCode, breaking equality of hashCodes
        map2.put("c", "3");
        assertThat("Different maps should have different hashCodes after mutation",
                map1.hashCode(), Matchers.not(Matchers.is(map2.hashCode())));
    }
}
