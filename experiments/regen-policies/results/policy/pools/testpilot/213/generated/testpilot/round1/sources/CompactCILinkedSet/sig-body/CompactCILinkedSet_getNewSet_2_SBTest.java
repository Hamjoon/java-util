package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedSet;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class CompactCILinkedSet_getNewSet_2_SBTest {

    @Test
    public void testGetNewSet() throws Exception {
        // Create an instance of the class under test.
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();

        // Access the protected getNewSet() method via reflection.
        Method getNewSetMethod = CompactCILinkedSet.class.getDeclaredMethod("getNewSet");
        getNewSetMethod.setAccessible(true);

        // Invoke the method and verify that it returns null as documented.
        Object result = getNewSetMethod.invoke(set);
        assertNull("The protected getNewSet() method should return null", result);
    }
}
