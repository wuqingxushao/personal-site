package com.personalsite.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.personalsite.domain.entity.TagEntity;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TagMapper extends BaseMapper<TagEntity> {

    @Select("""
            SELECT t.name FROM tags t
            INNER JOIN project_tags pt ON pt.tag_id = t.id
            WHERE pt.project_id = #{projectId} AND t.deleted = 0
            ORDER BY t.name
            """)
    List<String> findNamesByProjectId(@Param("projectId") Long projectId);

    @Select("""
            SELECT t.name FROM tags t
            INNER JOIN post_tags pt ON pt.tag_id = t.id
            WHERE pt.post_id = #{postId} AND t.deleted = 0
            ORDER BY t.name
            """)
    List<String> findNamesByPostId(@Param("postId") Long postId);

    @Delete("DELETE FROM project_tags WHERE project_id = #{projectId}")
    void deleteProjectTagLinks(@Param("projectId") Long projectId);

    @Delete("DELETE FROM post_tags WHERE post_id = #{postId}")
    void deletePostTagLinks(@Param("postId") Long postId);

    @Insert("INSERT INTO project_tags (project_id, tag_id) VALUES (#{projectId}, #{tagId})")
    void insertProjectTag(@Param("projectId") Long projectId, @Param("tagId") Long tagId);

    @Insert("INSERT INTO post_tags (post_id, tag_id) VALUES (#{postId}, #{tagId})")
    void insertPostTag(@Param("postId") Long postId, @Param("tagId") Long tagId);
}
