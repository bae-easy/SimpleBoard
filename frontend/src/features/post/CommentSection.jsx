import { useState } from 'react'

import { useAddCommentMutation, useDeleteCommentMutation } from './postApi'
import { useDialog } from '@/hooks/useDialog'
import CommentItem from './CommentItem'

export default function CommentSection({postId, comments, blocked, currentUserId,}){
  const { toast, confirm } = useDialog()
  const [draft, setDraft] = useState('')

  const [addComment, { isLoading: adding }] = useAddCommentMutation()
  const [deleteComment] = useDeleteCommentMutation()

  // - 댓글 등록
  const submit = async (event) => {
    event.preventDefault()

    if (!currentUserId) {
      toast('로그인 후에 이용해주세요.', 'error')
      return
    }

    if (!draft.trim()) {
      toast('입력값이 없습니다.', 'error')
      return
    }

    try {
      await addComment({
        postId,
        content: draft,
      }).unwrap()

      setDraft('')
    } catch (error) {
      toast(error.message, 'error')
    }
  }

  // - 대댓글 등록
  const submitReply = async (content, parentId) => {
    if (!currentUserId) {
      toast('로그인 후에 이용해주세요.', 'error')
      return
    }

    if (!content.trim()) {
      toast('입력값이 없습니다.', 'error')
      return
    }

    try {
      await addComment({
        postId,
        content,
        parentId,
      }).unwrap()
    } catch (error) {
      toast(error.message, 'error')
    }
  }

  // - 댓글 삭제
  const remove = async (commentId) => {
    if (!(await confirm('댓글을 삭제하시겠습니까?'))) return

    try {
      await deleteComment({
        commentId,
        postId,
      }).unwrap()
    } catch (error) {
      toast(error.message, 'error')
    }
  }

  return (
    <section className="space-y-4">
      {/* 최상위 댓글 작성 */}
      {blocked ? (
        <p className="text-sm text-base-content/60">
          댓글이 차단된 게시글입니다.
        </p>
      ) : (
        <form className="space-y-2" onSubmit={submit}>
          <textarea
            className="textarea textarea-bordered w-full"
            rows={3}
            maxLength={200}
            placeholder="댓글을 입력해주세요."
            value={draft}
            onChange={(event) => setDraft(event.target.value)}
          />

          <div className="flex justify-end">
            <button
              type="submit"
              className="btn btn-primary btn-sm"
              disabled={adding}
            >
              댓글 등록
            </button>
          </div>
        </form>
      )}

      {/* 댓글 목록 */}
      <ul className="divide-y divide-base-300 border-t border-base-300">
        {comments
          .filter((comment) => comment.parentId == null)
          .map((comment) => (
            <CommentItem
              key={comment.commentId}
              comment={comment}
              comments={comments}
              currentUserId={currentUserId}
              adding={adding}
              onReply={submitReply}
              onDelete={remove}
            />
          ))}
      </ul>
    </section>
  )
}