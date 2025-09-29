package com.bt.wuziqi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bt.wuziqi.entity.UserInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface UserMapper extends BaseMapper<UserInfo> {
}
