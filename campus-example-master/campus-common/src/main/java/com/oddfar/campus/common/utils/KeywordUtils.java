package com.oddfar.campus.common.utils;

import cn.hutool.core.util.StrUtil;
import com.hankcs.hanlp.HanLP;
import com.hankcs.hanlp.seg.common.Term;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 关键词处理工具类
 * 支持分词、去重、清洗等操作
 */
public class KeywordUtils {

    // 定义分隔符正则表达式，包括空格、逗号、分号、顿号等
    private static final Pattern SEPARATOR_PATTERN = Pattern.compile("[\\s,，、;；]+");
    
    // 常见的无效词/停用词
    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
        "的", "了", "在", "是", "我", "有", "和", "就", "不", "人", "都", "一", "一个", "上", "也", "很", "到", "说", "要", "去", "你", "会", "着", "没有", "看", "好", "自己", "这"
    ));

    /**
     * 按分隔符拆分关键词
     * @param keyword 原始关键词
     * @return 拆分后的关键词列表
     */
    public static List<String> splitKeywords(String keyword) {
        if (StrUtil.isBlank(keyword)) {
            return new ArrayList<>();
        }
        
        // 使用正则表达式按分隔符拆分
        String[] parts = SEPARATOR_PATTERN.split(keyword.trim());
        List<String> result = new ArrayList<>();
        
        for (String part : parts) {
            String trimmed = part.trim();
            if (StrUtil.isNotBlank(trimmed)) {
                result.add(trimmed);
            }
        }
        
        return result;
    }
    
    /**
     * 对关键词列表进行分词处理
     * @param keywords 关键词列表
     * @return 分词后的关键词列表
     */
    public static List<String> segmentKeywords(List<String> keywords) {
        List<String> result = new ArrayList<>();
        for (String keyword : keywords) {
            // 使用HanLP进行分词
            List<Term> termList = HanLP.segment(keyword);
            for (Term term : termList) {
                result.add(term.word);
            }
        }
        return result;
    }
    
    /**
     * 清洗关键词，去除无效词和过短的词
     * @param keywords 关键词列表
     * @return 清洗后的关键词列表
     */
    public static List<String> cleanKeywords(List<String> keywords) {
        return keywords.stream()
                .filter(keyword -> StrUtil.isNotBlank(keyword)) // 过滤空值
                .filter(keyword -> keyword.length() > 1 || keyword.matches("[a-zA-Z]+")) // 过滤单字符（除非是英文字母）
                .filter(keyword -> !STOP_WORDS.contains(keyword)) // 过滤停用词
                .filter(keyword -> !isNumeric(keyword)) // 过滤纯数字
                .distinct() // 去重
                .collect(Collectors.toList());
    }
    
    /**
     * 判断字符串是否为纯数字
     * @param str 字符串
     * @return 是否为纯数字
     */
    private static boolean isNumeric(String str) {
        if (StrUtil.isBlank(str)) {
            return false;
        }
        return str.matches("\\d+");
    }
    
    /**
     * 完整的关键词处理流程：拆分 -> 分词 -> 清洗 -> 去重
     * @param keyword 原始关键词
     * @return 处理后的关键词列表
     */
    public static List<String> processKeywords(String keyword) {
        // 1. 按分隔符拆分
        List<String> splitKeywords = splitKeywords(keyword);
        
        // 2. 分词处理
        List<String> segmentedKeywords = segmentKeywords(splitKeywords);
        
        // 3. 清洗和去重
        List<String> cleanedKeywords = cleanKeywords(segmentedKeywords);
        
        return cleanedKeywords;
    }
}