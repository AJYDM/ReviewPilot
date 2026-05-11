package com.reviewpilot.module.template.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TemplateSaveDTO {

    @NotBlank
    private String title;

    @NotBlank
    private String content;

    private String style;
    private String category;
}
