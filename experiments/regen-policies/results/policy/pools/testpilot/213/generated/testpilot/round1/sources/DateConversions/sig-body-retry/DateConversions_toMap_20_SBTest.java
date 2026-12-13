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
        // The mock is kept to preserve the original test structure,
        // but the implementation of DateConversions.toMap does not use it.
        Converter mockConverter = Mockito.mock(Converter.class);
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
        // DateConversions.toMap uses the default string conversion, not the supplied converter.
        // Therefore we compare against the value produced by DateConversions.toString(date).
        String expectedValue = DateConversions.toString(now);
        assertThat("Value for DATE key should be the default string representation of the date",
                value, is(expectedValue));
    }
}
