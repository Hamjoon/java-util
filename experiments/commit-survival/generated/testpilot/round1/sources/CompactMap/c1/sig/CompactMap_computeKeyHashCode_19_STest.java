package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class CompactMap_computeKeyHashCode_19_STest {

    // Simple key class with a controllable hashCode
    private static class TestKey {
        private final int hash;

        TestKey(int hash) {
            this.hash = hash;
        }

        @Override
        public int hashCode() {
            return hash;
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof TestKey && ((TestKey) obj).hash == this.hash;
        }
    }

    @Test
    public void testComputeKeyHashCode() throws Exception {
        // Create a CompactMap instance (the generic types are irrelevant for this test)
        CompactMap<Object, Object> map = new CompactMap<>();

        // Obtain the protected method via reflection
        Method computeKeyHashCode = CompactMap.class.getDeclaredMethod("computeKeyHashCode", Object.class);
        computeKeyHashCode.setAccessible(true);

        // 1. Null key should produce a hash of 0
        int nullHash = (int) computeKeyHashCode.invoke(map, (Object) null);
        assertEquals("Hash for null key should be 0", 0, nullHash);

        // 2. Keys with the same logical value (and thus same hashCode) must yield identical results
        TestKey keyA1 = new TestKey(12345);
        TestKey keyA2 = new TestKey(12345);
        int hashA1 = (int) computeKeyHashCode.invoke(map, keyA1);
        int hashA2 = (int) computeKeyHashCode.invoke(map, keyA2);
        assertEquals("Equal keys must produce the same hash", hashA1, hashA2);

        // 3. Different keys (different hashCode) should normally produce different results
        //    (while a hash collision is theoretically possible, the chosen values make a collision extremely unlikely)
        TestKey keyB = new TestKey(54321);
        int hashB = (int) computeKeyHashCode.invoke(map, keyB);
        assertNotEquals("Different keys should produce different hashes", hashA1, hashB);

        // 4. A key whose hashCode is 0 should still result in 0 after the internal mixing (most implementations preserve 0)
        TestKey keyZero = new TestKey(0);
        int hashZero = (int) computeKeyHashCode.invoke(map, keyZero);
        assertEquals("Hash for a key with hashCode 0 should be 0", 0, hashZero);
    }
}
