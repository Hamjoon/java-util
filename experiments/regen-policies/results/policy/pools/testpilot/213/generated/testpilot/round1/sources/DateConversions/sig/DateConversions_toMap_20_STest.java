package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;

/**
 * Tests for {@link DateConversions#toMap(Object, Converter)}.
 */
public class DateConversions_toMap_20_STest {

    @Test
    public void testToMap() {
        // Arrange – a known instant in UTC
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();                                   // zero all fields
        cal.set(2020, Calendar.JANUARY, 2, 3, 4, 5);   // 2020‑01‑02 03:04:05
        cal.set(Calendar.MILLISECOND, 123);            // plus 123 ms
        Date date = cal.getTime();

        // Simple identity converter – returns the supplied object unchanged
        Converter identity = new Converter() {
            @SuppressWarnings("unchecked")
            @Override
            public <T> T convert(Object from, Class<T> toClass) {
                return (T) from;
            }
        };

        // Act
        Map<String, Object> map = DateConversions.toMap(date, identity);

        // Assert – map is not null and contains the expected date components
        assertNotNull("Resulting map must not be null", map);

        int expectedMonth = cal.get(Calendar.MONTH) + 1; // DateConversions uses 1‑based months
        String expectedTZ = cal.getTimeZone().getID();

        assertThat(map, Matchers.hasEntry("year", (Object) cal.get(Calendar.YEAR)));
        assertThat(map, Matchers.hasEntry("month", (Object) expectedMonth));
        assertThat(map, Matchers.hasEntry("day", (Object) cal.get(Calendar.DAY_OF_MONTH)));
        assertThat(map, Matchers.hasEntry("hour", (Object) cal.get(Calendar.HOUR_OF_DAY)));
        assertThat(map, Matchers.hasEntry("minute", (Object) cal.get(Calendar.MINUTE)));
        assertThat(map, Matchers.hasEntry("second", (Object) cal.get(Calendar.SECOND)));
        assertThat(map, Matchers.hasEntry("millisecond", (Object) cal.get(Calendar.MILLISECOND)));
        assertThat(map, Matchers.hasEntry("timezone", (Object) expectedTZ));
    }
}
