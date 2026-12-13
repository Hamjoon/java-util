package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import java.sql.Date;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Converter_getShortName_Test {

    /**
     * Holds a reference to the private static {@code CUSTOM_ARRAY_NAMES} map inside {@link Converter}.
     */
    private static Map<Class<?>, String> customArrayNames;

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field via reflection once for the whole test suite.
        Field field = Converter.class.getDeclaredField("CUSTOM_ARRAY_NAMES");
        field.setAccessible(true);
        // The field is static, so the target object is {@code null}.
        // It is declared as a {@code Map<Class<?>, String>}, safe to cast.
        @SuppressWarnings("unchecked")
        Map<Class<?>, String> map = (Map<Class<?>, String>) field.get(null);
        customArrayNames = map;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test – remove any custom entries that might have been added.
        customArrayNames.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up again in case a test forgets to clear its own data.
        customArrayNames.clear();
    }

    /**
     * Provides test data for {@link #getShortName_arrayTypes(Class, String, boolean, String)}.
     *
     * <p>Three scenarios:
     * <ul>
     *   <li>Non‑custom array – component simple name + "[]"</li>
     *   <li>Primitive array – component simple name + "[]"</li>
     *   <li>Custom‑named array – value from {@code CUSTOM_ARRAY_NAMES}</li>
     * </ul>
     */
    private static Stream<Arguments> arrayTypeProvider() {
        return Stream.of(// Non‑custom array
        Arguments.of(String[].class, "String[]", false, null), // Primitive array
        Arguments.of(int[].class, "int[]", false, null), // Custom‑named array (java.util.List[])
        Arguments.of(List[].class, "CustomListArray", true, "CustomListArray"));
    }

    @Test
    void getShortName_returnsSimpleNameForRegularClass() {
        assertEquals("String", Converter.getShortName(String.class));
        assertEquals("Integer", Converter.getShortName(Integer.class));
        assertEquals("UUID", Converter.getShortName(java.util.UUID.class));
    }

    @Test
    void getShortName_returnsFullyQualifiedNameForSqlDate() {
        // The method has a special case for java.sql.Date – it returns the *class name* (including package).
        assertEquals(Date.class.getName(), Converter.getShortName(Date.class));
    }

    @Test
    void getShortName_returnsArrayComponentNameWithBrackets() {
        assertEquals("int[]", Converter.getShortName(int[].class));
        assertEquals("String[]", Converter.getShortName(String[].class));
        assertEquals("Object[]", Converter.getShortName(Object[].class));
    }

    @Test
    void getShortName_usesCustomArrayNameWhenPresent() {
        // Arrange – put a custom name for a specific array type.
        customArrayNames.put(String[].class, "MyStringArray");
        // Act
        String result = Converter.getShortName(String[].class);
        // Assert
        assertEquals("MyStringArray", result);
    }

    @Test
    void getShortName_customNameDoesNotAffectOtherArrays() {
        // Arrange – custom name only for String[].
        customArrayNames.put(String[].class, "MyStringArray");
        // Act & Assert – a different array type should fall back to the default logic.
        assertEquals("int[]", Converter.getShortName(int[].class));
        assertEquals("Object[]", Converter.getShortName(Object[].class));
    }

    @Test
    void getShortName_nullArgumentThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Converter.getShortName(null));
    }

    /* --------------------------------------------------------------
     *  Array handling – parameterized to cover all cases in one group
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] type={0}, expected={1}")
    @MethodSource("arrayTypeProvider")
    void getShortName_arrayTypes(Class<?> type, String expected, boolean registerCustom, String customName) {
        // If the test case requires a custom entry, register it before invoking the method.
        if (registerCustom) {
            customArrayNames.put(type, customName);
        }
        String result = Converter.getShortName(type);
        assertEquals(expected, result);
    }
}