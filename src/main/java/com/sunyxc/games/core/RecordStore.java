/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 游戏记录仓库：负责 {@code data/records.json} 的加载、追加与保存。
 *
 * <p>实现要点：</p>
 * <ul>
 *   <li>写入采用"临时文件 + 原子替换"，避免程序中途退出留下半截 JSON；</li>
 *   <li>读取到损坏文件时自动备份为 {@code records.corrupt-时间戳.json} 并重建，
 *       而不是让程序崩溃——这是面向真实使用的容错设计；</li>
 *   <li>保存失败不会中断游戏，只在 {@link #lastSaveError()} 中留下原因。</li>
 * </ul>
 */
public class RecordStore {

    private static final int FORMAT_VERSION = 1;
    private static final DateTimeFormatter FILE_TIME = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    private static final String FILE_NAME = "records.json";

    private final Path file;
    private final List<GameRecord> records = new ArrayList<>();

    private String loadWarning;
    private String lastSaveError;

    /** 指定记录文件路径；文件不存在时视为空仓库。 */
    public RecordStore(Path file) {
        this.file = Objects.requireNonNull(file, "file").toAbsolutePath().normalize();
        load();
    }

    /**
     * 默认仓库：工作目录下的 {@code data/records.json}。
     * 可用系统属性 {@code -Dsunyxc.data.dir=...} 覆盖数据目录。
     */
    public static RecordStore defaultStore() {
        String directory = System.getProperty("sunyxc.data.dir", "data");
        return new RecordStore(Paths.get(directory, FILE_NAME));
    }

    /** 记录文件路径。 */
    public Path file() {
        return file;
    }

    /** 全部记录（只读快照，按追加顺序）。 */
    public synchronized List<GameRecord> records() {
        return Collections.unmodifiableList(new ArrayList<>(records));
    }

    /** 加载时是否发生过自动恢复（供界面提示用户）。 */
    public String loadWarning() {
        return loadWarning;
    }

    /** 最近一次保存失败的原因；没有失败时为 {@code null}。 */
    public String lastSaveError() {
        return lastSaveError;
    }

    /** 追加一局记录并立即持久化。 */
    public synchronized void add(GameRecord record) {
        Objects.requireNonNull(record, "record");
        records.add(record);
        save();
    }

    /** 清空所有记录并持久化（统计菜单中的"清空记录"使用）。 */
    public synchronized void clear() {
        records.clear();
        save();
    }

    // ------------------------------------------------------------------
    // 加载与保存
    // ------------------------------------------------------------------

    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        try {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            if (text.trim().isEmpty()) {
                return;
            }
            Map<String, Object> root = Json.parseObject(text);
            Object rawRecords = root.get("records");
            if (!(rawRecords instanceof List)) {
                throw new IllegalArgumentException("records 字段缺失或不是数组");
            }
            List<GameRecord> loaded = new ArrayList<>();
            for (Object item : (List<?>) rawRecords) {
                if (!(item instanceof Map)) {
                    throw new IllegalArgumentException("records 数组元素不是对象");
                }
                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) item;
                loaded.add(GameRecord.fromMap(map));
            }
            records.clear();
            records.addAll(loaded);
        } catch (IOException | RuntimeException e) {
            backupCorruptFile();
            records.clear();
            loadWarning = "记录文件损坏，已备份并重建：" + e.getMessage();
        }
    }

    private void backupCorruptFile() {
        try {
            if (!Files.exists(file)) {
                return;
            }
            Path backup = file.resolveSibling("records.corrupt-"
                    + LocalDateTime.now().format(FILE_TIME) + ".json");
            Files.move(file, backup, StandardCopyOption.REPLACE_EXISTING);
            loadWarning = "记录文件已备份到 " + backup.getFileName();
        } catch (IOException e) {
            loadWarning = "记录文件损坏且备份失败：" + e.getMessage();
        }
    }

    private void save() {
        try {
            Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Map<String, Object> root = new LinkedHashMap<>();
            root.put("version", FORMAT_VERSION);
            List<Map<String, Object>> items = new ArrayList<>();
            for (GameRecord record : records) {
                items.add(record.toMap());
            }
            root.put("records", items);
            String json = Json.toJson(root);

            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temp, json, StandardCharsets.UTF_8);
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomicFailure) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
            lastSaveError = null;
        } catch (IOException e) {
            lastSaveError = e.getMessage();
        }
    }
}
