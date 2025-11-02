package com.test.bigevent.pojo.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
public class ActivityQueryDTO {
        private String title;
        private Integer category;
        private Integer isHot;
        private Date startTime;
        private Date endTime;
}