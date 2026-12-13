package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Map;

/**
 * Tests for {@link ZonedDateTimeConversions#toMap(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toMap_19_STest {

    @Test
    public void testToMap() {
        // Arrange – a known ZonedDateTime instance
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 15,               // year, month, day
                13, 45, 30, 123_456_789,   // hour, minute, second, nano
                ZoneId.of("America/New_York")
        );

        // Mock a Converter – the conversion of ZoneId to String is the only expected use
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.eq(zdt.getZone()), Mockito.eq(String.class)))
               .thenReturn(zdt.getZone().toString());

        // Act – invoke the method under test
        Map<String, Object> result = ZonedDateTimeConversions.toMap(zdt, converter);

        // Assert – the map contains the expected keys and values
        assertNotNull("Resulting map must not be null", result);
        assertThat(result, Matchers.hasEntry("year", 2023));
        assertThat(result, Matchers.hasEntry("month", 5));
        assertThat(result, Matchers.hasEntry("dayOfMonth", 15));
        assertThat(result, Matchers.hasEntry("hour", 13));
        assertThat(result, Matchers.hasEntry("minute", 45));
        assertThat(result, Matchers.hasEntry("second", 30));
        assertThat(result, Matchers.hasEntry("nano", 123_456_789));
        assertThat(result, Matchers.hasEntry("offset", zdt.getOffset().getId()));
        assertThat(result, Matchers.hasEntry("zone", "America/New_York"));
    }
}
