package com.egrand.sweetdata.core.provider.repository.dto;

import lombok.Data;

/**
 * 资源库目录基础信息DTO
 */
@Data
public class RepositoryCategoryBaseDTO {

    /**
     * 资源库ID
     */
    private String repId;

    /**
     * 目录ID
     */
    private String dirId;
}
