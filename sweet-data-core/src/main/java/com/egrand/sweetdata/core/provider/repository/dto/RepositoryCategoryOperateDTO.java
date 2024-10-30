package com.egrand.sweetdata.core.provider.repository.dto;

import lombok.Data;

/**
 * 资源库目录操作信息DTO
 */
@Data
public class RepositoryCategoryOperateDTO extends RepositoryCategoryBaseDTO {

    /**
     * 名称
     */
    private String name;
}
