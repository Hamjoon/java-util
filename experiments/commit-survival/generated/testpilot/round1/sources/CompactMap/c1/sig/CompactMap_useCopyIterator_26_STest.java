package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class CompactMap_useCopyIterator_26_STest {

    // Subclass that exposes the protected useCopyIterator() method
    private static class TestCompactMap extends CompactMap<Object, Object> {
        public boolean callUseCopyIterator() {
            return super.useCopyIterator();
        }
    }

    @Test
    public void testUseCopyIterator() throws Exception {
        // Create a normal CompactMap instance
        CompactMap<Object, Object> map = new CompactMap<>();

        // Access the protected method via reflection
        Method useCopyIterMethod = CompactMap.class.getDeclaredMethod("useCopyIterator");
        useCopyIterMethod.setAccessible(true);

        // First invocation (empty map)
        boolean firstResult = (Boolean) useCopyIterMethod.invoke(map);

        // Mutate the map
        map.put("key1", "value1");
        map.put("key2", 42);
        map.remove("key1");

        // Second invocation (non‑empty map)
        boolean secondResult = (Boolean) useCopyIterMethod.invoke(map);

        // The method should be deterministic – the result must not change after normal map operations
        assertEquals("useCopyIterator should return a consistent value", firstResult, secondResult);

        // Verify that a subclass in the same package can call the protected method directly and gets the same result
        TestCompactMap subclassMap = new TestCompactMap();
        boolean subclassResult = subclassMap.callUseCopyIterator();
        assertEquals("Subclass should see the same useCopyIterator value", firstResult, subclassResult);
    }
}
