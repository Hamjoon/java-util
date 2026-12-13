package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;

/**
 * Tests for {@link ZonedDateTimeConversions#toMap(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toMap_16_STest {

    @Test
    public void testToMap() {
        // Arrange – a known ZonedDateTime instance
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 15,               // year, month, day
                13, 45, 30, 123_456_789,   // hour, minute, second, nano
                ZoneId.of("America/New_York"));

        // A Converter that simply returns the supplied object unchanged.
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – invoke the method under test
        Map<String, Object> result = ZonedDateTimeConversions.toMap(zdt, mockConverter);

        // Assert – the result is a map containing the expected keys/values
        assertNotNull("Resulting map must not be null", result);
        assertTrue("Resulting map should be a CompactLinkedMap",
                result instanceof CompactLinkedMap);

        // Verify each expected entry
        assertThat(result, Matchers.hasEntry("date", (Object) zdt.toLocalDate()));
        assertThat(result, Matchers.hasEntry("time", (Object) zdt.toLocalTime()));
        assertThat(result, Matchers.hasEntry("zone", (Object) zdt.getZone().toString()));

        // Ensure no unexpected keys are present
        assertEquals("Map should contain exactly 3 entries", 3, result.size());

        // Verify that the mock converter was not invoked for primitive components
        // (the conversion implementation may or may not call it; we only care that it does not break)
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
