package com.xmy.studentwork.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChartVO {
    private String title;
    private List<String> xData; // X轴数据 (如日期、公司名)
    private List<Object> yData; // Y轴数据 (数值)
}
