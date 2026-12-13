package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.EnumConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Map;

/**
 * Tests for {@link EnumConversions#toMap(Object, Converter)}.
 */
public class EnumConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // ----- arrange -------------------------------------------------------
        // Simple enum used for the test
        enum Color { RED, GREEN, BLUE }

        // Mock a Converter that returns the lower‑case name of any enum constant
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.<Object>any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   if (arg instanceof Enum) {
                       return ((Enum<?>) arg).name().toLowerCase();
                   }
                   return null;
               });

        // ----- act -----------------------------------------------------------
        // Convert the enum class to a map using the mocked converter
        Map<?, ?> result = EnumConversions.toMap(Color.class, mockConverter);

        // ----- assert ---------------------------------------------------------
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain one entry per enum constant", 3, result.size());

        // Verify that each enum constant maps to its lower‑case name
        assertEquals("red",   result.get(Color.RED));
        assertEquals("green", result.get(Color.GREEN));
        assertEquals("blue",  result.get(Color.BLUE));

        // Ensure the converter was invoked exactly once for each constant
        Mockito.verify(mockConverter, Mockito.times(3))
               .convert(Mockito.any(), Mockito.eq(String.class));
    }
}
