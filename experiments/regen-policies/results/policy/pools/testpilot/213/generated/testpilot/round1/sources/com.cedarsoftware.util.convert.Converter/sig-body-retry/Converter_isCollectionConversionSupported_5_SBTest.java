package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class Converter_isCollectionConversionSupported_5_SBTest {

    @Test
    public void testIsCollectionConversionSupported() {
        // 1. Source not array/Collection/EnumSet -> false
        assertFalse(Converter.isCollectionConversionSupported(String.class, List.class));
        assertFalse(Converter.isCollectionConversionSupported(Integer.class, Integer[].class));

        // 2. Target is EnumSet -> IllegalArgumentException
        try {
            // source can be any class; we use String.class here
            Converter.isCollectionConversionSupported(String.class, EnumSet.class);
            fail("Expected IllegalArgumentException when target is EnumSet");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // 3. Target is an Enum type, source is array or collection -> true
        assertTrue(Converter.isCollectionConversionSupported(Thread.State[].class, Thread.State.class));
        assertTrue(Converter.isCollectionConversionSupported(ArrayList.class, Thread.State.class));

        // 4. Source is EnumSet, target is array or collection -> true
        EnumSet<Thread.State> enumSet = EnumSet.of(Thread.State.NEW);
        assertTrue(Converter.isCollectionConversionSupported(enumSet.getClass(), Thread.State[].class));
        assertTrue(Converter.isCollectionConversionSupported(enumSet.getClass(), List.class));

        // 5. Source is generic Collection, target is array or collection -> true
        assertTrue(Converter.isCollectionConversionSupported(ArrayList.class, String[].class));
        assertTrue(Converter.isCollectionConversionSupported(HashSet.class, List.class));

        // 6. Source is array, target is collection -> true
        assertTrue(Converter.isCollectionConversionSupported(String[].class, List.class));

        // 7. Source is array, target is array with same component type -> false (no conversion needed)
        assertFalse(Converter.isCollectionConversionSupported(Integer[].class, Integer[].class));

        // 8. Source is array, target is array with different component type -> true
        assertTrue(Converter.isCollectionConversionSupported(Integer[].class, String[].class));

        // 9. Source is array, target is collection -> true (already covered in #6 but repeat with different types)
        assertTrue(Converter.isCollectionConversionSupported(Double[].class, Set.class));

        // 10. Source is EnumSet, target is non‑array non‑collection (e.g., String) -> false
        assertFalse(Converter.isCollectionConversionSupported(enumSet.getClass(), String.class));
    }
}
