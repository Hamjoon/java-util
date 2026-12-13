package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class Converter_isCollectionConversionSupported_4_SBTest {

    @Test
    public void testIsCollectionConversionSupported() {
        // The Converter now requires a ConverterOptions instance.
        Converter converter = new Converter(new ConverterOptions());

        // 1. Source not array/collection/EnumSet → false
        assertFalse(converter.isCollectionConversionSupported(String.class, Integer.class));

        // 2. Target is EnumSet → IllegalArgumentException
        try {
            // source can be any non‑collection type; we use String.class here.
            converter.isCollectionConversionSupported(String.class, EnumSet.class);
            fail("Expected IllegalArgumentException for EnumSet target");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // 3. Target is an Enum, source is array → true
        assertTrue(converter.isCollectionConversionSupported(Thread.State[].class, Thread.State.class));

        // 4. Target is an Enum, source is collection → true
        assertTrue(converter.isCollectionConversionSupported(ArrayList.class, Thread.State.class));

        // 5. Source is EnumSet, target is array → true
        assertTrue(converter.isCollectionConversionSupported(EnumSet.class, Thread.State[].class));

        // 6. Source is EnumSet, target is collection → true
        assertTrue(converter.isCollectionConversionSupported(EnumSet.class, List.class));

        // 7. Source is generic Collection, target is array → true
        assertTrue(converter.isCollectionConversionSupported(LinkedList.class, Integer[].class));

        // 8. Source is generic Collection, target is collection → true
        assertTrue(converter.isCollectionConversionSupported(HashSet.class, Set.class));

        // 9. Source is array, target is collection → true
        assertTrue(converter.isCollectionConversionSupported(String[].class, Collection.class));

        // 10. Source is array, target is array with same component type → false
        assertFalse(converter.isCollectionConversionSupported(Integer[].class, Integer[].class));

        // 11. Source is array, target is array with different component type → true
        assertTrue(converter.isCollectionConversionSupported(Integer[].class, String[].class));
    }
}
