package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

class BooleanConversions_toLong_Test {

    /**
     * Converter instance – not used by the method but required by the signature.
     */
    private static Converter converter;

    /**
     * Converter instance – not used by the method but required by the signature.
     */
    private static Converter defaultConverter;

    /**
     * A dummy converter created for test cases that require a non‑null instance.
     */
    private static Converter dummyConverter;

    /**
     * A mock converter that throws on any method call – the method under test never calls it.
     */
    private static Converter throwingConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Normal converter – the implementation does not depend on its state.
        defaultConverter = new Converter(new ConverterOptions() {
        });
        // Dummy converter – same as the normal one; used to emphasise that the value is ignored.
        dummyConverter = new Converter(new ConverterOptions() {
        });
        // Throwing converter – any interaction would raise an exception.
        throwingConverter = mock(Converter.class);
        // No need to stub any method because BooleanConversions.toLong never uses the converter.
    }

    /**
     * Supplies the test data for {@link #toLong_Various(Object, Converter, Object, String)}.
     *
     * Each {@link Arguments} entry corresponds to one row from the JSON test cases.
     */
    static Stream<Arguments> toLongProvider() {
        return Stream.of(// true Boolean, null converter
        Arguments.of(Boolean.TRUE, null, CommonValues.LONG_ONE, "When the source object is Boolean.TRUE and converter is null, returns LONG_ONE"), // false Boolean, null converter
        Arguments.of(Boolean.FALSE, null, CommonValues.LONG_ZERO, "When the source object is Boolean.FALSE and converter is null, returns LONG_ZERO"), // null source – should NPE due to cast to Boolean
        Arguments.of(null, null, NullPointerException.class, "A null source object leads to NullPointerException"), // non‑Boolean source (String) – should CCE
        Arguments.of("true", null, ClassCastException.class, "If the source object is a String, a ClassCastException is thrown"), // true Boolean, dummy (non‑null) converter
        Arguments.of(Boolean.TRUE, dummyConverter, CommonValues.LONG_ONE, "Boolean.TRUE with a non‑null Converter still returns LONG_ONE"), // false Boolean, dummy (non‑null) converter
        Arguments.of(Boolean.FALSE, dummyConverter, CommonValues.LONG_ZERO, "Boolean.FALSE with a non‑null Converter still returns LONG_ZERO"), // new Boolean(true) instance, null converter
        Arguments.of(new Boolean(true), null, CommonValues.LONG_ONE, "new Boolean(true) should be treated as true and return LONG_ONE"), // new Boolean(false) instance, null converter
        Arguments.of(new Boolean(false), null, CommonValues.LONG_ZERO, "new Boolean(false) should be treated as false and return LONG_ZERO"), // true Boolean, throwing converter
        Arguments.of(Boolean.TRUE, throwingConverter, CommonValues.LONG_ONE, "Even if the supplied Converter throws, the method ignores it and returns LONG_ONE"), // false Boolean, throwing converter
        Arguments.of(Boolean.FALSE, throwingConverter, CommonValues.LONG_ZERO, "Even if the supplied Converter throws, the method ignores it and returns LONG_ZERO"));
    }

    @Test
    void toLong_TrueBoolean_ReturnsOne() {
        // given
        Boolean source = Boolean.TRUE;
        // when
        Long result = BooleanConversions.toLong(source, defaultConverter);
        // then
        assertEquals(CommonValues.LONG_ONE, result, "Converting Boolean.TRUE should yield CommonValues.LONG_ONE (1L)");
    }

    @Test
    void toLong_FalseBoolean_ReturnsZero() {
        // given
        Boolean source = Boolean.FALSE;
        // when
        Long result = BooleanConversions.toLong(source, defaultConverter);
        // then
        assertEquals(CommonValues.LONG_ZERO, result, "Converting Boolean.FALSE should yield CommonValues.LONG_ZERO (0L)");
    }

    @Test
    void toLong_NullSource_ThrowsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toLong(source, defaultConverter), "Passing null should result in a NullPointerException due to the cast to Boolean");
    }

    /**
     * Parameterised test that covers all scenarios described in the JSON test matrix.
     *
     * @param from        the source object passed to {@code toLong}
     * @param converter   the {@link Converter} instance (may be {@code null})
     * @param expected    either a {@link Long} result or a {@link Class} of the expected exception
     * @param description textual description of the test case (used as assertion message)
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("toLongProvider")
    void toLong_Various(Object from, Converter converter, Object expected, String description) {
        if (expected instanceof Class<?>) {
            // Expected an exception – assert that it is thrown.
            assertThrows((Class<? extends Throwable>) expected, () -> BooleanConversions.toLong(from, converter), description);
        } else {
            // Expected a successful conversion – assert the returned Long value.
            Long result = BooleanConversions.toLong(from, converter);
            assertEquals(expected, result, description);
        }
    }
}
