export interface Comment {
  id: number;
  content: string;
  taskId: number;
  userId: number;
  userName: string;
  createdAt: string;
}

export interface CommentRequest {
  content: string;
}
