package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_computeValueHashCode_19_STest {

    @Test
    public void testComputeValueHashCode() {
        // CompactMap is a concrete class; we can instantiate it directly.
        CompactMap<Object, Object> map = new CompactMap<>();

        // 1. Null value should yield 0
        assertEquals("Null value should produce hash code 0", 0, map.computeValueHashCode(null));

        // 2. Simple non‑array objects should delegate to their own hashCode()
        Integer intVal = 42;
        assertEquals("Integer hash code should match Integer.hashCode()", intVal.hashCode(),
                map.computeValueHashCode(intVal));

        String strVal = "testString";
        assertEquals("String hash code should match String.hashCode()", strVal.hashCode(),
                map.computeValueHashCode(strVal));

        // 3. Primitive arrays – CompactMap currently falls back to the array's
        //    identity hashCode (i.e., Object.hashCode()), not Arrays.hashCode().
        int[] intArray = {1, 2, 3};
        int expectedIntArrayHash = intArray.hashCode(); // identity hash
        assertEquals("int[] hash code should match its identity hashCode()", expectedIntArrayHash,
                map.computeValueHashCode(intArray));

        // 4. Object arrays – also use the array's identity hashCode.
        Object[] objArray = {"a", "b", new int[]{4, 5}};
        int expectedObjArrayHash = objArray.hashCode(); // identity hash
        assertEquals("Object[] hash code should match its identity hashCode()", expectedObjArrayHash,
                map.computeValueHashCode(objArray));

        // 5. Multi‑dimensional primitive array – again identity hashCode.
        int[][] multiArray = {{1, 2}, {3, 4}};
        int expectedMultiArrayHash = multiArray.hashCode(); // identity hash
        assertEquals("Multi‑dimensional array hash should match its identity hashCode()", expectedMultiArrayHash,
                map.computeValueHashCode(multiArray));
    }
}
