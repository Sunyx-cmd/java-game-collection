/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 自研极简测试运行器。
 *
 * <p>通过反射收集各测试类中标注 {@link Test} 的方法，逐个执行并统计结果。
 * 不引入 JUnit 的原因：教学环境可能没有构建工具与网络，而"零依赖、一条命令跑测试"
 * 本身就是工程质量的一部分。</p>
 */
public final class TestRunner {

    private static final Class<?>[] SUITES = {
            DirectionTest.class,
            JsonTest.class,
            LevelParserTest.class,
            SokobanStateTest.class,
            SokobanSolverTest.class,
            GomokuJudgeTest.class,
            EvaluatorTest.class,
            GomokuAiTest.class,
            CoordinateParserTest.class,
            ProjectInfoTest.class,
            RecordStoreTest.class
    };

    private TestRunner() {
        // 工具类，禁止实例化
    }

    public static void main(String[] args) {
        int passed = 0;
        int failed = 0;
        List<String> failures = new ArrayList<>();
        long suiteStart = System.nanoTime();

        for (Class<?> suite : SUITES) {
            Method[] methods = suite.getDeclaredMethods();
            Arrays.sort(methods, (a, b) -> a.getName().compareTo(b.getName()));
            for (Method method : methods) {
                if (method.getAnnotation(Test.class) == null) {
                    continue;
                }
                long start = System.nanoTime();
                try {
                    Object instance = suite.getDeclaredConstructor().newInstance();
                    method.setAccessible(true);
                    method.invoke(instance);
                    passed++;
                    System.out.printf("PASS  %s.%s (%d ms)%n",
                            suite.getSimpleName(), method.getName(), elapsedMs(start));
                } catch (InvocationTargetException e) {
                    failed++;
                    Throwable cause = e.getCause() == null ? e : e.getCause();
                    String detail = suite.getSimpleName() + "." + method.getName()
                            + " -> " + cause.getClass().getSimpleName() + ": " + cause.getMessage();
                    failures.add(detail);
                    System.out.println("FAIL  " + detail);
                } catch (ReflectiveOperationException e) {
                    failed++;
                    failures.add(suite.getSimpleName() + ": " + e);
                    System.out.println("ERROR " + suite.getSimpleName() + ": " + e);
                }
            }
        }

        long totalMs = elapsedMs(suiteStart);
        System.out.println();
        System.out.println("==========================================");
        System.out.printf("测试结果：共 %d 个用例，通过 %d，失败 %d，耗时 %d ms%n",
                passed + failed, passed, failed, totalMs);
        if (failed > 0) {
            System.out.println("失败明细：");
            for (String failure : failures) {
                System.out.println("  - " + failure);
            }
            System.out.println("==========================================");
            System.exit(1);
        }
        System.out.println("全部测试通过 ✔");
        System.out.println("==========================================");
    }

    private static long elapsedMs(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000L;
    }
}
