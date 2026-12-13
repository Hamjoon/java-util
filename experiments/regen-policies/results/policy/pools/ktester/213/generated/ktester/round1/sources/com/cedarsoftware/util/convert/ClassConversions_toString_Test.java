package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.security.Permission;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ClassConversions_toString_Test {

    @Mock
    private Converter // not used by the method but required by the signature
    mockConverter;

    /**
     * Minimal dummy implementation of {@link Converter}.  The real
     * {@code Converter} interface has many methods; for the purpose of these
     * tests they are not invoked, so empty bodies are sufficient.
     */
//     private static class DummyConverter implements Converter {
        // No‑op implementation – all methods are left empty or return defaults.
        // The actual interface methods are omitted because they are never called.
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset any custom SecurityManager that might have been installed
        if (System.getSecurityManager() != null) {
            System.setSecurityManager(null);
        }
    }

    private static Stream<Arguments> validInputsProvider() {
        // a Converter that throws on any method call – used for the "side‑effects" case
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be used");
        });
        // a plain mock Converter – does nothing and is safe to pass
        Converter plainMock = Mockito.mock(Converter.class);
        return Stream.of(// simple class objects
        arguments(String.class, null, "java.lang.String", "Pass a valid Class object (String.class) and a null converter; should return fully‑qualified name."), arguments(java.util.ArrayList.class, plainMock, "java.util.ArrayList", "Pass a valid Class object (ArrayList.class) with a non‑null Converter; converter is ignored."), // primitive type
        arguments(int.class, null, "int", "Pass a primitive class (int.class) – should return the keyword name."), arguments(void.class, null, "void", "Pass void.class – should return \"void\"."), // array types
        arguments(int[].class, null, "[I", "Primitive array class (int[].class) – internal descriptor \"[I\"."), arguments(String[][].class, null, "[[Ljava.lang.String;", "Two‑dimensional object array (String[][].class) – descriptor \"[[Ljava.lang.String;\"."), // nested class
        arguments(java.util.Map.Entry.class, null, "java.util.Map$Entry", "Static nested interface (Map.Entry) – binary name uses '$'."), // enum type
        arguments(java.time.DayOfWeek.class, null, "java.time.DayOfWeek", "Enum class (DayOfWeek) – should return fully‑qualified name."), // converter with side effects (throws if used)
        arguments(String.class, throwingConverter, "java.lang.String", "Valid Class with a Converter that throws on use – method should ignore it."));
    }

    private static Stream<Arguments> invalidInputsProvider() {
        return Stream.of(// null 'from' – leads to NPE when getName() is invoked
        arguments(null, null, NullPointerException.class, "When 'from' is null the cast succeeds but calling getName() throws NullPointerException."), // non‑Class objects
        arguments("not a class", null, ClassCastException.class, "Passing a String instead of a Class should cause ClassCastException."), arguments(12345, null, ClassCastException.class, "Passing an Integer instead of a Class should cause ClassCastException."));
    }

    @Test
    void toString_returnsFullyQualifiedClassName() {
        // GIVEN
        Class<?> input = java.util.ArrayList.class;
        // WHEN
        String result = ClassConversions.toString(input, mockConverter);
        // THEN
        assertEquals("java.util.ArrayList", result, "The toString method should return the fully‑qualified name of the class");
    }

    @Test
    void toString_handlesPrimitiveClass() {
        // GIVEN
        Class<?> input = int.class;
        // WHEN
        String result = ClassConversions.toString(input, mockConverter);
        // THEN
        assertEquals("int", result, "Primitive class objects should be represented by their keyword name");
    }

    @Test
    void toString_throwsClassCastException_whenObjectIsNotClass() {
        // GIVEN
        Object notAClass = "I am not a Class object";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ClassConversions.toString(notAClass, mockConverter), "Passing a non‑Class object should result in a ClassCastException");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validInputsProvider")
    void toString_returnsExpectedName(Object from, Converter converter, String expected, String description) {
        // WHEN
        String result = ClassConversions.toString(from, converter);
        // THEN
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("invalidInputsProvider")
    void toString_throwsExpectedException(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        // WHEN / THEN
        assertThrows(expectedException, () -> ClassConversions.toString(from, converter), description);
    }

    @Test
    void toString_propagatesSecurityException_whenClassNameAccessDenied() {
        // GIVEN
        Class<?> input = String.class;
        // Install a SecurityManager that denies all permission checks.
        SecurityManager restrictiveSM = new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                throw new SecurityException("Access denied by test SecurityManager");
            }
        };
        System.setSecurityManager(restrictiveSM);
        // WHEN / THEN
        SecurityException se = assertThrows(SecurityException.class, () -> ClassConversions.toString(input, mockConverter), "SecurityException should be propagated when Class.getName() is blocked");
        assertTrue(se.getMessage().contains("Access denied"), "Exception message should indicate the denial");
    }
}