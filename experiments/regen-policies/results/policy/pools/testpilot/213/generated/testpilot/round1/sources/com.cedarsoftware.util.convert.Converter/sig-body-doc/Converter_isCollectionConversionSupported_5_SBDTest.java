package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class Converter_isCollectionConversionSupported_5_SBDTest {

    private enum Day { MON, TUE }

    @Test
    public void testIsCollectionConversionSupported() {
        // 1. Array -> Collection
        assertTrue(Converter.isCollectionConversionSupported(int[].class, List.class));

        // 2. Collection -> Array
        assertTrue(Converter.isCollectionConversionSupported(ArrayList.class, int[].class));

        // 3. Array -> Same‑type Array (no conversion needed)
        assertFalse(Converter.isCollectionConversionSupported(int[].class, int[].class));

        // 4. Array -> Different component array
        assertTrue(Converter.isCollectionConversionSupported(int[].class, String[].class));

        // 5. EnumSet -> Collection
        assertTrue(Converter.isCollectionConversionSupported(EnumSet.noneOf(Day.class).getClass(), Set.class));

        // 6. EnumSet -> Array
        assertTrue(Converter.isCollectionConversionSupported(EnumSet.noneOf(Day.class).getClass(), Day[].class));

        // 7. Collection -> Collection
        assertTrue(Converter.isCollectionConversionSupported(HashSet.class, List.class));

        // 8. Collection -> Non‑collection target
        assertFalse(Converter.isCollectionConversionSupported(ArrayList.class, String.class));

        // 9. Non‑collection source -> Collection
        assertFalse(Converter.isCollectionConversionSupported(String.class, List.class));

        // 10. Target is raw EnumSet – should throw IllegalArgumentException
        try {
            Converter.isCollectionConversionSupported(int[].class, EnumSet.class);
            fail("Expected IllegalArgumentException when target is raw EnumSet");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // 11. Array -> Enum (treated as EnumSet conversion)
        assertTrue(Converter.isCollectionConversionSupported(int[].class, Day.class));

        // 12. Collection -> Enum (treated as EnumSet conversion)
        assertTrue(Converter.isCollectionConversionSupported(LinkedList.class, Day.class));
    }
}
