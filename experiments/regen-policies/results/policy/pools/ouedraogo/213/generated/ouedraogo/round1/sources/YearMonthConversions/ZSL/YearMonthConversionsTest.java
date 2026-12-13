package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearMonthConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.time.YearMonth;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class YearMonthConversionsTest {

    /**
     * Verify that the private constructor cannot be invoked externally.
     */
    @Test
    public void testPrivateConstructorIsNotAccessible() throws Exception {
        Constructor<YearMonthConversions> ctor = YearMonthConversions.class.getDeclaredConstructor();
        assertTrue("Constructor should be private", (ctor.getModifiers() & java.lang.reflect.Modifier.PRIVATE) != 0);
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
            fail("Instantiating the utility class should throw an exception");
        } catch (InvocationTargetException ite) {
            // The constructor is empty, so the underlying exception is actually an IllegalAccessException
            // caused by the reflection call (the JDK throws IllegalAccessException wrapped in InvocationTargetException).
            // We only need to assert that an exception was thrown.
            assertThat(ite.getCause(), instanceOf(IllegalAccessException.class));
        }
    }

    /**
     * Normal conversion – a typical YearMonth value is turned into a map with a single entry.
     */
    @Test
    public void testToMapNormalYearMonth() {
        YearMonth ym = YearMonth.of(2023, 5); // "2023-05"
        Converter converter = new Converter(new ConverterOptions());

        Map<String, Object> result = YearMonthConversions.toMap(ym, converter);

        assertNotNull("Result map must not be null", result);
        assertThat("Map should contain exactly one entry", result.entrySet(), hasSize(1));
        assertTrue("Map must contain the YEAR_MONTH key", result.containsKey(MapConversions.YEAR_MONTH));
        assertEquals("String representation must match YearMonth.toString()", ym.toString(),
                result.get(MapConversions.YEAR_MONTH));
    }

    /**
     * Edge case – YearMonth with a negative year. The string representation includes a leading sign.
     */
    @Test
    public void testToMapNegativeYear() {
        YearMonth ym = YearMonth.of(-44, 12); // "-0044-12"
        Converter converter = new Converter(new ConverterOptions());

        Map<String, Object> result = YearMonthConversions.toMap(ym, converter);

        assertThat(result, hasEntry(MapConversions.YEAR_MONTH, "-0044-12"));
    }

    /**
     * The method does not use the Converter argument, so passing {@code null} must still work.
     */
    @Test
    public void testToMapWithNullConverter() {
        YearMonth ym = YearMonth.of(1999, 1);
        Map<String, Object> result = YearMonthConversions.toMap(ym, null);

        assertThat(result, hasEntry(MapConversions.YEAR_MONTH, "1999-01"));
    }

    /**
     * Passing {@code null} as the source object should result in a NullPointerException
     * because the method casts the argument to {@link YearMonth} without a null check.
     */
    @Test(expected = NullPointerException.class)
    public void testToMapNullSource() {
        YearMonthConversions.toMap(null, new Converter(new ConverterOptions()));
    }

    /**
     * Passing an object that is not a {@link YearMonth} should cause a {@link ClassCastException}.
     */
    @Test(expected = ClassCastException.class)
    public void testToMapInvalidSourceType() {
        String notAYearMonth = "2023-05";
        YearMonthConversions.toMap(notAYearMonth, new Converter(new ConverterOptions()));
    }

    /**
     * Verify that the returned map is a mutable {@link java.util.LinkedHashMap}
     * (the implementation used in the production code). This is not a contract,
     * but it is useful to confirm the concrete type for coverage purposes.
     */
    @Test
    public void testReturnedMapIsLinkedHashMap() {
        YearMonth ym = YearMonth.of(2020, 2);
        Map<String, Object> result = YearMonthConversions.toMap(ym, new Converter(new ConverterOptions()));

        assertTrue("Returned map should be an instance of LinkedHashMap",
                result.getClass().getName().contains("LinkedHashMap"));
        // Mutate the map to ensure it behaves like a normal mutable map.
        result.put("extra", "value");
        assertThat(result, hasEntry("extra", "value"));
    }
}
