package com.cedarsoftware.util.convert;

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
        // The current implementation of EnumConversions.toMap returns only the enum name.
        assertEquals("Map should contain exactly one entry", 1, result.size());

        assertEquals("Enum name should be stored under key 'name'",
                     "ALPHA", result.get("name"));
    }
}
