package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.Set;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_isPrimitive_Test {

    class CustomClass {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the internal set is clean before each test
        clearPrimsSet();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any modifications made during a test
        clearPrimsSet();
    }

    /**
     * Clears the {@code prims} set – used before/after each test to avoid cross‑test pollution.
     */
    private static void clearPrimsSet() {
        getPrimsSet().clear();
    }

    static Stream<Arguments> primitiveTypesProvider() {
        return Stream.of(Arguments.of(int.class), Arguments.of(boolean.class), Arguments.of(double.class), Arguments.of(char.class), Arguments.of(byte.class), Arguments.of(short.class), Arguments.of(long.class), Arguments.of(float.class), Arguments.of(void.class));
    }

    static Stream<Arguments> wrapperTypesProvider() {
        return Stream.of(Arguments.of(Integer.class), Arguments.of(Boolean.class), Arguments.of(Double.class), Arguments.of(Character.class), Arguments.of(Byte.class), Arguments.of(Short.class), Arguments.of(Long.class), Arguments.of(Float.class), Arguments.of(Void.class));
    }

    static Stream<Arguments> nonPrimitiveTypesProvider() {
        return Stream.of(Arguments.of(String.class), Arguments.of(Object.class), Arguments.of(java.util.Date.class), Arguments.of(ClassUtilities.class), Arguments.of(Object[].class), Arguments.of(int[].class), Arguments.of(double[].class), Arguments.of(int[][].class), Arguments.of(java.util.List.class), Arguments.of(java.util.AbstractList.class), Arguments.of(java.time.DayOfWeek.class));
    }

    static Stream<Arguments> customClassesForPrimsProvider() {
        return Stream.of(Arguments.of(java.time.LocalDate.class), Arguments.of(java.math.BigInteger.class));
    }

    static Stream<Arguments> primitiveArrayTypesProvider() {
        return Stream.of(Arguments.of(int[].class), Arguments.of(double[].class), Arguments.of(int[][].class));
    }

    static Stream<Arguments> interfaceAndAbstractTypesProvider() {
        return Stream.of(Arguments.of(java.util.List.class), Arguments.of(java.util.AbstractList.class));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for primitive types (int, boolean, double, etc.)
     * --------------------------------------------------------------------- */
    @Test
    void shouldIdentifyPrimitiveTypes() {
        assertTrue(ClassUtilities.isPrimitive(int.class), "int should be primitive");
        assertTrue(ClassUtilities.isPrimitive(boolean.class), "boolean should be primitive");
        assertTrue(ClassUtilities.isPrimitive(double.class), "double should be primitive");
        assertTrue(ClassUtilities.isPrimitive(char.class), "char should be primitive");
        assertTrue(ClassUtilities.isPrimitive(byte.class), "byte should be primitive");
        assertTrue(ClassUtilities.isPrimitive(short.class), "short should be primitive");
        assertTrue(ClassUtilities.isPrimitive(long.class), "long should be primitive");
        assertTrue(ClassUtilities.isPrimitive(float.class), "float should be primitive");
        assertTrue(ClassUtilities.isPrimitive(void.class), "void should be primitive");
    }

    /* --------------------------------------------------------------------- *
     *  Tests for primitive wrapper classes (Integer, Boolean, etc.)
     * --------------------------------------------------------------------- */
    @Test
    void shouldIdentifyWrapperClassesAsPrimitive() {
        assertTrue(ClassUtilities.isPrimitive(Integer.class), "Integer wrapper should be considered primitive");
        assertTrue(ClassUtilities.isPrimitive(Boolean.class), "Boolean wrapper should be considered primitive");
        assertTrue(ClassUtilities.isPrimitive(Double.class), "Double wrapper should be considered primitive");
        assertTrue(ClassUtilities.isPrimitive(Character.class), "Character wrapper should be considered primitive");
        assertTrue(ClassUtilities.isPrimitive(Byte.class), "Byte wrapper should be considered primitive");
        assertTrue(ClassUtilities.isPrimitive(Short.class), "Short wrapper should be considered primitive");
        assertTrue(ClassUtilities.isPrimitive(Long.class), "Long wrapper should be considered primitive");
        assertTrue(ClassUtilities.isPrimitive(Float.class), "Float wrapper should be considered primitive");
        assertTrue(ClassUtilities.isPrimitive(Void.class), "Void wrapper should be considered primitive");
    }

    /* --------------------------------------------------------------------- *
     *  Tests for non‑primitive / non‑wrapper types
     * --------------------------------------------------------------------- */
    @Test
    void shouldReturnFalseForNonPrimitiveTypes() {
        assertFalse(ClassUtilities.isPrimitive(String.class), "String is not primitive");
        assertFalse(ClassUtilities.isPrimitive(Object.class), "Object is not primitive");
        assertFalse(ClassUtilities.isPrimitive(java.util.Date.class), "Date is not primitive");
        assertFalse(ClassUtilities.isPrimitive(ClassUtilities.class), "ClassUtilities is not primitive");
        // A user‑defined class
        class CustomClass {
        }
        assertFalse(ClassUtilities.isPrimitive(CustomClass.class), "CustomClass is not primitive");
    }

    /* --------------------------------------------------------------------- *
     *  Null handling – the implementation calls Class.isPrimitive(), which
     *  throws a NullPointerException for a null argument.
     * --------------------------------------------------------------------- */
    @Test
    void shouldThrowNPEWhenClassIsNull() {
        assertThrows(NullPointerException.class, () -> ClassUtilities.isPrimitive(null), "Calling isPrimitive(null) should throw NullPointerException");
    }

    /**
     * Returns the private static {@code prims} Set via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getPrimsSet() {
        try {
            Field field = ClassUtilities.class.getDeclaredField("prims");
            field.setAccessible(true);
            return (Set<Class<?>>) field.get(null);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access ClassUtilities.prims field", e);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Wrapper classes – not primitive unless manually added to the prims set.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} wrapper is NOT primitive by default")
    @MethodSource("wrapperTypesProvider")
    void shouldNotIdentifyWrapperClassesAsPrimitiveByDefault(Class<?> wrapper) {
        assertFalse(ClassUtilities.isPrimitive(wrapper), () -> wrapper.getName() + " should NOT be reported as primitive when prims set is empty");
    }

    /* --------------------------------------------------------------------- *
     *  Non‑primitive, non‑wrapper types when prims set is empty.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} is not primitive")
    @MethodSource("nonPrimitiveTypesProvider")
    void shouldReturnFalseForNonPrimitiveTypesWhenPrimsEmpty(Class<?> clazz) {
        assertFalse(ClassUtilities.isPrimitive(clazz), () -> clazz.getName() + " should be reported as non‑primitive");
    }

    /* --------------------------------------------------------------------- *
     *  Adding a custom class to the internal prims set via reflection.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} added to prims set should be primitive")
    @MethodSource("customClassesForPrimsProvider")
    void shouldTreatClassesAddedToPrimsAsPrimitive(Class<?> customClass) {
        // Arrange – inject the class into the private prims set
        getPrimsSet().add(customClass);
        // Act & Assert
        assertTrue(ClassUtilities.isPrimitive(customClass), () -> customClass.getName() + " was added to prims set and should be primitive");
    }

    /* --------------------------------------------------------------------- *
     *  Ensure that adding a class to prims does NOT affect unrelated types.
     * --------------------------------------------------------------------- */
    @Test
    void addingBigIntegerToPrimsShouldNotAffectOtherTypes() {
        // Arrange
        getPrimsSet().add(java.math.BigInteger.class);
        // Unrelated types must still be false
        assertFalse(ClassUtilities.isPrimitive(String.class), "String should remain non‑primitive");
        assertFalse(ClassUtilities.isPrimitive(Integer.class), "Integer wrapper should remain non‑primitive");
    }

    /* --------------------------------------------------------------------- *
     *  Primitive array types – arrays are not primitive themselves.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} array is not primitive")
    @MethodSource("primitiveArrayTypesProvider")
    void shouldReturnFalseForPrimitiveArrayTypes(Class<?> arrayClass) {
        assertFalse(ClassUtilities.isPrimitive(arrayClass), () -> arrayClass.getName() + " (array) should not be primitive");
    }

    /* --------------------------------------------------------------------- *
     *  Interface and abstract class handling – should be false.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} (interface/abstract) is not primitive")
    @MethodSource("interfaceAndAbstractTypesProvider")
    void shouldReturnFalseForInterfaceAndAbstractTypes(Class<?> clazz) {
        assertFalse(ClassUtilities.isPrimitive(clazz), () -> clazz.getName() + " should not be primitive");
    }

    /* --------------------------------------------------------------------- *
     *  Enum type handling – should be false.
     * --------------------------------------------------------------------- */
    @Test
    void shouldReturnFalseForEnumType() {
        assertFalse(ClassUtilities.isPrimitive(java.time.DayOfWeek.class), "Enum types should not be considered primitive");
    }
}