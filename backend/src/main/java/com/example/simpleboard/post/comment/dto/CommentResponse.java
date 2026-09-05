package com.example.simpleboard.post.comment.dto;

import com.example.simpleboard.post.comment.domain.Comment;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** QueryDSL 이 생성자로 채운다. 필드 순서를 바꾸면 조회 쿼리도 같이 고쳐야 한다. */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentResponse {

    private long postId;
    private long commentId;
    private String content;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Seoul")
    private LocalDateTime postDate;

    private String writer;

    private int likeCount;
    private boolean isDelete;
    private Long parentId; // [추가] 부모 댓글 ID (대댓글 구분용)

    public static CommentResponse from(Comment comment) {
        return CommentResponse.builder()
                .postId(comment.getPost().getPostId())
                .commentId(comment.getCommentId())

                // 삭제된 댓글일 경우 본문 메시지 대체 처리 (Soft 삭제)
                .content(comment.isDelete() ? "삭제된 댓글입니다." : comment.getContent())

                .postDate(comment.getPostDate())

                // 삭제된 댓글일 경우 작성자 표시 안 함 (또는 알수없음)
                .writer(comment.isDelete() ? "" : (comment.getWriter() != null ? comment.getWriter().getUserId() : ""))

                // 진짜 삭제
                .isDelete(comment.isDelete())

                .parentId(comment.getParent() != null ? comment.getParent().getCommentId() : null)
                .build();
    }
}
