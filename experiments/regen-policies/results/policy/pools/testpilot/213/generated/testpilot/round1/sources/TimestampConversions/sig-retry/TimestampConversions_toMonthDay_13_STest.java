package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.time.MonthDay;
import java.time.LocalDate;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.Date as UtilDate;

/**
 * Tests for {@link TimestampConversions#toMonthDay(Object, Converter)}.
 */
public class TimestampConversions_toMonthDay_13_STest {

    @Test
    public void testToMonthDay() {
        // ----- 1. Conversion from java.sql.Timestamp (derived from a LocalDate) -----
        LocalDate localDate = LocalDate.of(2023, 7, 15);
        Timestamp sqlTimestamp = Timestamp.valueOf(localDate.atStartOfDay());
        MonthDay expected = MonthDay.of(7, 15);
        MonthDay resultFromTimestamp = TimestampConversions.toMonthDay(sqlTimestamp, null);
        assertThat("java.sql.Timestamp should be converted to the correct MonthDay", resultFromTimestamp, is(expected));

        // ----- 2. Conversion from java.sql.Date (which wraps a LocalDate) -----
        Date sqlDate = Date.valueOf(localDate);
        MonthDay resultFromSqlDate = TimestampConversions.toMonthDay(sqlDate, null);
        assertThat("java.sql.Date should be converted to the same MonthDay", resultFromSqlDate, is(expected));

        // ----- 3. Conversion from java.util.Date (represents an instant) -----
        UtilDate utilDate = new UtilDate(sqlTimestamp.getTime());
        MonthDay resultFromUtilDate = TimestampConversions.toMonthDay(utilDate, null);
        assertThat("java.util.Date should be converted to the same MonthDay", resultFromUtilDate, is(expected));

        // ----- 4. Delegation to a custom Converter for an unknown type -----
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        MonthDay fallbackMonthDay = MonthDay.of(1, 1);
        // When the mock is asked to convert ANY object to MonthDay, return the fallback value.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(MonthDay.class)))
               .thenReturn(fallbackMonthDay);

        Object unknownObject = new Object(); // not a type that TimestampConversions knows about
        MonthDay resultFromUnknown = TimestampConversions.toMonthDay(unknownObject, mockConverter);
        assertThat("Unknown type should be delegated to the provided Converter", resultFromUnknown, is(fallbackMonthDay));

        // Verify that the mock Converter was indeed invoked exactly once with the unknown object.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.same(unknownObject), Mockito.eq(MonthDay.class));
    }
}
