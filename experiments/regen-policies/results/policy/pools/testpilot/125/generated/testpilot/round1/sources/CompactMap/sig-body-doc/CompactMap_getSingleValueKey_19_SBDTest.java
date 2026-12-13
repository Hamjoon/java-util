package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class CompactMap_getSingleValueKey_19_SBDTest {

    @Test
    public void testGetSingleValueKey() throws Exception {
        // Create a plain CompactMap instance (using raw types to avoid generic complications)
        CompactMap map = new CompactMap();

        // Access the protected getSingleValueKey() method via reflection
        Method getSingleValueKeyMethod = CompactMap.class.getDeclaredMethod("getSingleValueKey");
        getSingleValueKeyMethod.setAccessible(true);

        // Invoke the method on the map instance
        Object result = getSingleValueKeyMethod.invoke(map);

        // The default implementation should return the constant "id"
        assertEquals("id", result);
    }
}
