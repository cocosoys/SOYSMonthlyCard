package soys.soysmonthlycard.util;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 领取审计日志的统一切尾读取器。
 *
 * <p><b>为什么需要它</b>：审计日志只有一份（{@code settings.audit.file}），但历史上
 * 有两个读取口径——用户后台 {@code GET /admin/logs} 写死取末尾 500 行，
 * ERP {@code GET /soysmonthlycard/stat/logs} 用 200 默认 / 2000 上限。
 * 同一份文件两个页面看到的内容长度不同，属口径分裂。此类收敛为唯一口径。</p>
 */
public final class AuditLogTail {

    /** 未指定时的默认返回行数。 */
    public static final int DEFAULT_LINES = 200;

    /** 单次最多返回行数（防止整份日志打爆响应）。 */
    public static final int MAX_LINES = 2000;

    private AuditLogTail() {
    }

    /**
     * 归一化请求行数：null / 非正数 → {@link #DEFAULT_LINES}；超过上限 → {@link #MAX_LINES}。
     */
    public static int resolve(Integer requested) {
        if (requested == null || requested <= 0) {
            return DEFAULT_LINES;
        }
        return Math.min(requested, MAX_LINES);
    }

    /**
     * 读取文件末尾 {@code lines} 行（文件不存在返回空列表）。
     *
     * @param file  日志文件
     * @param lines 已归一化的行数（见 {@link #resolve(Integer)}）
     * @return 末尾若干行；文件不存在或为空时返回不可变空列表
     * @throws IOException 读取失败（调用方决定转 AjaxResult 错误还是 WebException）
     */
    public static List<String> tail(File file, int lines) throws IOException {
        if (file == null || !file.exists() || !file.isFile()) {
            return Collections.emptyList();
        }
        List<String> all = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
        if (all.isEmpty()) {
            return Collections.emptyList();
        }
        int size = Math.max(1, Math.min(lines, MAX_LINES));
        int from = Math.max(0, all.size() - size);
        return new ArrayList<>(all.subList(from, all.size()));
    }
}
