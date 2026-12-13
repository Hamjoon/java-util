package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_plus_17_SBTest {

    @Test
    public void testPlus() {
        CompactMap<String, Integer> map = new CompactMap<>();
        Object rightOperand = new CompactMap<>(); // any object; the method always throws

        try {
            map.plus(rightOperand);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            assertEquals("Unsupported operation [plus] or [+] between Maps.  Use putAll() instead.", e.getMessage());
        }
    }
}
