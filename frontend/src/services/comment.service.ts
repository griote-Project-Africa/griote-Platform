import api from '../lib/axios';
import type { ArticleComment } from '@/types/comment';

export async function getComments(articleId: number | string): Promise<ArticleComment[]> {
  const res = await api.get<{ content: ArticleComment[] }>(`/articles/${articleId}/comments`, { params: { limit: 100 } });
  return res.data.content;
}

export async function addComment(articleId: number | string, content: string): Promise<ArticleComment> {
  const res = await api.post<ArticleComment>(`/articles/${articleId}/comments`, { content });
  return res.data;
}

export async function reportComment(commentId: number, reason?: string): Promise<void> {
  await api.post(`/comments/${commentId}/report`, reason ? { reason } : undefined);
}

export async function deleteComment(commentId: number): Promise<void> {
  await api.delete(`/comments/${commentId}`);
}
