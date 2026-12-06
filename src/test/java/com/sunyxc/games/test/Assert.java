/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.test;

/**
 * 极简断言工具。失败时抛出 {@link AssertionError}，由 TestRunner 捕获并统计。
 */
public final class Assert {

    private Assert() {
        // 工具类，禁止实例化
    }

    public static void assertEquals(Object expected, Object actual) {
        assertEquals("", expected, actual);
    }

    public static void assertEquals(String message, Object expected, Object actual) {
        boolean equal = expected == null ? actual == null : expected.equals(actual);
        if (!equal) {
            fail(prefix(message) + "期望 <" + expected + ">，实际 <" + actual + ">");
        }
    }

    public static void assertEquals(long expected, long actual) {
        if (expected != actual) {
            fail("期望 <" + expected + ">，实际 <" + actual + ">");
        }
    }

    public static void assertEquals(String message, long expected, long actual) {
        if (expected != actual) {
            fail(prefix(message) + "期望 <" + expected + ">，实际 <" + actual + ">");
        }
    }

    public static void assertTrue(boolean condition) {
        assertTrue("", condition);
    }

    public static void assertTrue(String message, boolean condition) {
        if (!condition) {
            fail(prefix(message) + "条件应为 true");
        }
    }

    public static void assertFalse(boolean condition) {
        assertFalse("", condition);
    }

    public static void assertFalse(String message, boolean condition) {
        if (condition) {
            fail(prefix(message) + "条件应为 false");
        }
    }

    public static void assertNull(Object value) {
        if (value != null) {
            fail("期望 null，实际 <" + value + ">");
        }
    }

    public static void assertNotNull(Object value) {
        if (value == null) {
            fail("期望非 null");
        }
    }

    public static void assertNotNull(String message, Object value) {
        if (value == null) {
            fail(prefix(message) + "期望非 null");
        }
    }

    /** 断言代码块抛出指定异常。 */
    public static void assertThrows(Class<? extends Throwable> expected, ThrowingRunnable runnable) {
        try {
            runnable.run();
        } catch (Throwable actual) {
            if (expected.isInstance(actual)) {
                return;
            }
            fail("期望异常 " + expected.getSimpleName() + "，实际抛出 "
                    + actual.getClass().getSimpleName() + ": " + actual.getMessage());
            return;
        }
        fail("期望抛出 " + expected.getSimpleName() + "，但没有任何异常");
    }

    public static void fail(String message) {
        throw new AssertionError(message);
    }

    private static String prefix(String message) {
        return message == null || message.isEmpty() ? "" : message + "：";
    }

    /** 可抛异常的代码块。 */
    public interface ThrowingRunnable {
        void run() throws Exception;
    }
}
