package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.Arrays;

import static org.junit.Assert.*;

public class CompactMap_computeValueHashCode_20_STest {

    @Test
    public void testComputeValueHashCode() throws Exception {
        // Create a CompactMap instance (raw types are fine for this test)
        CompactMap map = new CompactMap();

        // Obtain the protected method via reflection
        Method computeValueHashCode = CompactMap.class.getDeclaredMethod("computeValueHashCode", Object.class);
        computeValueHashCode.setAccessible(true);

        // 1. null value should yield 0
        assertEquals(0, computeValueHashCode.invoke(map, (Object) null));

        // 2. Simple non‑array object – hashCode should be delegated directly
        Integer intVal = 42;
        assertEquals(intVal.hashCode(), computeValueHashCode.invoke(map, intVal));

        String strVal = "JUnitTest";
        assertEquals(strVal.hashCode(), computeValueHashCode.invoke(map, strVal));

        // 3. Primitive array – should use java.util.Arrays.hashCode(...)
        int[] intArray = {1, 2, 3, 4};
        int expectedIntArrayHash = Arrays.hashCode(intArray);
        assertEquals(expectedIntArrayHash, computeValueHashCode.invoke(map, intArray));

        byte[] byteArray = {5, 6, 7};
        int expectedByteArrayHash = Arrays.hashCode(byteArray);
        assertEquals(expectedByteArrayHash, computeValueHashCode.invoke(map, byteArray));

        // 4. Object array – should use java.util.Arrays.deepHashCode(...)
        Object[] objArray = {"a", null, 123, new int[]{9, 8}};
        int expectedObjArrayHash = Arrays.deepHashCode(objArray);
        assertEquals(expectedObjArrayHash, computeValueHashCode.invoke(map, objArray));

        // 5. Multi‑dimensional primitive array – CompactMap uses Arrays.hashCode for any array,
        //    which for a multi‑dimensional primitive array falls back to the shallow hash code.
        int[][] multiIntArray = {{1, 2}, {3, 4}};
        int expectedMultiIntArrayHash = Arrays.hashCode(multiIntArray);
        assertEquals(expectedMultiIntArrayHash, computeValueHashCode.invoke(map, multiIntArray));
    }
}
