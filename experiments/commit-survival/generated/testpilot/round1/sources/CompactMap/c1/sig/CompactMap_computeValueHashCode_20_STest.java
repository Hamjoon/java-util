package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * Tests for the protected {@code computeValueHashCode(Object)} method of {@link CompactMap}.
 * The method is accessed via reflection because it is not public.
 */
public class CompactMap_computeValueHashCode_20_STest {

    @Test
    public void testComputeValueHashCode() throws Exception {
        // Create a CompactMap instance (the generic type is irrelevant for this test)
        CompactMap<Object, Object> map = new CompactMap<>();

        // Obtain the protected method via reflection
        Method computeHash = CompactMap.class.getDeclaredMethod("computeValueHashCode", Object.class);
        computeHash.setAccessible(true);

        // 1. null value should yield 0
        assertEquals("null value should produce hash 0", 0,
                (int) computeHash.invoke(map, (Object) null));

        // 2. Simple non‑array objects should delegate to their own hashCode()
        Integer intValue = 42;
        assertEquals("Integer hashCode should be delegated", intValue.hashCode(),
                (int) computeHash.invoke(map, intValue));

        String strValue = "testString";
        assertEquals("String hashCode should be delegated", strValue.hashCode(),
                (int) computeHash.invoke(map, strValue));

        // 3. Primitive array – should use Arrays.hashCode (or deepHashCode which handles primitives as well)
        int[] intArray = {1, 2, 3, 4};
        int expectedIntArrayHash = Arrays.deepHashCode(new Object[]{intArray}); // deepHashCode works for primitive arrays
        assertEquals("int[] hash should be based on its contents", expectedIntArrayHash,
                (int) computeHash.invoke(map, intArray));

        // 4. Object array – should use Arrays.deepHashCode to incorporate element hash codes
        Object[] objArray = {"a", 123, null};
        int expectedObjArrayHash = Arrays.deepHashCode(objArray);
        assertEquals("Object[] hash should be based on its contents", expectedObjArrayHash,
                (int) computeHash.invoke(map, objArray));

        // 5. Multi‑dimensional array – deepHashCode should traverse all dimensions
        int[][] multiArray = {{1, 2}, {3, 4}};
        int expectedMultiArrayHash = Arrays.deepHashCode(multiArray);
        assertEquals("Multi‑dimensional array hash should be deep", expectedMultiArrayHash,
                (int) computeHash.invoke(map, multiArray));
    }
}
