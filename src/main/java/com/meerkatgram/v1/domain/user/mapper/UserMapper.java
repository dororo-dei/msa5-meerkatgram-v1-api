package com.meerkatgram.v1.domain.user.mapper;

import com.meerkatgram.v1.domain.user.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Optional;

@Mapper
public interface UserMapper {
    Optional<User> findByEmail(@Param("email") String email);

    Optional<User> findByEmailWithDeleted(@Param("email") String email);

    Optional<User> findByNicknameWithDeleted(@Param("nickname") String nickname);

    Optional<User> findById(@Param("id") long id);

    int insert(User user);

    // null이 오면 안되는 이유 업데이트 하기위한 쿼리문에 반드시 있어야하기 때문 => long 사용(알아서 Long->long)
    int updateRefreshToken(@Param("id") long id, @Param("refreshToken") String refreshToken);

    int rotateRefreshToken(
      @Param("id") long id,
      @Param("oldRefreshToken") String oldRefreshToken,
      @Param("newRefreshToken") String newRefreshToken
    );
}
