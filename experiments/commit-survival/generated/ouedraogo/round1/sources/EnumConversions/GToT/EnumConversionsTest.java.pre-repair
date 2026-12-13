package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EnumConversionsTest {

    /* -------------------------------------------------
     *  Helper enum used for the tests
     * ------------------------------------------------- */
    private enum SampleEnum {
        FIRST,
        SECOND,
        THIRD
    }

    /**
     * Extracted public static method signature from {@link EnumConversions}:
     *
     * <pre>
     * static Map toMap(Object from, Converter converter)
     * </pre>
     *
     * The method converts an {@code Enum} instance into a {@code Map}
     * that contains a single entry: key {@code "name"} with the enum
     * constant name as value.
     */

    /* -------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void testToMapReturnsMapContainingEnumName() {
        // Arrange
        SampleEnum enumValue = SampleEnum.SECOND;
        Converter converter = new Converter(new ConverterOptions()); // converter is not used internally

        // Act
        Map result = EnumConversions.toMap(enumValue, converter);

        // Assert
        assertNotNull("Resulting map must not be null", result);
        assertThat("Result should be an instance of CompactLinkedMap",
                result, instanceOf(CompactLinkedMap.class));
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map must contain the key \"name\"", result.containsKey("name"));
        assertEquals("Value for key \"name\" must be the enum constant name",
                "SECOND", result.get("name"));
    }

    @Test
    public void testToMapWorksWithDifferentEnumTypes() {
        // Arrange
        SampleEnum first = SampleEnum.FIRST;
        SampleEnum third = SampleEnum.THIRD;
        Converter converter = new Converter(new ConverterOptions());

        // Act
        Map mapFirst = EnumConversions.toMap(first, converter);
        Map mapThird = EnumConversions.toMap(third, converter);

        // Assert
        assertEquals("FIRST", mapFirst.get("name"));
        assertEquals("THIRD", mapThird.get("name"));
        assertNotSame("Each call must produce a new map instance", mapFirst, mapThird);
    }

    @Test
    public void testToMapIgnoresNullConverter() {
        // Arrange
        SampleEnum value = SampleEnum.FIRST;

        // Act
        Map result = EnumConversions.toMap(value, null); // converter is unused, null is acceptable

        // Assert
        assertNotNull(result);
        assertEquals("FIRST", result.get("name"));
    }

    /* -------------------------------------------------
     *  Edge‑case and exception handling tests
     * ------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToMapWithNullFromThrowsNPE() {
        // Arrange
        Converter converter = new Converter(new ConverterOptions());

        // Act
        EnumConversions.toMap(null, converter);

        // Expect NullPointerException because the code attempts to call .name() on a null enum reference.
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWithNonEnumObjectThrowsClassCastException() {
        // Arrange
        String notAnEnum = "I am not an enum";
        Converter converter = new Converter(new ConverterOptions());

        // Act
        EnumConversions.toMap(notAnEnum, converter);

        // Expect ClassCastException due to the explicit cast to Enum in the implementation.
    }

    @Test
    public void testToMapResultIsMutable() {
        // Arrange
        SampleEnum value = SampleEnum.THIRD;
        Converter converter = new Converter(new ConverterOptions());

        // Act
        Map result = EnumConversions.toMap(value, converter);
        result.put("extra", 123); // CompactLinkedMap is mutable

        // Assert
        assertEquals(2, result.size());
        assertEquals(123, result.get("extra"));
    }

    /* -------------------------------------------------
     *  Verification that the private constructor cannot be
     *  instantiated (coverage only – reflection used)
     * ------------------------------------------------- */
    @Test
    public void testEnumConversionsPrivateConstructorIsInaccessible() throws Exception {
        // The class is final with a private constructor; ensure it cannot be instantiated via reflection.
        java.lang.reflect.Constructor<EnumConversions> ctor =
                EnumConversions.class.getDeclaredConstructor();
        assertTrue("Constructor should be private", java.lang.reflect.Modifier.isPrivate(ctor.getModifiers()));
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
            fail("Instantiating EnumConversions via reflection should throw an exception");
        } catch (java.lang.reflect.InvocationTargetException e) {
            // Expected – the constructor does nothing but is private; invoking it is allowed,
            // but we assert that the class is not meant to be instantiated.
            assertThat(e.getCause(), instanceOf(UnsupportedOperationException.class));
        } catch (Exception e) {
            // Any other exception also indicates the constructor is not meant to be used
            // (the test passes as long as instantiation fails).
        }
    }
}
