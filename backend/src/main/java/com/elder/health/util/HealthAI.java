package com.elder.health.util;

import java.util.Map;

/**
 * AI健康分析工具类 — 对应前端的 aiBP / aiGlu / aiHR / aiBMI
 */
public class HealthAI {

    public record AnalysisResult(String status, String color, String icon, String advice) {}

    public static AnalysisResult analyzeBP(int systolic, int diastolic) {
        if (systolic < 90 || diastolic < 60)
            return new AnalysisResult("偏低", "#f39c12", "⚠️", "血压偏低，建议适当增加盐分摄入，避免突然站立，头晕请及时就医。");
        if (systolic <= 120 && diastolic <= 80)
            return new AnalysisResult("正常", "#2e7d32", "✅", "血压处于理想范围，请继续保持健康生活方式，规律作息。");
        if (systolic <= 139 || diastolic <= 89)
            return new AnalysisResult("正常偏高", "#f39c12", "⚠️", "血压略高，建议低盐饮食(每日<5g)，适当运动，保持情绪稳定。");
        return new AnalysisResult("偏高", "#e74c3c", "🚨", "血压偏高！请立即休息，减少高盐高脂饮食，按时服降压药，如持续偏高请就医。");
    }

    public static AnalysisResult analyzeGlucose(double value, String type) {
        if ("空腹".equals(type)) {
            if (value < 3.9) return new AnalysisResult("偏低", "#f39c12", "⚠️", "空腹血糖偏低，建议适当加餐，随身携带糖果。");
            if (value <= 6.1) return new AnalysisResult("正常", "#2e7d32", "✅", "空腹血糖正常，请保持均衡饮食。");
            if (value <= 7.0) return new AnalysisResult("偏高", "#f39c12", "⚠️", "空腹血糖偏高，减少精制糖和淀粉。");
            return new AnalysisResult("异常偏高", "#e74c3c", "🚨", "空腹血糖显著偏高！严格控制饮食，按时服降糖药，尽快复查。");
        }
        if (value <= 7.8) return new AnalysisResult("正常", "#2e7d32", "✅", "餐后血糖正常。");
        if (value <= 11.1) return new AnalysisResult("偏高", "#f39c12", "⚠️", "餐后血糖偏高，减少高糖食物，饭后散步。");
        return new AnalysisResult("异常偏高", "#e74c3c", "🚨", "餐后血糖显著偏高！严格控制饮食，按医嘱用药。");
    }

    public static AnalysisResult analyzeHR(int value) {
        if (value < 60) return new AnalysisResult("心动过缓", "#f39c12", "⚠️", "心率偏低，建议医院检查。");
        if (value <= 100) return new AnalysisResult("正常", "#2e7d32", "✅", "心率正常，保持适度运动和规律作息。");
        return new AnalysisResult("心动过速", "#e74c3c", "🚨", "心率偏快！静坐休息，避免咖啡浓茶，如持续过速请就医。");
    }

    public static AnalysisResult analyzeBMI(double bmi) {
        if (bmi < 18.5) return new AnalysisResult("偏瘦", "#f39c12", "⚠️", "体重偏轻，增加优质蛋白摄入。");
        if (bmi <= 23.9) return new AnalysisResult("正常", "#2e7d32", "✅", "BMI正常，保持均衡饮食和适量运动。");
        if (bmi <= 27.9) return new AnalysisResult("偏胖", "#f39c12", "⚠️", "体重偏重，控制饮食总热量，增加有氧运动。");
        return new AnalysisResult("肥胖", "#e74c3c", "🚨", "体重超标！严格控制饮食，每日运动≥30分钟。");
    }
}
