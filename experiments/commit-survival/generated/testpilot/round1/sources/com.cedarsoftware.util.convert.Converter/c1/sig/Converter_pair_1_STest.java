package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class Converter_pair_1_STest {

    @Test
    public void testPair() {
        // primitive types should be converted to their wrapper equivalents
        Map.Entry<Class<?>, Class<?>> entry = Converter.pair(int.class, double.class);
        assertEquals(Integer.class, entry.getKey());
        assertEquals(Double.class, entry.getValue());

        // wrapper types should be left unchanged
        entry = Converter.pair(Long.class, Boolean.class);
        assertEquals(Long.class, entry.getKey());
        assertEquals(Boolean.class, entry.getValue());

        // null source should default to Object.class, target unchanged
        entry = Converter.pair(null, String.class);
        assertEquals(Object.class, entry.getKey());
        assertEquals(String.class, entry.getValue());

        // null target should default to Object.class, source unchanged (after primitive conversion)
        entry = Converter.pair(char.class, null);
        assertEquals(Character.class, entry.getKey());
        assertEquals(Object.class, entry.getValue());

        // both null should default both to Object.class
        entry = Converter.pair(null, null);
        assertEquals(Object.class, entry.getKey());
        assertEquals(Object.class, entry.getValue());
    }
}
