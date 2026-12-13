package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.time.MonthDay;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link MonthDayConversions}.
 *
 * The tests cover:
 * <ul>
 *   <li>Typical conversion of a {@link MonthDay} (e.g., February 29)</li>
 *   <li>Edge conversion – the last day of the year (December 31)</li>
 *   <li>Verification that the returned map is a {@link CompactMap} and preserves insertion order</li>
 *   <li>Null source object – expected {@link NullPointerException}</li>
 *   <li>Wrong source type – expected {@link ClassCastException}</li>
 * </ul>
 *
 * The {@link Converter} argument is not used by {@code MonthDayConversions.toMap},
 * therefore a {@code null} reference is sufficient for all tests.
 */
public class MonthDayConversionsTest {

    /** Helper that invokes the conversion method with a {@code null} converter. */
    private static Map<String, Object> convert(MonthDay monthDay) {
        // The method signature requires an Object, so we pass the MonthDay directly.
        // The Converter argument is ignored, so we pass null.
        return MonthDayConversions.toMap(monthDay, null);
    }

    @Test
    public void typicalMonthDay_isConvertedToMap() {
        MonthDay md = MonthDay.of(2, 29); // Leap‑day
        Map<String, Object> result = convert(md);

        // Basic contract checks
        assertThat(result, is(notNullValue()));
        assertThat(result, is(instanceOf(CompactMap.class)));
        assertThat(result.size(), is(2));
        assertThat(result, hasEntry("day", 29));
        assertThat(result, hasEntry("month", 2));

        // Verify insertion order – "day" first, then "month"
        Iterator<Entry<String, Object>> it = result.entrySet().iterator();
        assertTrue("Map must contain at least one entry", it.hasNext());
        Entry<String, Object> first = it.next();
        assertThat(first.getKey(), is("day"));
        assertThat(first.getValue(), is(29));

        assertTrue("Map must contain a second entry", it.hasNext());
        Entry<String, Object> second = it.next();
        assertThat(second.getKey(), is("month"));
        assertThat(second.getValue(), is(2));

        assertFalse("No more entries expected", it.hasNext());
    }

    @Test
    public void edgeMonthDayDecember31_isConvertedCorrectly() {
        MonthDay md = MonthDay.of(12, 31);
        Map<String, Object> result = convert(md);

        assertThat(result, hasEntry("day", 31));
        assertThat(result, hasEntry("month", 12));
        assertThat(result.size(), is(2));
    }

    @Test
    public void returnedMap_isMutable() {
        MonthDay md = MonthDay.of(5, 15);
        Map<String, Object> result = convert(md);

        // The map should allow additional entries (CompactMap implements java.util.Map)
        result.put("extra", "value");
        assertThat(result, hasEntry("extra", "value"));
        assertThat(result.size(), is(3));
    }

    @Test(expected = NullPointerException.class)
    public void nullSource_throwsNullPointerException() {
        // The method casts the argument to MonthDay and then dereferences it,
        // so a NullPointerException is the expected outcome.
        MonthDayConversions.toMap(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void wrongSourceType_throwsClassCastException() {
        // Pass an object that is not a MonthDay – the cast inside the method will fail.
        MonthDayConversions.toMap("not a MonthDay", null);
    }
}
