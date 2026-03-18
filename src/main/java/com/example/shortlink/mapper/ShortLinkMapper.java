package com.example.shortlink.mapper;

import org.springframework.stereotype.Repository;
import com.example.shortlink.entity.ShortLink;
import org.apache.ibatis.annotations.*;

@Mapper
@Repository
public interface ShortLinkMapper {

    @Insert("INSERT INTO short_link(original_url, short_code, visit_count) VALUES(#{originalUrl}, #{shortCode}, 0)")
    void insert(ShortLink shortLink);

    @Select("SELECT id, original_url AS originalUrl, short_code AS shortCode, " +
            "created_at AS createdAt, expire_at AS expireAt, visit_count AS visitCount " +
            "FROM short_link WHERE short_code = #{shortCode}")
    ShortLink selectByShortCode(String shortCode);

    @Update("UPDATE short_link SET visit_count = #{visitCount} WHERE id = #{id}")
    void updateVisitCount(ShortLink shortLink);
}