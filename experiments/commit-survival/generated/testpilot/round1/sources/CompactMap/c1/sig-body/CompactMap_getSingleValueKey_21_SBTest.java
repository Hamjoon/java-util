package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class CompactMap_getSingleValueKey_21_SBTest {

    @Test
    public void testGetSingleValueKey() throws Exception {
        // Prepare reflection access to the protected method
        Method getSingleValueKey = CompactMap.class.getDeclaredMethod("getSingleValueKey");
        getSingleValueKey.setAccessible(true);

        // 1) Empty map – should return null
        CompactMap<String, Integer> emptyMap = new CompactMap<>();
        Object resultEmpty = getSingleValueKey.invoke(emptyMap);
        assertNull("Empty map should return null for getSingleValueKey()", resultEmpty);

        // 2) Map with a single entry – should return that key
        CompactMap<String, Integer> singleMap = new CompactMap<>();
        singleMap.put("onlyKey", 42);
        Object resultSingle = getSingleValueKey.invoke(singleMap);
        assertEquals("Map with one entry should return its key", "onlyKey", resultSingle);

        // 3) Map with multiple entries – should return null again
        CompactMap<String, Integer> multiMap = new CompactMap<>();
        multiMap.put("first", 1);
        multiMap.put("second", 2);
        Object resultMulti = getSingleValueKey.invoke(multiMap);
        assertNull("Map with more than one entry should return null for getSingleValueKey()", resultMulti);
    }
}
