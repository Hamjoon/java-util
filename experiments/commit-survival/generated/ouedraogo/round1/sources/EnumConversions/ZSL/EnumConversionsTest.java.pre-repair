package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.util.Map;

/**
 * Unit tests for {@link EnumConversions}.
 */
public class EnumConversionsTest {

    /** Simple enum used for testing. */
    private enum TestEnum {
        ONE, TWO
    }

    /**
     * Verify that {@code toMap} returns a map containing the enum name under the key "name".
     */
    @Test
    public void testToMapReturnsCorrectMapping() {
        Map<String, Object> result = EnumConversions.toMap(TestEnum.ONE, null);
        assertNotNull("Resulting map must not be null", result);
        assertThat(result, hasEntry("name", (Object) "ONE"));
        assertEquals("Map should contain exactly one entry", 1, result.size());
    }

    /**
     * Verify that the returned map is an instance of {@link CompactLinkedMap}.
     */
    @Test
    public void testToMapReturnsCompactLinkedMapInstance() {
        Map<String, Object> result = EnumConversions.toMap(TestEnum.TWO, null);
        assertTrue("Result should be a CompactLinkedMap",
                result instanceof CompactLinkedMap);
    }

    /**
     * Ensure that the {@code Converter} argument is not used by the method.
     * We pass a Mockito mock and verify that no interaction occurs.
     */
    @Test
    public void testToMapIgnoresConverterArgument() {
        Converter mockConverter = Mockito.mock(Converter.class);
        Map<String, Object> result = EnumConversions.toMap(TestEnum.ONE, mockConverter);
        assertThat(result, hasEntry("name", (Object) "ONE"));

        // No method on the mock should have been called.
        Mockito.verifyZeroInteractions(mockConverter);
    }

    /**
     * Passing a {@code null} converter should still work because the method does not
     * dereference it.
     */
    @Test
    public void testToMapWithNullConverter() {
        Map<String, Object> result = EnumConversions.toMap(TestEnum.TWO, null);
        assertThat(result, hasEntry("name", (Object) "TWO"));
    }

    /**
     * Passing a {@code null} enum instance should result in a NullPointerException.
     */
    @Test(expected = NullPointerException.class)
    public void testToMapWithNullEnumThrowsNPE() {
        EnumConversions.toMap(null, null);
    }

    /**
     * Each invocation must return a fresh map instance.
     * Modifying one map must not affect the other.
     */
    @Test
    public void testMultipleCallsReturnIndependentMaps() {
        Map<String, Object> first = EnumConversions.toMap(TestEnum.ONE, null);
        Map<String, Object> second = EnumConversions.toMap(TestEnum.ONE, null);

        // Mutate the first map
        first.put("extra", "value");

        // Verify independence
        assertTrue("First map should contain the extra entry", first.containsKey("extra"));
        assertFalse("Second map must not contain the extra entry", second.containsKey("extra"));
        assertEquals("Second map should still have only the 'name' entry", 1, second.size());
    }
}
