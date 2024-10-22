package com.egrand.sweetdata.web.controller;

import com.egrand.sweetdata.core.enums.*;
import com.egrand.sweetdata.core.interceptor.Result;
import com.egrand.sweetdata.core.utils.DatabaseUtil;
import com.egrand.sweetdata.core.utils.EnumUtil;
import com.egrand.sweetdata.core.provider.execute.enums.RunTypeEnum;
import com.egrand.sweetdata.web.model.entity.DatabaseAccessType;
import com.egrand.sweetdata.web.model.entity.DatabaseType;
import com.egrand.sweetdata.web.service.DatabaseAccessTypeService;
import com.egrand.sweetdata.web.service.DatabaseTypeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Api(tags = "统一枚举API")
@RequestMapping("/sweetData/enum")
@RestController
public class EnumsController {

    @Autowired
    DatabaseTypeService databaseTypeService;

    @Autowired
    DatabaseAccessTypeService databaseAccessTypeService;

    /**
     * 运行状态枚举类
     *
     * @return {@link Result}
     */
    @ApiOperation(value = "运行状态枚举类")
    @GetMapping("/runStatus")
    Result<List<EnumInfoDTO>> runStatus() {
        return Result.ok(EnumUtil.getEnumInfo(RunStatusEnum.values()));
    }

    /**
     * 脚本运行类型枚举类
     *
     * @return {@link Result}
     */
    @ApiOperation(value = "脚本运行类型枚举类")
    @GetMapping("/runType")
    Result<List<EnumInfoDTO>> runType() {
        return Result.ok(EnumUtil.getEnumInfo(RunTypeEnum.values()));
    }

    /**
     * 日志级别枚举
     *
     * @return {@link Result}
     */
    @ApiOperation(value = "日志级别枚举")
    @GetMapping("/logLevel")
    Result<List<EnumInfoDTO>> logLevel() {
        return Result.ok(EnumUtil.getEnumInfo(LogLevelEnum.values()));
    }

    /**
     * 资源库类型枚举
     *
     * @return {@link Result}
     */
    @ApiOperation(value = "资源库类型枚举")
    @GetMapping("/repositoryType")
    Result<List<EnumInfoDTO>> repositoryType() {
        return Result.ok(EnumUtil.getEnumInfo(RepTypeEnum.values()));
    }

    /**
     * 数据模型类型枚举
     *
     * @return {@link Result}
     */
    @ApiOperation(value = "数据模型类型枚举")
    @GetMapping("/modelType")
    Result<List<EnumInfoDTO>> modelType() {
        return Result.ok(EnumUtil.getEnumInfo(ModelTypeEnum.values()));
    }

    /**
     * 数据库字段类型枚举
     *
     * @return {@link Result}
     */
    @ApiOperation(value = "数据库字段类型枚举")
    @GetMapping("/databaseFieldType")
    Result<List<EnumInfoDTO>> databaseFieldType() {
        List<EnumInfoDTO> enumInfoDTOList = new ArrayList<>();
        for (String fieldTypeCode : DatabaseUtil.fieldTypeCodes) {
            EnumInfoDTO enumInfoDTO = new EnumInfoDTO();
            enumInfoDTO.setCode(fieldTypeCode);
            enumInfoDTO.setValue(fieldTypeCode);
            enumInfoDTOList.add(enumInfoDTO);
        }
        return Result.ok(enumInfoDTOList);
    }

    /**
     * 数据库访问类型枚举
     *
     * @return {@link Result}
     */
    @ApiOperation(value = "数据库访问类型枚举")
    @GetMapping("/databaseAccessType")
    Result<List<EnumInfoDTO>> databaseAccessType() {
        List<DatabaseAccessType> databaseAccessTypeList = databaseAccessTypeService.list();
        List<EnumInfoDTO> collect = databaseAccessTypeList.stream().map(databaseAccessType -> {
            EnumInfoDTO dto = new EnumInfoDTO();
            dto.setCode(databaseAccessType.getCode());
            dto.setValue(databaseAccessType.getDescription());
            return dto;
        }).collect(Collectors.toList());
        return Result.ok(collect);
    }

    /**
     * 数据库类型列表
     *
     * @return {@link Result}
     */
    @ApiOperation(value = "数据库类型列表")
    @GetMapping("/databaseType")
    Result<List<EnumInfoDTO>> databaseType() {
        List<DatabaseType> dbTypeList = databaseTypeService.list();
        List<EnumInfoDTO> collect = dbTypeList.stream().map(databaseTypeRes -> {
            EnumInfoDTO dto = new EnumInfoDTO();
            dto.setCode(databaseTypeRes.getCode());
            dto.setValue(databaseTypeRes.getDescription());
            return dto;
        }).collect(Collectors.toList());
        return Result.ok(collect);
    }
}
