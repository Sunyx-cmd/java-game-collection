/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.test;

import com.sunyxc.games.core.Json;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Json 单元测试：序列化、反序列化、转义与错误处理。
 */
public final class JsonTest {

    @Test
    public void roundTripNestedValues() {
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("version", 1L);
        root.put("name", "推箱子 \"Sokoban\"");
        root.put("enabled", true);
        List<Object> list = new ArrayList<>();
        list.add("a\\b");
        list.add(42L);
        list.add(null);
        root.put("items", list);

        String json = Json.toJson(root);
        Map<String, Object> parsed = Json.parseObject(json);

        Assert.assertEquals("推箱子 \"Sokoban\"", Json.getString(parsed, "name"));
        Assert.assertEquals(1L, Json.getLong(parsed, "version"));
        Assert.assertEquals(Boolean.TRUE, parsed.get("enabled"));
        Assert.assertEquals(3, ((List<?>) parsed.get("items")).size());
        Assert.assertEquals("a\\b", ((List<?>) parsed.get("items")).get(0));
    }

    @Test
    public void escapesControlCharacters() {
        String text = "第一行\n第二行\t制表符\r\n";
        String json = Json.toJson(text);
        Assert.assertTrue(json.contains("\\n"));
        Assert.assertTrue(json.contains("\\t"));
        Assert.assertEquals(text, Json.parse(json));
    }

    @Test
    public void parsesNumbersAndBooleans() {
        Object value = Json.parse("  [1, -2, 3.5, true, false, null]  ");
        List<?> list = (List<?>) value;
        Assert.assertEquals(6, list.size());
        Assert.assertEquals(1L, list.get(0));
        Assert.assertEquals(-2L, list.get(1));
        Assert.assertEquals(3.5, list.get(2));
        Assert.assertEquals(Boolean.TRUE, list.get(3));
        Assert.assertEquals(Boolean.FALSE, list.get(4));
        Assert.assertNull(list.get(5));
    }

    @Test
    public void rejectsMalformedJson() {
        Assert.assertThrows(IllegalArgumentException.class, () -> Json.parse("{bad"));
        Assert.assertThrows(IllegalArgumentException.class, () -> Json.parse("{\"a\": 1,}"));
        Assert.assertThrows(IllegalArgumentException.class, () -> Json.parse("{\"a\": \"未闭合}"));
        Assert.assertThrows(IllegalArgumentException.class, () -> Json.parse(""));
        Assert.assertThrows(IllegalArgumentException.class, () -> Json.parse("[1, 2] 多余"));
    }

    @Test
    public void parseObjectRequiresRootObject() {
        Assert.assertThrows(IllegalArgumentException.class, () -> Json.parseObject("[1,2,3]"));
        Map<String, Object> object = Json.parseObject("{\"a\":1}");
        Assert.assertEquals(1L, Json.getLong(object, "a"));
    }
}
