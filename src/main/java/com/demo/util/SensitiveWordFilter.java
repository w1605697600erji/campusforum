package com.demo.util;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 敏感词过滤工具类
 */
public class SensitiveWordFilter {

    // 敏感词库（实际项目可从数据库或配置文件加载）
    private static final Set<String> SENSITIVE_WORDS = new HashSet<>(Arrays.asList(
        // 违法类
        "赌博", "毒品", "枪支", "炸弹", "色情",
        // 侮辱类
        "傻逼", "操你", "去死", "混蛋",
        // 广告类
        "代考", "作弊", "刷单", "兼职日赚",
        // 政治敏感
        "反动", "分裂"
    ));

    /**
     * 检查内容是否包含敏感词
     * @param content 待检查内容
     * @return 如果包含敏感词返回 true
     */
    public static boolean containsSensitiveWord(String content) {
        if (content == null || content.isEmpty()) {
            return false;
        }
        String lowerContent = content.toLowerCase();
        for (String word : SENSITIVE_WORDS) {
            if (lowerContent.contains(word.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取命中的敏感词（用于提示用户）
     * @param content 待检查内容
     * @return 命中的第一个敏感词，没有则返回 null
     */
    public static String getMatchedWord(String content) {
        if (content == null || content.isEmpty()) {
            return null;
        }
        String lowerContent = content.toLowerCase();
        for (String word : SENSITIVE_WORDS) {
            if (lowerContent.contains(word.toLowerCase())) {
                return word;
            }
        }
        return null;
    }
}
