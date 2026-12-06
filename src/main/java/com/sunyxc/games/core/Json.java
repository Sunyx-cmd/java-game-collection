/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.core;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 极简 JSON 读写工具（零第三方依赖）。
 *
 * <p>本项目的持久化只需要"对象/数组/字符串/数字/布尔/null"这一 JSON 子集，
 * 因此手写一个递归下降解析器即可：约 200 行代码，不引入 Gson/Jackson 等依赖，
 * 便于在只有 JDK 的教学环境中直接编译运行，也让"无第三方代码"的声明成立。</p>
 *
 * <p>解析结果类型约定：JSON 对象 → {@link LinkedHashMap}，
 * 数组 → {@link ArrayList}，整数 → {@link Long}，小数 → {@link Double}，
 * 字符串 → {@link String}，布尔 → {@link Boolean}，null → {@code null}。</p>
 */
public final class Json {

    private Json() {
        // 工具类，禁止实例化
    }

    // ------------------------------------------------------------------
    // 序列化
    // ------------------------------------------------------------------

    /** 把 Map/List/String/Number/Boolean/null 序列化为 JSON 文本。 */
    public static String toJson(Object value) {
        StringBuilder builder = new StringBuilder();
        writeValue(value, builder);
        return builder.toString();
    }

    /** 转义并加引号，结果可直接拼接到 JSON 文本中。 */
    public static String quote(String text) {
        StringBuilder builder = new StringBuilder();
        writeString(text, builder);
        return builder.toString();
    }

    private static void writeValue(Object value, StringBuilder out) {
        if (value == null) {
            out.append("null");
        } else if (value instanceof String) {
            writeString((String) value, out);
        } else if (value instanceof Boolean || value instanceof Integer
                || value instanceof Long || value instanceof Short || value instanceof Byte) {
            out.append(value);
        } else if (value instanceof Number) {
            out.append(value);
        } else if (value instanceof Map) {
            writeMap((Map<?, ?>) value, out);
        } else if (value instanceof Iterable) {
            writeIterable((Iterable<?>) value, out);
        } else {
            throw new IllegalArgumentException("不支持的 JSON 值类型: " + value.getClass().getName());
        }
    }

    private static void writeMap(Map<?, ?> map, StringBuilder out) {
        out.append('{');
        boolean first = true;
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (!first) {
                out.append(',');
            }
            first = false;
            writeString(String.valueOf(entry.getKey()), out);
            out.append(':');
            writeValue(entry.getValue(), out);
        }
        out.append('}');
    }

    private static void writeIterable(Iterable<?> values, StringBuilder out) {
        out.append('[');
        Iterator<?> iterator = values.iterator();
        boolean first = true;
        while (iterator.hasNext()) {
            if (!first) {
                out.append(',');
            }
            first = false;
            writeValue(iterator.next(), out);
        }
        out.append(']');
    }

    private static void writeString(String text, StringBuilder out) {
        out.append('"');
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"':
                    out.append("\\\"");
                    break;
                case '\\':
                    out.append("\\\\");
                    break;
                case '\n':
                    out.append("\\n");
                    break;
                case '\r':
                    out.append("\\r");
                    break;
                case '\t':
                    out.append("\\t");
                    break;
                case '\b':
                    out.append("\\b");
                    break;
                case '\f':
                    out.append("\\f");
                    break;
                default:
                    if (c < 0x20) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
            }
        }
        out.append('"');
    }

    // ------------------------------------------------------------------
    // 反序列化
    // ------------------------------------------------------------------

    /** 解析任意 JSON 值。 */
    public static Object parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("JSON 文本不能为 null");
        }
        Parser parser = new Parser(text);
        Object value = parser.parseValue();
        parser.skipWhitespace();
        if (!parser.atEnd()) {
            throw parser.error("JSON 末尾存在多余内容");
        }
        return value;
    }

    /** 解析 JSON 对象并保证根节点是对象。 */
    public static Map<String, Object> parseObject(String text) {
        Object value = parse(text);
        if (!(value instanceof Map)) {
            throw new IllegalArgumentException("JSON 根节点不是对象");
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> object = (Map<String, Object>) value;
        return object;
    }

    /** 从对象中读取字符串字段。 */
    public static String getString(Map<String, Object> object, String key) {
        Object value = object.get(key);
        if (value == null) {
            return null;
        }
        if (!(value instanceof String)) {
            throw new IllegalArgumentException("字段 " + key + " 不是字符串");
        }
        return (String) value;
    }

    /** 从对象中读取长整数字段，缺失时抛出异常。 */
    public static long getLong(Map<String, Object> object, String key) {
        Object value = object.get(key);
        if (!(value instanceof Number)) {
            throw new IllegalArgumentException("字段 " + key + " 不是数字");
        }
        return ((Number) value).longValue();
    }

    /** 从对象中读取整数字段，缺失时返回默认值。 */
    public static int getInt(Map<String, Object> object, String key, int defaultValue) {
        Object value = object.get(key);
        if (value == null) {
            return defaultValue;
        }
        if (!(value instanceof Number)) {
            throw new IllegalArgumentException("字段 " + key + " 不是数字");
        }
        return ((Number) value).intValue();
    }

    private static final class Parser {

        private final String text;
        private int index;

        Parser(String text) {
            this.text = text;
        }

        boolean atEnd() {
            return index >= text.length();
        }

        void skipWhitespace() {
            while (index < text.length() && Character.isWhitespace(text.charAt(index))) {
                index++;
            }
        }

        Object parseValue() {
            skipWhitespace();
            if (atEnd()) {
                throw error("意外结束：缺少值");
            }
            char c = text.charAt(index);
            switch (c) {
                case '{':
                    return parseObjectNode();
                case '[':
                    return parseArrayNode();
                case '"':
                    return parseStringNode();
                case 't':
                    expectLiteral("true");
                    return Boolean.TRUE;
                case 'f':
                    expectLiteral("false");
                    return Boolean.FALSE;
                case 'n':
                    expectLiteral("null");
                    return null;
                default:
                    if (c == '-' || (c >= '0' && c <= '9')) {
                        return parseNumberNode();
                    }
                    throw error("非法字符 '" + c + "'");
            }
        }

        private Map<String, Object> parseObjectNode() {
            expect('{');
            Map<String, Object> object = new LinkedHashMap<>();
            skipWhitespace();
            if (peek() == '}') {
                index++;
                return object;
            }
            while (true) {
                skipWhitespace();
                String key = parseStringNode();
                skipWhitespace();
                expect(':');
                Object value = parseValue();
                object.put(key, value);
                skipWhitespace();
                char c = peek();
                if (c == ',') {
                    index++;
                } else if (c == '}') {
                    index++;
                    return object;
                } else {
                    throw error("对象中缺少 ',' 或 '}'");
                }
            }
        }

        private List<Object> parseArrayNode() {
            expect('[');
            List<Object> list = new ArrayList<>();
            skipWhitespace();
            if (peek() == ']') {
                index++;
                return list;
            }
            while (true) {
                list.add(parseValue());
                skipWhitespace();
                char c = peek();
                if (c == ',') {
                    index++;
                } else if (c == ']') {
                    index++;
                    return list;
                } else {
                    throw error("数组中缺少 ',' 或 ']'");
                }
            }
        }

        private String parseStringNode() {
            expect('"');
            StringBuilder builder = new StringBuilder();
            while (true) {
                if (atEnd()) {
                    throw error("字符串未闭合");
                }
                char c = text.charAt(index++);
                if (c == '"') {
                    return builder.toString();
                }
                if (c != '\\') {
                    builder.append(c);
                    continue;
                }
                if (atEnd()) {
                    throw error("转义序列不完整");
                }
                char escaped = text.charAt(index++);
                switch (escaped) {
                    case '"':
                        builder.append('"');
                        break;
                    case '\\':
                        builder.append('\\');
                        break;
                    case '/':
                        builder.append('/');
                        break;
                    case 'b':
                        builder.append('\b');
                        break;
                    case 'f':
                        builder.append('\f');
                        break;
                    case 'n':
                        builder.append('\n');
                        break;
                    case 'r':
                        builder.append('\r');
                        break;
                    case 't':
                        builder.append('\t');
                        break;
                    case 'u':
                        if (index + 4 > text.length()) {
                            throw error("\\u 转义不完整");
                        }
                        String hex = text.substring(index, index + 4);
                        try {
                            builder.append((char) Integer.parseInt(hex, 16));
                        } catch (NumberFormatException e) {
                            throw error("非法的 \\u 转义: " + hex);
                        }
                        index += 4;
                        break;
                    default:
                        throw error("未知转义字符 '\\" + escaped + "'");
                }
            }
        }

        private Object parseNumberNode() {
            int start = index;
            if (peek() == '-') {
                index++;
            }
            while (!atEnd() && isNumberChar(text.charAt(index))) {
                index++;
            }
            String raw = text.substring(start, index);
            try {
                if (raw.indexOf('.') >= 0 || raw.indexOf('e') >= 0 || raw.indexOf('E') >= 0) {
                    return Double.parseDouble(raw);
                }
                return Long.parseLong(raw);
            } catch (NumberFormatException e) {
                throw error("非法数字: " + raw);
            }
        }

        private boolean isNumberChar(char c) {
            return (c >= '0' && c <= '9') || c == '.' || c == 'e' || c == 'E' || c == '+' || c == '-';
        }

        private void expectLiteral(String literal) {
            if (!text.startsWith(literal, index)) {
                throw error("期望 '" + literal + "'");
            }
            index += literal.length();
        }

        private void expect(char expected) {
            if (atEnd() || text.charAt(index) != expected) {
                throw error("期望 '" + expected + "'");
            }
            index++;
        }

        private char peek() {
            return atEnd() ? '\0' : text.charAt(index);
        }

        IllegalArgumentException error(String message) {
            return new IllegalArgumentException("JSON 解析失败（位置 " + index + "）: " + message);
        }
    }
}
