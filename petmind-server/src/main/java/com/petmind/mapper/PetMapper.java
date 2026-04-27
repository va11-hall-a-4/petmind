package com.petmind.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petmind.entity.Pet;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PetMapper extends BaseMapper<Pet> {
}
