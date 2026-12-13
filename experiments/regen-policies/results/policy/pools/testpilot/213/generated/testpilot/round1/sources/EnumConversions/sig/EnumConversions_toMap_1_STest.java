package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.EnumConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;

public class EnumConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Simple enum for the test
        enum Sample { ALPHA, BETA }

        // Mock a Converter that simply returns the supplied value unchanged
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Invoke the method under test
        Map<String, Object> result = EnumConversions.toMap(Sample.ALPHA, converter);

        // Verify the map is not null and contains the expected entries
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly three entries", 3, result.size());

        assertEquals("Enum name should be stored under key 'name'",
                     "ALPHA", result.get("name"));
        assertEquals("Enum ordinal should be stored under key 'ordinal'",
                     0, result.get("ordinal"));
        assertEquals("Declaring class name should be stored under key 'declaringClass'",
                     Sample.class.getName(), result.get("declaringClass"));
    }
}
