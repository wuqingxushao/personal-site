package com.personalsite.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.personalsite.domain.entity.MediaEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface MediaMapper extends BaseMapper<MediaEntity> {

    @Select("""
            SELECT (
                (SELECT COUNT(*) FROM projects WHERE cover_media_id = #{id} AND deleted = 0) +
                (SELECT COUNT(*) FROM posts WHERE cover_media_id = #{id} AND deleted = 0) +
                (SELECT COUNT(*) FROM about_profile WHERE avatar_media_id = #{id}) +
                (SELECT COUNT(*) FROM weather_custom_backgrounds WHERE media_id = #{id}) +
                (SELECT COUNT(*) FROM weather_preset_backgrounds WHERE media_id = #{id})
            )
            """)
    int countReferences(@Param("id") Long id);

    /** 作品 / 文章 / 关于页封面或头像引用（不含天气背景） */
    @Select("""
            SELECT (
                (SELECT COUNT(*) FROM projects WHERE cover_media_id = #{id} AND deleted = 0) +
                (SELECT COUNT(*) FROM posts WHERE cover_media_id = #{id} AND deleted = 0) +
                (SELECT COUNT(*) FROM about_profile WHERE avatar_media_id = #{id})
            )
            """)
    int countContentReferences(@Param("id") Long id);
}
