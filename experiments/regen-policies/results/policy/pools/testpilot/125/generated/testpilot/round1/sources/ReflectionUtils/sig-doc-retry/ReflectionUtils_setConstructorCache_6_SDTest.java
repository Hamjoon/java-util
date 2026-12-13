package com.cedarsoftware.util;

import org.junit.Test;
import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.assertSame;

/**
 * Tests for {@link ReflectionUtils#setConstructorCache(Map)}.
 *
 * The original test tried to access a private field named {@code constructorCache},
 * which no longer exists (or has been renamed) in recent versions of {@code ReflectionUtils}.
 * Instead of relying on internal implementation details, this test verifies the
 * observable behaviour: after supplying a cache map, {@link ReflectionUtils#getConstructor(Class)}
 * must return the constructor that was stored in that map.
 */
public class ReflectionUtils_setConstructorCache_6_SDTest {

    /** Simple class used for the test – it only needs a public no‑arg constructor. */
    public static class Dummy {
        public Dummy() { }
    }

    @Test
    public void testSetConstructorCache() throws Exception {
        // Arrange: create a real map containing the constructor for Dummy
        Constructor<Dummy> dummyCtor = Dummy.class.getDeclaredConstructor();
        Map<Class<?>, Constructor<?>> cache = new HashMap<>();
        cache.put(Dummy.class, dummyCtor);

        // Act: install the cache in ReflectionUtils
        ReflectionUtils.setConstructorCache(cache);

        // Assert: the constructor returned by ReflectionUtils must be the one we put in the map
        Constructor<?> result = ReflectionUtils.getConstructor(Dummy.class);
        assertSame("ReflectionUtils should return the constructor supplied via setConstructorCache",
                dummyCtor, result);
    }
}
