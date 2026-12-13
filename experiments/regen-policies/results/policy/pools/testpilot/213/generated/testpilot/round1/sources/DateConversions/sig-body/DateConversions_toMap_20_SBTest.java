package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DateConversions_toMap_20_SBTest {

    @Test
    public void testToMap() {
        // Arrange
        Date now = new Date();
        Converter mockConverter = Mockito.mock(Converter.class);
        // The DateConversions.toMap method ultimately calls DateConversions.toString(Object, Converter)
        // which (in the library) delegates to converter.convert(..., String.class). We stub that.
        Mockito.when(mockConverter.convert(Mockito.eq(now), Mockito.eq(String.class)))
               .thenReturn("mocked-date-string");

        // Act
        Map<String, Object> result = DateConversions.toMap(now, mockConverter);

        // Assert
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The key is defined in MapConversions.DATE
        String expectedKey = MapConversions.DATE;
        assertTrue("Map should contain the DATE key", result.containsKey(expectedKey));

        Object value = result.get(expectedKey);
        assertThat("Value for DATE key should be the string returned by the converter",
                value, is("mocked-date-string"));
    }
}
