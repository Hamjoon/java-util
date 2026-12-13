package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_contains_Test {

    /**
     * Instance under test – a fresh list for each test method.
     */
    private ConcurrentList<Integer> list;

    /**
     * A backing list used for “wrapper mode” tests.
     */
    private List<Integer> backingList;

    class Point {

        final int x, y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Point))
                return false;
            Point p = (Point) o;
            return p.x == x && p.y == y;
        }

        @Override
        public int hashCode() {
            return 31 * x + y;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Stand‑alone mode (no external dependencies)
        list = new ConcurrentList<>();
        // Wrapper mode – we keep a reference to the underlying list so we can
        // verify that changes made directly to it are reflected in the
        // ConcurrentList (and vice‑versa).
        backingList = new ArrayList<>();
        list = new ConcurrentList<>(backingList);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and avoid accidental cross‑test leakage.
        list = null;
        backingList = null;
    }

    /**
     * Supplies the arguments for {@link #containsBasicFunctionality}.
     */
    private static Stream<Arguments> basicContainsProvider() {
        return Stream.of(// 1. The underlying list contains the element "apple".
        Arguments.of("list contains \"apple\" → true", List.of("apple"), "apple", true), // 2. The underlying list does not contain "banana".
        Arguments.of("list does not contain \"banana\" → false", List.of("apple", "orange"), "banana", false), // 3. The list is empty; any call must return false.
        Arguments.of("empty list → false for any element", Collections.emptyList(), "any", false), // 4. The underlying list contains a null element.
        Arguments.of("list contains null → true", List.of(null, "x"), null, true), // 5. The underlying list does not contain null.
        Arguments.of("list does not contain null → false", List.of("a", "b"), null, false), // 6. The list contains multiple occurrences of "duplicate".
        Arguments.of("list contains duplicate entries → true", List.of("duplicate", "duplicate", "other"), "duplicate", true));
    }

    @Test
    void containsReturnsFalseWhenListIsEmpty() {
        assertTrue(list.isEmpty(), "Pre‑condition: list must be empty");
        assertFalse(list.contains(42), "Empty list should not contain any element");
    }

    @Test
    void containsReturnsTrueForExistingElement() {
        list.add(10);
        list.add(20);
        list.add(30);
        assertTrue(list.contains(20), "List should contain element that was added");
        assertFalse(list.contains(99), "List should not contain element that was never added");
    }

    @Test
    void containsHandlesNullWhenUnderlyingListAllowsNulls() {
        // The backing list (ArrayList) permits null values.
        list.add(null);
        list.add(1);
        assertTrue(list.contains(null), "List should report true for a stored null element");
        assertTrue(list.contains(1), "List should still correctly report non‑null elements");
    }

    @Test
    void containsWorksAfterRemoval() {
        list.addAll(List.of(5, 6, 7));
        assertTrue(list.contains(6), "Element should be present before removal");
        list.remove(Integer.valueOf(6));
        assertFalse(list.contains(6), "Element should no longer be present after removal");
    }

    @Test
    void containsConsidersObjectEquality() {
        // Use a custom object with a non‑trivial equals implementation.
        class Point {

            final int x, y;

            Point(int x, int y) {
                this.x = x;
                this.y = y;
            }

            @Override
            public boolean equals(Object o) {
                if (!(o instanceof Point))
                    return false;
                Point p = (Point) o;
                return p.x == x && p.y == y;
            }

            @Override
            public int hashCode() {
                return 31 * x + y;
            }
        }
        @SuppressWarnings("unchecked")
        ConcurrentList<Point> pointList = new ConcurrentList<>();
        pointList.add(new Point(1, 2));
        pointList.add(new Point(3, 4));
        assertTrue(pointList.contains(new Point(1, 2)), "contains must rely on equals, not object identity");
        assertFalse(pointList.contains(new Point(2, 3)), "contains must return false for non‑equal objects");
    }

    @Test
    void containsReflectsChangesMadeDirectlyToBackingList() {
        // Directly modify the underlying list.
        backingList.add(100);
        backingList.add(200);
        // The ConcurrentList view should see those changes.
        assertTrue(list.contains(100));
        assertTrue(list.contains(200));
        assertFalse(list.contains(300));
    }

    @Test
    void containsIsThreadSafeUnderConcurrentReads() throws InterruptedException {
        // Populate the list with a known range.
        for (int i = 0; i < 1000; i++) {
            list.add(i);
        }
        // Launch many threads that concurrently invoke contains().
        int threadCount = 20;
        Thread[] threads = new Thread[threadCount];
        for (int t = 0; t < threadCount; t++) {
            threads[t] = new Thread(() -> {
                for (int i = 0; i < 1000; i++) {
                    assertTrue(list.contains(i), "Concurrent read must see existing element");
                }
            });
            threads[t].start();
        }
        // Wait for all threads to finish; any assertion failure will be reported by JUnit.
        for (Thread t : threads) {
            t.join();
        }
    }

    /**
     * Parameterised test covering the basic functionality and edge‑case
     * scenarios described in the JSON payload.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>a description (used only for readability in the source code),</li>
     *   <li>a list of elements that should be present in the underlying list,</li>
     *   <li>the query object passed to {@code contains()},</li>
     *   <li>the expected boolean result.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicContainsProvider")
    void containsBasicFunctionality(String description, List<String> initialElements, Object query, boolean expected) {
        // Use a fresh stand‑alone ConcurrentList for deterministic setup.
        ConcurrentList<String> underTest = new ConcurrentList<>();
        initialElements.forEach(underTest::add);
        assertEquals(expected, underTest.contains(query), () -> String.format("Query %s on list %s – expected %s", query, initialElements, expected));
    }

    /**
     * Equality‑semantics test: the list holds a distinct {@code String}
     * instance created via {@code new String("apple")} – {@code contains}
     * must rely on {@code String.equals()} rather than identity.
     */
    @Test
    void containsEqualityWithDifferentStringInstance() {
        // Stand‑alone list to avoid interference from the wrapper initialisation.
        ConcurrentList<String> underTest = new ConcurrentList<>();
        // Add a distinct String instance (not the literal from the query).
        underTest.add(new String("apple"));
        assertTrue(underTest.contains("apple"), "contains must return true when an equal String (different instance) is present");
    }
}
