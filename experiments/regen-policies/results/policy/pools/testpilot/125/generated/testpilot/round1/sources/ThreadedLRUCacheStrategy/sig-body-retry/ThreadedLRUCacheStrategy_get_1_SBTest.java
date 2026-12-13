package com.cedarsoftware.util.cache;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_get_1_SBTest {

    @Test
    public void testGet() throws Exception {
        // -----------------------------------------------------------------
        // 1️⃣  Create a strategy instance.
        //    The constructor requires two int arguments (capacity, concurrency).
        // -----------------------------------------------------------------
        ThreadedLRUCacheStrategy strategy = new ThreadedLRUCacheStrategy(16, 4);

        // -----------------------------------------------------------------
        // 2️⃣  Locate the inner Node class inside ThreadedLRUCacheStrategy.
        // -----------------------------------------------------------------
        Class<?> nodeClass = null;
        for (Class<?> c : ThreadedLRUCacheStrategy.class.getDeclaredClasses()) {
            if ("Node".equals(c.getSimpleName())) {
                nodeClass = c;
                break;
            }
        }
        assertNotNull("Node inner class not found", nodeClass);

        // -----------------------------------------------------------------
        // 3️⃣  Instantiate a Node (use the first constructor and pass nulls).
        // -----------------------------------------------------------------
        Constructor<?> ctor = nodeClass.getDeclaredConstructors()[0];
        ctor.setAccessible(true);
        Object[] ctorArgs = new Object[ctor.getParameterCount()]; // all nulls
        Object nodeInstance = ctor.newInstance(ctorArgs);

        // -----------------------------------------------------------------
        // 4️⃣  Populate the key and value fields of the node.
        // -----------------------------------------------------------------
        Object key = "testKey";
        Object expectedValue = 42;

        Field keyField = nodeClass.getDeclaredField("key");
        keyField.setAccessible(true);
        keyField.set(nodeInstance, key);

        Field valueField = nodeClass.getDeclaredField("value");
        valueField.setAccessible(true);
        valueField.set(nodeInstance, expectedValue);

        // -----------------------------------------------------------------
        // 5️⃣  Remember the original timestamp (if the field exists) so we can
        //    verify that it is updated by get().
        // -----------------------------------------------------------------
        Field timestampField = null;
        try {
            timestampField = nodeClass.getDeclaredField("timestamp");
            timestampField.setAccessible(true);
        } catch (NoSuchFieldException ignored) {
            // some implementations may use a different name; we simply skip the check
        }
        long beforeTs = timestampField != null ? (Long) timestampField.get(nodeInstance) : -1L;

        // -----------------------------------------------------------------
        // 6️⃣  Spy on the node so we can later verify interactions.
        // -----------------------------------------------------------------
        Object spyNode = Mockito.spy(nodeInstance);

        // -----------------------------------------------------------------
        // 7️⃣  Insert the spied node into the private cache map of the strategy.
        // -----------------------------------------------------------------
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        Object cacheMap = cacheField.get(strategy); // usually a ConcurrentHashMapNullSafe
        Method putMethod = cacheMap.getClass().getMethod("put", Object.class, Object.class);
        putMethod.invoke(cacheMap, key, spyNode);

        // -----------------------------------------------------------------
        // 8️⃣  Verify that get returns the stored value.
        // -----------------------------------------------------------------
        Object actual = strategy.get(key);
        assertEquals("Returned value should match the stored value", expectedValue, actual);

        // -----------------------------------------------------------------
        // 9️⃣  Verify that the node's timestamp was updated (if the field exists).
        // -----------------------------------------------------------------
        if (timestampField != null) {
            long afterTs = (Long) timestampField.get(spyNode);
            assertTrue("Timestamp should be updated after get()", afterTs > beforeTs);
        }

        // -----------------------------------------------------------------
        // 🔟  Verify that a missing key returns null.
        // -----------------------------------------------------------------
        Object missing = strategy.get("non-existent");
        assertNull("Missing key should return null", missing);
    }
}
