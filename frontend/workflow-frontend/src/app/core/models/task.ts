export interface Task {
  id: number;
  title: string;
  description: string;
  priority: string;
  status: string;
  projectId: number;
  sprintId: number | null;
  assigneeId: number | null;
  createdAt: string;
  updatedAt: string;
}