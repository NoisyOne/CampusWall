package com.oddfar.campus.business.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class TestDTO {
    @NotNull(message = "name 不能为空")
    private String name;

    @NotNull(message = "id 不能为空")
    private String id;
}
