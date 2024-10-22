package com.egrand.sweetdata.web.model.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;

@Data
@ApiModel(description = "数据连接更新DTO")
public class DatabaseUpdateDTO extends DatabaseSaveDTO {
}
