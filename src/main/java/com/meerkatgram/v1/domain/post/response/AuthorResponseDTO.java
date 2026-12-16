package com.meerkatgram.v1.domain.post.response;

import com.meerkatgram.v1.domain.post.entity.Author;

public record AuthorResponseDTO(
    long id,
    String nickname,
    String profile
) {
    public static AuthorResponseDTO from(Author author){
        // `author`가 NULL일 경우, 참조에러가 발생할 수 있으므로, 사전에 NULL 체크를 한다.
        if (author == null) {
            return null;
        }
        return new AuthorResponseDTO(author.getId(), author.getNickname(), author.getProfile());
    }
}

// =>DB에서 조회한 Author 객체를 API 응답에 사용할 AuthorResponseDTO 객체로 변환하는 코드
//   DB에서 가져온 데이터를 프론트엔드에 전달하기 적합한 형태로 바꾸는 거