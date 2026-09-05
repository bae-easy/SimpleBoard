package com.example.simpleboard.post.comment.repository;

import com.example.simpleboard.post.comment.domain.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long>, CustomCommentRepository {

    // - 바로 위 부모만 기준으로 정렬 (부모가 1단계)
//    @Query("""
//            SELECT c
//            FROM Comment c
//            WHERE c.post.postId = :postId
//            ORDER BY
//                CASE
//                    WHEN c.parent IS NULL THEN c.commentId
//                    ELSE c.parent.commentId
//                END ASC,
//                CASE
//                    WHEN c.parent IS NULL THEN 0
//                    ELSE 1
//                END ASC,
//                c.commentId ASC
//            """)
    // - 깊이 몇단계든 트리 구조 유지하면서 정렬
    @Query(value = """
        WITH RECURSIVE comment_tree AS (

            -- 1. 최상위 댓글
            SELECT
                c.comment_id,
                c.post_id,
                c.writer_user_key,
                c.content,
                c.is_delete,
                c.post_date,
                c.parent_id,

                -- 정렬용 경로
                CAST(
                    LPAD(c.comment_id, 10, '0')
                    AS CHAR(1000)
                ) AS sort_path

            FROM comment c

            WHERE c.post_id = :postId
              AND c.parent_id IS NULL


            UNION ALL


            -- 2. 자식 댓글
            SELECT
                child.comment_id,
                child.post_id,
                child.writer_user_key,
                child.content,
                child.is_delete,
                child.post_date,
                child.parent_id,

                -- 부모의 경로 + 자신의 ID
                CONCAT(
                    parent.sort_path,
                    '-',
                    LPAD(child.comment_id, 10, '0')
                ) AS sort_path

            FROM comment child

            INNER JOIN comment_tree parent
                ON child.parent_id = parent.comment_id
        )

        SELECT
            comment_id,
            post_id,
            writer_user_key,
            content,
            is_delete,
            post_date,
            parent_id
        FROM comment_tree

        ORDER BY sort_path
        """,
            nativeQuery = true)
    List<Comment> findCommentsByPostId(@Param("postId") Long postId);
}
