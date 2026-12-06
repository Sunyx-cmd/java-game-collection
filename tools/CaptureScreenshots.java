package com.sunyxc.games.tools;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 开发期小工具：把控制台输出文本渲染成 PNG 截图（深色终端风格）。
 *
 * <p>为什么不用系统截图工具？本项目所有截图都必须来自<b>真实运行输出</b>，
 * 而写一个把真实文本渲染成图片的工具，既保证内容真实，也能稳定复现、
 * 方便随代码一起维护（文档里的每张图都能重新生成）。</p>
 *
 * <p>用法：</p>
 * <pre>
 * javac -encoding UTF-8 -d out/tools tools/CaptureScreenshots.java
 * java -cp out/tools com.sunyxc.games.tools.CaptureScreenshots \
 *      in.txt out.png "窗口标题" [maxLines] [fontSize]
 * </pre>
 *
 * <p>{@code maxLines > 0} 时只渲染文件末尾的若干行，用于截取一次长会话的高潮部分。</p>
 */
public final class CaptureScreenshots {

    private static final Color BACKGROUND = new Color(0x0D, 0x11, 0x17);
    private static final Color PANEL = new Color(0x16, 0x1B, 0x22);
    private static final Color TITLE_BAR = new Color(0x21, 0x26, 0x2D);
    private static final Color BORDER = new Color(0x30, 0x36, 0x3D);
    private static final Color TEXT = new Color(0xE6, 0xED, 0xF3);
    private static final Color MUTED = new Color(0x9D, 0xA7, 0xB3);
    private static final Color DOT_RED = new Color(0xFF, 0x5F, 0x57);
    private static final Color DOT_YELLOW = new Color(0xFE, 0xBC, 0x2E);
    private static final Color DOT_GREEN = new Color(0x28, 0xC8, 0x40);

    private static final int PADDING = 24;
    private static final int TITLE_BAR_HEIGHT = 40;
    private static final int MIN_WIDTH = 520;

    private CaptureScreenshots() {
        // 工具类，禁止实例化
    }

    public static void main(String[] args) throws IOException {
        if (args.length < 3) {
            System.err.println("用法：CaptureScreenshots <输入文本> <输出PNG> <标题> [保留末尾行数] [字号]");
            System.exit(2);
        }
        Path input = Paths.get(args[0]);
        Path output = Paths.get(args[1]);
        String title = args[2];
        int maxLines = args.length > 3 && !args[3].isEmpty() ? Integer.parseInt(args[3]) : 0;
        int fontSize = args.length > 4 && !args[4].isEmpty() ? Integer.parseInt(args[4]) : 18;

        String text = Files.readString(input, StandardCharsets.UTF_8);
        List<String> lines = splitLines(text);
        if (maxLines > 0 && lines.size() > maxLines) {
            lines = new ArrayList<>(lines.subList(lines.size() - maxLines, lines.size()));
        }
        BufferedImage image = render(lines, title, fontSize);
        Path parent = output.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        ImageIO.write(image, "png", output.toFile());
        System.out.printf(Locale.ROOT, "已生成 %s (%dx%d)%n",
                output, image.getWidth(), image.getHeight());
    }

    private static List<String> splitLines(String text) {
        String normalized = text.replace("\r\n", "\n").replace('\r', '\n');
        List<String> lines = new ArrayList<>();
        String[] parts = normalized.split("\n", -1);
        for (int i = 0; i < parts.length; i++) {
            if (i == parts.length - 1 && parts[i].isEmpty()) {
                break;
            }
            lines.add(parts[i]);
        }
        return lines;
    }

    private static BufferedImage render(List<String> lines, String title, int fontSize) {
        List<String> safeLines = new ArrayList<>(lines.size());
        for (String line : lines) {
            safeLines.add(sanitize(line));
        }
        String sample = String.join("", safeLines) + title;
        Font bodyFont = pickFont(sample, Font.PLAIN, fontSize);
        Font titleFont = pickFont(sample, Font.BOLD, Math.max(12, fontSize - 3));
        System.out.println("[CaptureScreenshots] 正文字体：" + bodyFont.getFamily(java.util.Locale.ROOT)
                + "，标题字体：" + titleFont.getFamily(java.util.Locale.ROOT));
        FontMetrics bodyMetrics = measure(bodyFont);
        FontMetrics titleMetrics = measure(titleFont);

        int columns = 1;
        for (String line : safeLines) {
            columns = Math.max(columns, displayWidth(line));
        }
        int charWidth = Math.max(6, bodyMetrics.charWidth('M'));
        int lineHeight = Math.max(fontSize + 8, (int) Math.round(fontSize * 1.42));
        int contentWidth = columns * charWidth;
        int width = Math.max(MIN_WIDTH, PADDING * 2 + contentWidth + 8);
        int height = PADDING * 2 + TITLE_BAR_HEIGHT + lines.size() * lineHeight + 16;

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // 窗口背景
            g.setColor(BACKGROUND);
            g.fillRoundRect(0, 0, width, height, 16, 16);
            g.setColor(PANEL);
            g.fillRoundRect(0, 0, width, height, 16, 16);
            g.setColor(BORDER);
            g.setStroke(new BasicStroke(1.2f));
            g.drawRoundRect(1, 1, width - 2, height - 2, 16, 16);

            // 标题栏
            g.setColor(TITLE_BAR);
            g.fillRoundRect(0, 0, width, TITLE_BAR_HEIGHT, 16, 16);
            g.fillRect(0, TITLE_BAR_HEIGHT - 16, width, 16);
            g.setColor(BORDER);
            g.drawLine(0, TITLE_BAR_HEIGHT, width, TITLE_BAR_HEIGHT);

            int dotY = TITLE_BAR_HEIGHT / 2 - 5;
            g.setColor(DOT_RED);
            g.fillOval(PADDING - 8, dotY, 10, 10);
            g.setColor(DOT_YELLOW);
            g.fillOval(PADDING + 8, dotY, 10, 10);
            g.setColor(DOT_GREEN);
            g.fillOval(PADDING + 24, dotY, 10, 10);

            g.setFont(titleFont);
            g.setColor(MUTED);
            int titleWidth = titleMetrics.stringWidth(title);
            g.drawString(title, Math.max(PADDING + 48, (width - titleWidth) / 2),
                    TITLE_BAR_HEIGHT / 2 + titleMetrics.getAscent() / 2 - 2);

            // 正文：按"终端列"逐字符定位，保证中英文混排的棋盘/表格严格对齐
            g.setFont(bodyFont);
            g.setColor(TEXT);
            int baseline = PADDING + TITLE_BAR_HEIGHT + bodyMetrics.getAscent();
            for (String line : safeLines) {
                if (!line.isEmpty()) {
                    drawAligned(g, line, PADDING, baseline, charWidth);
                }
                baseline += lineHeight;
            }
        } finally {
            g.dispose();
        }
        return image;
    }

    /** 按终端列宽逐字符绘制：ASCII 占 1 列，CJK/全角占 2 列。 */
    private static void drawAligned(Graphics2D g, String line, int startX, int baseline, int charWidth) {
        int cursor = startX;
        for (int i = 0; i < line.length(); ) {
            int codePoint = line.codePointAt(i);
            String glyph = new String(Character.toChars(codePoint));
            g.drawString(glyph, cursor, baseline);
            cursor += (isWide(codePoint) ? 2 : 1) * charWidth;
            i += Character.charCount(codePoint);
        }
    }

    /** 选择第一个能完整显示样本的字体（CJK 字体在等宽环境中通常也满足对齐需求）。 */
    private static Font pickFont(String sample, int style, int size) {
        String[] candidates = {"NSimSun", "SimSun", "Microsoft YaHei", "MS Gothic",
                "Noto Sans Mono CJK SC", "Monospaced", "Dialog"};
        for (String name : candidates) {
            Font font = new Font(name, style, size);
            if (font.getFamily(Locale.ROOT).equalsIgnoreCase("Dialog") && !name.equals("Dialog")) {
                continue;
            }
            if (font.canDisplayUpTo(sample) < 0) {
                return font;
            }
        }
        return new Font("Microsoft YaHei", style, size);
    }

    private static FontMetrics measure(Font font) {
        BufferedImage probe = new BufferedImage(4, 4, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = probe.createGraphics();
        try {
            return g.getFontMetrics(font);
        } finally {
            g.dispose();
        }
    }

    /** 把极少数字体缺失的装饰字符替换为等价字符，避免截图出现方框。 */
    private static String sanitize(String line) {
        return line.replace('✔', '√').replace('✅', '√');
    }

    /** 按终端显示宽度计算列数（CJK 记 2 列）。 */
    private static int displayWidth(String text) {
        int width = 0;
        for (int i = 0; i < text.length(); ) {
            int codePoint = text.codePointAt(i);
            width += isWide(codePoint) ? 2 : 1;
            i += Character.charCount(codePoint);
        }
        return width;
    }

    private static boolean isWide(int codePoint) {
        return (codePoint >= 0x1100 && codePoint <= 0x115F)
                || (codePoint >= 0x2E80 && codePoint <= 0x9FFF)
                || (codePoint >= 0xA000 && codePoint <= 0xA4CF)
                || (codePoint >= 0xAC00 && codePoint <= 0xD7A3)
                || (codePoint >= 0xF900 && codePoint <= 0xFAFF)
                || (codePoint >= 0xFE30 && codePoint <= 0xFE4F)
                || (codePoint >= 0xFF00 && codePoint <= 0xFF60)
                || (codePoint >= 0xFFE0 && codePoint <= 0xFFE6)
                || (codePoint >= 0x20000 && codePoint <= 0x3FFFD);
    }
}
