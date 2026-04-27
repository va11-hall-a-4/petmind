export type PostTag = 'help' | 'cat' | 'dog' | 'experience' | 'daily' | 'medical' | 'lost'

export interface CommunityAuthor {
  id: string
  nickname: string
  avatarUrl?: string
}

export interface CommunityPost {
  id: string
  title: string
  content: string
  replyToNickname?: string
  images: string[]
  tag: PostTag | string
  viewCount: number
  commentCount: number
  likeCount: number
  shareCount: number
  likedByCurrentUser: boolean
  isFromChat: boolean
  createTime: string
  user?: CommunityAuthor
}

export interface CommunityComment {
  id: string
  postId: string
  parentId?: string
  content: string
  replyToNickname?: string
  createTime: string
  user?: CommunityAuthor
  replies: CommunityComment[]
}

export interface CreatePostForm {
  title: string
  content: string
  replyToNickname?: string
  images: string[]
  tag: PostTag
}
