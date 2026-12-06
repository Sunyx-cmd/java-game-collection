/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.sokoban;

/**
 * 关卡文本格式错误。继承受检异常，强制调用方处理非法关卡。
 */
public class LevelFormatException extends Exception {

    private static final long serialVersionUID = 1L;

    public LevelFormatException(String message) {
        super(message);
    }

    public LevelFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}
