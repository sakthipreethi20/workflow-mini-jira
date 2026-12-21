
export type TaskPriority = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';

export type TaskStatus = 'TODO' | 'IN_PROGRESS' | 'DONE';

export interface Task {
  id: number;
  title: string;
  description: string;
  priority: TaskPriority;
  status: TaskStatus;
  projectId: number;
  sprintId: number | null;
  assigneeId: number | null;
  assigneeName: string | null;
  assigneeEmail: string | null;
  createdAt: string;
  updatedAt: string;
  dueDate: string | null;
}

export interface CreateTaskRequest {
  title: string;
  description?: string;
  priority: TaskPriority;
  sprintId?: number | null;
  assigneeId?: number | null;
  dueDate: string | null;
}

export interface UpdateTaskRequest {
  title: string;
  description?: string;
  priority: TaskPriority;
  assigneeId: number | null;
  dueDate: string | null;
}

export interface TaskActivity {
  id: number;
  taskId: number;
  userId: number;
  userName: string;
  action: string;
  details: string;
  createdAt: string;
}