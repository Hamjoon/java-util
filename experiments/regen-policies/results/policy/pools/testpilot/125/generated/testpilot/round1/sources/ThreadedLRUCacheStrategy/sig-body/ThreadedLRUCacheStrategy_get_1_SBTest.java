package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_get_1_SBTest {

    @Test
    public void testGet() throws Exception {
        // Create a cache strategy instance (raw types to avoid generic hassles)
        ThreadedLRUCacheStrategy strategy = new ThreadedLRUCacheStrategy();

        // -----------------------------------------------------------------
        // Prepare a real Node instance via reflection (the inner class is
        // named "Node" inside ThreadedLRUCacheStrategy)
        // -----------------------------------------------------------------
        Class<?> nodeClass = null;
        for (Class<?> c : ThreadedLRUCacheStrategy.class.getDeclaredClasses()) {
            if ("Node".equals(c.getSimpleName())) {
                nodeClass = c;
                break;
            }
        }
        assertNotNull("Node inner class not found", nodeClass);
        nodeClass.setAccessible(true);

        // Create a plain Node instance (use no‑arg constructor if present,
        // otherwise use the first available constructor)
        Object nodeInstance;
        try {
            nodeInstance = nodeClass.getDeclaredConstructor().newInstance();
        } catch (NoSuchMethodException e) {
            // fallback: use the first constructor (may require dummy args)
            Method[] constructors = nodeClass.getDeclaredMethods();
            // simpler: use the first declared constructor and pass nulls
            java.lang.reflect.Constructor<?> ctor = nodeClass.getDeclaredConstructors()[0];
            ctor.setAccessible(true);
            Class<?>[] paramTypes = ctor.getParameterTypes();
            Object[] args = new Object[paramTypes.length];
            for (int i = 0; i < args.length; i++) {
                args[i] = null;
            }
            nodeInstance = ctor.newInstance(args);
        }

        // Set the key and value fields of the node
        Object key = "testKey";
        Object expectedValue = 42;

        Field keyField = nodeClass.getDeclaredField("key");
        keyField.setAccessible(true);
        keyField.set(nodeInstance, key);

        Field valueField = nodeClass.getDeclaredField("value");
        valueField.setAccessible(true);
        valueField.set(nodeInstance, expectedValue);

        // Spy on the node so we can verify that updateTimestamp() is called
        Object spyNode = Mockito.spy(nodeInstance);

        // -----------------------------------------------------------------
        // Insert the spied node into the private cache map of the strategy
        // -----------------------------------------------------------------
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        Object cacheMap = cacheField.get(strategy); // should be a ConcurrentHashMapNullSafe

        // The cache map has a put(Object, Object) method
        Method putMethod = cacheMap.getClass().getMethod("put", Object.class, Object.class);
        putMethod.invoke(cacheMap, key, spyNode);

        // -----------------------------------------------------------------
        // 1) Verify that get returns the stored value and updates timestamp
        // -----------------------------------------------------------------
        Object actual = strategy.get(key);
        assertEquals("Returned value should match the stored value", expectedValue, actual);

        // Verify that updateTimestamp() was invoked exactly once
        Method updateTimestampMethod = nodeClass.getDeclaredMethod("updateTimestamp");
        Mockito.verify(spyNode, Mockito.times(1)).updateTimestamp();

        // -----------------------------------------------------------------
        // 2) Verify that a missing key returns null and does not touch any node
        // -----------------------------------------------------------------
        Object missing = strategy.get("non‑existent");
        assertNull("Missing key should return null", missing);
    }
}
