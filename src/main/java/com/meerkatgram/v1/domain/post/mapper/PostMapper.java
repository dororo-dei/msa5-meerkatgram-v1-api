package com.meerkatgram.v1.domain.post.mapper;

import com.meerkatgram.v1.domain.post.entity.Post;
import com.meerkatgram.v1.domain.post.entity.PostWithAuthor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface PostMapper {
    // 삭제되지 않은 게시글 목록 조회
    List<Post> pagination(@Param("offset") int offset, @Param("limit") int limit);

    // 삭제되지 않은 게시글(작성자 정보 포함) 조회
    // Optional - 값이 없을 가능성을 반환 타입에 명시하여 개발자가 이를 고려하도록 유도하는 클래스
    // @Param을 적지않아도되지만 안전을위해 명확하게 지정해줌
    Optional<PostWithAuthor> findWithAuthorById(@Param("id") Long id);
}
