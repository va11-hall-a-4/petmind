package com.petmind.vo;

import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Data
@Builder
public class MedicalReply {
    private String mode;                    // medical/casual
    private String content;                 // 自然语言回复
    
    // 问诊模式专用
    private List<String> possibleCauses;      // 可能原因
    private List<String> homeCare;            // 家庭护理
    private List<String> medicineSuggestions; // 用药建议
    private String medicineWarning;           // 用药警告
    private String medicalLight;              // red/yellow/green
    private String disclaimer;              // 免责声明
    
    private String rawContent;              // 原始AI返回
    private Integer tokensUsed;             // Token消耗

    /**
     * 获取用于保存到数据库的元数据
     */
    public Map<String, Object> getMedicalMeta() {
        if (!"medical".equals(mode)) return null;
        Map<String, Object> meta = new HashMap<>();
        meta.put("possibleCauses", possibleCauses);
        meta.put("homeCare", homeCare);
        meta.put("medicineSuggestions", medicineSuggestions);
        meta.put("medicineWarning", medicineWarning);
        meta.put("medicalLight", medicalLight);
        meta.put("disclaimer", disclaimer);
        return meta;
    }
}
