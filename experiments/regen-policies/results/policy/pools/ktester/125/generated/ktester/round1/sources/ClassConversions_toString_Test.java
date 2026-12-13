package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ClassConversions_toString_Test {

    @Mock
    private Converter // Converter is not used by the method but required as a parameter
    mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks (handled by MockitoExtension, but explicit init for safety)
        MockitoAnnotations.openMocks(this);
    }

    /**
     * Supplies valid {@code Class} instances together with the expected
     * result of {@code Class#getName()}.
     */
    private static Stream<Arguments> validClassProvider() {
        // A user‑defined class for the test – we can reuse this test class itself.
        Class<?> customClass = ClassConversions_toString_Test.class;
        return Stream.of(// regular class
        Arguments.of(String.class, "java.lang.String"), // primitive type
        Arguments.of(int.class, "int"), // array of primitive
        Arguments.of(int[].class, "[I"), // user‑defined class
        Arguments.of(customClass, customClass.getName()));
    }

    private static Stream<Arguments> invalidNonClassProvider() {
        return Stream.of(Arguments.of("test string"), Arguments.of(123), Arguments.of(new Object()));
    }

    @Test
    void toString_returnsFullyQualifiedClassName() {
        // GIVEN
        Class<String> clazz = String.class;
        // WHEN
        String result = ClassConversions.toString(clazz, mockConverter);
        // THEN
        assertEquals("java.lang.String", result, "The toString method should return the fully‑qualified name of the supplied Class");
    }

    @Test
    void toString_throwsClassCastException_whenArgumentIsNotClass() {
        // GIVEN
        Object notAClass = new Object();
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ClassConversions.toString(notAClass, mockConverter), "A ClassCastException is expected when the supplied object is not a java.lang.Class");
    }

    @Test
    void toString_throwsNullPointerException_whenArgumentIsNull() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ClassConversions.toString(nullObj, mockConverter), "A NullPointerException is expected when the supplied object is null (null cast then getName())");
    }

    /**
     * Verifies that the method returns the exact string produced by {@link Class#getName()}
     * for a variety of legitimate {@code Class} objects.
     */
    @ParameterizedTest(name = "[{index}] from={0} → expected={1}")
    @MethodSource("validClassProvider")
    void toString_returnsExpectedName_forValidClass(Object from, String expected) {
        // WHEN
        String result = ClassConversions.toString(from, mockConverter);
        // THEN
        assertEquals(expected, result, () -> "Expected class name '" + expected + "' but got '" + result + "'");
    }

    /**
     * Supplying an object that is not a {@code Class} should cause a
     * {@link ClassCastException} because the method performs an unchecked cast.
     */
    @ParameterizedTest(name = "[{index}] from={0} (type={1}) → ClassCastException")
    @MethodSource("invalidNonClassProvider")
    void toString_throwsClassCastException_whenFromIsNotClass(Object from) {
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ClassConversions.toString(from, mockConverter), "A ClassCastException is expected when the supplied object is not a java.lang.Class");
    }
}
