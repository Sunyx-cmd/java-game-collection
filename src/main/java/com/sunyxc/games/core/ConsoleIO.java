/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.core;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * 控制台输入输出的统一封装。
 *
 * <p>把 {@code System.in/out} 抽象出来带来三个好处：</p>
 * <ul>
 *   <li>单元测试可以用 {@link java.io.ByteArrayInputStream} 注入脚本化输入；</li>
 *   <li>所有读取都做 EOF 保护，管道输入提前结束时程序能优雅退出而不是抛异常；</li>
 *   <li>输入被重定向时自动"回显"用户输入，使重定向得到的文本仍然像一次真实会话。</li>
 * </ul>
 */
public class ConsoleIO implements AutoCloseable {

    private final BufferedReader reader;
    private final PrintStream out;
    private final boolean echoInput;
    private final boolean closeStreams;

    /**
     * @param in           输入流（通常为 {@code System.in}）
     * @param out          输出流（通常为 {@code System.out}）
     * @param closeStreams 关闭时是否连带关闭底层输入流
     */
    public ConsoleIO(InputStream in, PrintStream out, boolean closeStreams) {
        this.reader = new BufferedReader(new InputStreamReader(
                Objects.requireNonNull(in, "in"), StandardCharsets.UTF_8));
        this.out = Objects.requireNonNull(out, "out");
        this.closeStreams = closeStreams;
        // 回显默认关闭：真实终端本身会回显，IDE 控制台也会显示输入。
        // 脚本化演示可用 -Dsunyxc.echo=true 打开，让重定向得到的文本像一次真实会话。
        this.echoInput = Boolean.parseBoolean(System.getProperty("sunyxc.echo", "false"));
    }

    /** 使用标准输入输出构造。 */
    public static ConsoleIO stdio() {
        return new ConsoleIO(System.in, System.out, false);
    }

    public void print(String text) {
        out.print(text);
        out.flush();
    }

    public void println() {
        out.println();
    }

    public void println(String text) {
        out.println(text);
    }

    public void printf(String format, Object... args) {
        out.printf(format, args);
        out.flush();
    }

    /** 带固定 Locale 的格式化输出，保证数字/百分号格式与系统语言无关。 */
    public void printf(java.util.Locale locale, String format, Object... args) {
        out.printf(locale, format, args);
        out.flush();
    }

    /** 读取一行；到达输入末尾返回 {@code null}。 */
    public String readLine() {
        try {
            return reader.readLine();
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * 打印提示后读取一行并去掉首尾空白。
     *
     * @param prompt 提示文本（可以为空字符串）
     * @return 用户输入；EOF 时返回 {@code null}
     */
    public String readLine(String prompt) {
        if (prompt != null && !prompt.isEmpty()) {
            print(prompt);
        }
        String line = readLine();
        if (line == null) {
            return null;
        }
        String trimmed = line.trim();
        if (echoInput) {
            println(trimmed);
        }
        return trimmed;
    }

    /**
     * 读取一个菜单序号或命令：统一转小写，便于命令比较。
     *
     * @return 小写化后的输入；EOF 时返回 {@code null}
     */
    public String readCommand(String prompt) {
        String line = readLine(prompt);
        return line == null ? null : line.toLowerCase(java.util.Locale.ROOT);
    }

    @Override
    public void close() {
        out.flush();
        if (closeStreams) {
            try {
                reader.close();
            } catch (IOException ignored) {
                // 关闭失败无需影响退出码
            }
        }
    }
}
