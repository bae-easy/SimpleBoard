import { useState } from 'react'

import { useDialog } from '@/hooks/useDialog'

/*
 * 댓글 하나를 렌더링하는 컴포넌트
 *
 * 자식 댓글이 있으면 CommentItem을 다시 호출한다.
 * 따라서 대댓글의 깊이에 제한이 없다.
 */
function CommentItem({
  comment,
  comments,
  currentUserId,
  adding,
  onReply,
  onDelete,
  depth = 0,
}) {
  const { toast } = useDialog()

  // 현재 댓글에 달린 자식 댓글
  const children = comments.filter(
    (child) => child.parentId === comment.commentId
  )

  // 답글 입력창
  const [replyTargetId, setReplyTargetId] = useState(null)
  const [replyDraft, setReplyDraft] = useState('')

  const isReply = comment.parentId != null

  const submitReply = async (event) => {
    event.preventDefault()

    if (!currentUserId) {
      toast('로그인 후에 이용해주세요.', 'error')
      return
    }

    if (!replyDraft.trim()) {
      toast('입력값이 없습니다.', 'error')
      return
    }

    await onReply(replyDraft, comment.commentId)

    setReplyDraft('')
    setReplyTargetId(null)
  }

  return (
    <li className="group py-4">
      {/* 댓글 본문 */}
      {/* className={`${isReply ? 'ml-6' : ''}`} : ml-${depth} 대신에 style 사용 */}
      <div
        style={{marginLeft: `${Math.min(depth, 6) * 24}px`,}}
      >
        <div className="flex items-center gap-2">
          {/* 대댓글 표시 */}
          {isReply && (
            <span className="text-xs font-bold text-base-content/40">
              ↳
            </span>
          )}

          <span className="text-sm font-medium">
            {comment.writer}
          </span>

          <span className="text-xs text-base-content/50">
            {comment.postDate}
          </span>

          {/* 삭제 버튼 */}
          {comment.writer === currentUserId && (
            <span className="ml-auto opacity-0 transition-opacity group-hover:opacity-100 focus-within:opacity-100">
              <button
                type="button"
                className="btn btn-ghost btn-xs text-error"
                onClick={() => onDelete(comment.commentId)}
              >
                삭제
              </button>
            </span>
          )}
        </div>

        {/* 댓글 내용 */}
        <p className="mt-2 whitespace-pre-wrap break-words text-sm">
          {comment.content}
        </p>

        {/* 답글 버튼 */}
        {!comment.isDelete && (
          <div className="mt-2">
            <button
              type="button"
              className="text-xs text-base-content/60 hover:underline"
              onClick={() => {
                setReplyTargetId((prev) =>
                  prev === comment.commentId
                    ? null
                    : comment.commentId
                )
                setReplyDraft('')
              }}
            >
              {replyTargetId === comment.commentId
                ? '취소'
                : '답글 달기'}
            </button>
          </div>
        )}

        {/* 답글 입력 */}
        {replyTargetId === comment.commentId && (
          <form
            className="mt-2 space-y-2"
            onSubmit={submitReply}
          >
            <textarea
              className="textarea textarea-bordered w-full textarea-sm"
              rows={2}
              maxLength={200}
              placeholder="답글을 입력해주세요."
              value={replyDraft}
              onChange={(event) =>
                setReplyDraft(event.target.value)
              }
            />

            <div className="flex justify-end">
              <button
                type="submit"
                className="btn btn-primary btn-xs"
                disabled={adding}
              >
                답글 등록
              </button>
            </div>
          </form>
        )}
      </div>

      {/* 자식 댓글 */}
      {children.length > 0 && (
        <ul>
          {children
          .map((child) => (
            <CommentItem
              key={child.commentId}
              comment={child}
              comments={comments}
              currentUserId={currentUserId}
              adding={adding}
              onReply={onReply}
              onDelete={onDelete}
              depth={depth + 1}
            />
          ))}
        </ul>
      )}
    </li>
  )
}

export default CommentItem;