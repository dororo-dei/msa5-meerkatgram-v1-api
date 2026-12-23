package com.meerkatgram.v1.domain.post.response;

import com.meerkatgram.v1.domain.post.entity.Post;

public record PostListItemResponseDTO (
    Long id,
    String image
){
    // 정적 팩토리 메소드 - static - 인스턴스화하지않아도 바로 사용 가능
    public static PostListItemResponseDTO from(Post post) {
        return new PostListItemResponseDTO(post.getId(), post.getImage());
    }
}

// 위의 레코드로 작성된 코드는 아래와 같은 Class 입니다.
// public class PostListItemResponseDTO {
//     private Long id;
//     private String image;
//
//     public PostListItemResponseDTO(Long id, String image) {
//         this.id = id;
//         this.image = image;
//     }
//
//     public Long id() {
//         return id;
//     }
//
//     public String image() {
//         return image;
//     }
// }