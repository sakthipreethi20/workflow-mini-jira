
export interface Notification {
  id: number;
  taskId: number;
  taskTitle: string;
  message: string;
  read: boolean;
  createdAt: string;
}
