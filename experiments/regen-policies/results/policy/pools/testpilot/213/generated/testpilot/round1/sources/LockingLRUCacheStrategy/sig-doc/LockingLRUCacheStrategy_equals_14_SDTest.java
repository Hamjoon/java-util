package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_equals_14_SDTest {

    @Test
    public void testEquals() throws Exception {
        // Create three strategies with the same max size (the exact value is not important for equals)
        LockingLRUCacheStrategy<String, String> s1 = new LockingLRUCacheStrategy<>(5);
        LockingLRUCacheStrategy<String, String> s2 = new LockingLRUCacheStrategy<>(5);
        LockingLRUCacheStrategy<String, String> s3 = new LockingLRUCacheStrategy<>(5);

        // Prepare maps that will be injected into the strategies via reflection
        ConcurrentHashMapNullSafe<String, String> map1 = new ConcurrentHashMapNullSafe<>();
        map1.put("a", "1");
        map1.put("b", "2");

        ConcurrentHashMapNullSafe<String, String> map2 = new ConcurrentHashMapNullSafe<>();
        map2.put("a", "1");
        map2.put("b", "2");

        ConcurrentHashMapNullSafe<String, String> map3 = new ConcurrentHashMapNullSafe<>();
        map3.put("a", "1");
        map3.put("c", "3");

        // Inject the maps into the private 'map' field of each strategy instance
        Field mapField = LockingLRUCacheStrategy.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(s1, map1);
        mapField.set(s2, map2);
        mapField.set(s3, map3);

        // Reflexive equality
        assertTrue("Strategy should be equal to itself", s1.equals(s1));

        // Symmetric equality with identical content
        assertTrue("Strategies with identical internal maps should be equal", s1.equals(s2));
        assertTrue("Equality should be symmetric", s2.equals(s1));

        // Inequality with different content
        assertFalse("Strategies with different internal maps should not be equal", s1.equals(s3));

        // Inequality with null
        assertFalse("Strategy should not be equal to null", s1.equals(null));

        // Inequality with an object of a different type
        assertFalse("Strategy should not be equal to an unrelated object", s1.equals("some string"));
    }
}
