package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests the protected {@code getNewMap(int)} method of {@link CompactMap}.
 * The method is accessed via reflection because it is not public.
 */
public class CompactMap_getNewMap_23_STest {

    @Test
    public void testGetNewMap() throws Exception {
        // Arrange – obtain the protected method via reflection and make it accessible
        Method getNewMapMethod = CompactMap.class.getDeclaredMethod("getNewMap", int.class);
        getNewMapMethod.setAccessible(true);

        // Act – invoke the method on a fresh CompactMap instance with a non‑zero size
        @SuppressWarnings("unchecked")
        Map<String, Integer> map = (Map<String, Integer>) getNewMapMethod.invoke(new CompactMap<>(), 5);

        // Assert – the returned map should be a concrete, mutable map (HashMap) and initially empty
        assertNotNull("The map returned by getNewMap must not be null", map);
        assertThat("The map should be an instance of java.util.HashMap", map, Matchers.instanceOf(HashMap.class));
        assertTrue("The map should be empty immediately after creation", map.isEmpty());

        // Additional behaviour – verify that the map can store entries correctly
        map.put("one", 1);
        map.put("two", 2);
        assertEquals("Map size should reflect the number of inserted entries", 2, map.size());
        assertEquals("Value for key 'one' should be 1", Integer.valueOf(1), map.get("one"));
        assertEquals("Value for key 'two' should be 2", Integer.valueOf(2), map.get("two"));
    }
}
