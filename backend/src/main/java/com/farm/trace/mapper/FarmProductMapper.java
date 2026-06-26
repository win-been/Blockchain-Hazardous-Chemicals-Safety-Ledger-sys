package com.farm.trace.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farm.trace.entity.FarmProduct;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FarmProductMapper extends BaseMapper<FarmProduct> {
}
