package com.farm.trace.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farm.trace.entity.TraceRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TraceRecordMapper extends BaseMapper<TraceRecord> {
}
