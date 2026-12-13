package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Tests for {@link Converter#isCollectionConversionSupported(Class, Class)}.
 */
public class Converter_isCollectionConversionSupported_4_SBDTest {

    private enum Day { MON, TUE, WED }

    @Test
    public void testIsCollectionConversionSupported() {
        // The Converter class now requires a ConverterOptions instance.
        Converter converter = new Converter(new ConverterOptions());

        // 1. Array → Collection (e.g., String[] → List)
        assertTrue("Array to Collection should be supported",
                converter.isCollectionConversionSupported(String[].class, List.class));

        // 2. Collection → Array (e.g., Set → Integer[])
        assertTrue("Collection to Array should be supported",
                converter.isCollectionConversionSupported(Set.class, Integer[].class));

        // 3. Array → Array with different component types (Integer[] → String[])
        assertTrue("Array to different‑type Array should be supported",
                converter.isCollectionConversionSupported(Integer[].class, String[].class));

        // 4. Array → Array with same component type (Integer[] → Integer[])
        assertFalse("Array to same‑type Array should NOT be supported",
                converter.isCollectionConversionSupported(Integer[].class, Integer[].class));

        // 5. EnumSet → Array (EnumSet → Day[])
        assertTrue("EnumSet to Array should be supported",
                converter.isCollectionConversionSupported(EnumSet.class, Day[].class));

        // 6. EnumSet → Collection (EnumSet → List)
        assertTrue("EnumSet to Collection should be supported",
                converter.isCollectionConversionSupported(EnumSet.class, List.class));

        // 7. Source is Array, target is an Enum type (Array → EnumSet of that Enum)
        assertTrue("Array to Enum (meaning EnumSet) should be supported",
                converter.isCollectionConversionSupported(Day[].class, Day.class));

        // 8. Source is Collection, target is an Enum type (Collection → EnumSet of that Enum)
        assertTrue("Collection to Enum (meaning EnumSet) should be supported",
                converter.isCollectionConversionSupported(List.class, Day.class));

        // 9. Target is raw EnumSet.class – should throw IllegalArgumentException
        try {
            converter.isCollectionConversionSupported(String[].class, EnumSet.class);
            fail("Expected IllegalArgumentException when target is raw EnumSet.class");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // 10. Source is neither array, Collection nor EnumSet – should be false
        assertFalse("Non‑collection source should not be supported",
                converter.isCollectionConversionSupported(String.class, List.class));
    }
}
