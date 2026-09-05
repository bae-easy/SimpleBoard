package com.example.simpleboard.post.comment.service;

import com.example.simpleboard.account.user.domain.User;
import com.example.simpleboard.account.user.service.LoginService;
import com.example.simpleboard.common.response.message.CommentMessage;
import com.example.simpleboard.post.comment.domain.Comment;
import com.example.simpleboard.post.comment.dto.CommentRequest;
import com.example.simpleboard.post.comment.dto.CommentResponse;
import com.example.simpleboard.post.comment.exception.CommentException;
import com.example.simpleboard.post.comment.repository.CommentRepository;
import com.example.simpleboard.post.post.domain.Post;
import com.example.simpleboard.post.post.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostService postService;
    private final LoginService loginService;

    // 댓글 목록 조회
    public List<CommentResponse> getComments(long postId) {
        List<Comment> comments = commentRepository.findCommentsByPostId(postId);

        return comments.stream()
                .map(CommentResponse::from)
                .collect(Collectors.toList());
    }

    // 댓글 / 대댓글 등록
    @Transactional
    public void addComment(CommentRequest request, String userId) {
        Post post = postService.findAlivePost(request.getPostId());

        if (post.isBlockComment()) {
            throw new CommentException(CommentMessage.BLOCKED_COMMENT);
        }

        User user = loginService.findUserByUserId(userId);

        Comment parent = null;
        if (request.getParentId() != null) {
            parent = commentRepository.findById(request.getParentId())
                    .orElseThrow(() -> new CommentException("부모 댓글을 찾을 수 없습니다."));

            // 부모 댓글이 현재 게시글의 댓글인지 확인
//            if (!parent.getPost().getPostId().equals(post.getPostId())) {
//                throw new CommentException("잘못된 부모 댓글입니다.");
//            }
        }

        // Comment 생성 메서드 호출 (parent 전달)
        Comment comment = Comment.createComment(request.getContent(), user, parent);
        post.addComment(comment);
    }

    // 댓글 삭제
    @Transactional
    public void deleteComment(long commentId, String userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new CommentException("댓글을 찾을 수 없습니다."));

        if (!comment.isWrittenBy(userId)) {
            throw new CommentException(CommentMessage.ONLY_OWNER_CAN_DELETE);
        }

        comment.deleteComment(); // isDelete = true 처리
    }
}
