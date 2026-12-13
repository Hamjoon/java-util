package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OffsetDateTimeConversions_toMap_20_SBTest {

    @Test
    public void testToMap() {
        // Arrange – a known OffsetDateTime and a mock Converter (the implementation does not use it)
        OffsetDateTime odt = OffsetDateTime.parse("2023-01-01T12:34:56+02:00");
        String expectedString = odt.toString();   // the value that the conversion should produce

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        Map<String, Object> result = OffsetDateTimeConversions.toMap(odt, mockConverter);

        // Assert – the map contains exactly one entry with the correct key and value
        assertNotNull("Result map should not be null", result);
        assertThat("Result map should contain exactly one entry", result.entrySet(), hasSize(1));
        assertTrue("Result map should contain the OFFSET_DATE_TIME key",
                result.containsKey(MapConversions.OFFSET_DATE_TIME));
        assertEquals("The value associated with the key should be the string representation of the OffsetDateTime",
                expectedString, result.get(MapConversions.OFFSET_DATE_TIME));

        // Verify – the mock converter is not used by the implementation
        Mockito.verifyNoInteractions(mockConverter);
    }
}
