package com.example.aidemo.mapper;

import com.example.aidemo.entity.AiChatContent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AiChatContentMapper {

    @Select("select * from ai_chat_content")
    List<AiChatContent> findAll();
}
