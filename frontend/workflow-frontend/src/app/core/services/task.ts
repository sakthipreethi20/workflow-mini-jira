
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CreateTaskRequest, Task, TaskStatus } from '../models/task';


export interface AITaskRequest {
  title: string;
}

export interface AITaskResponse {
  title: string;
  description: string;
  suggestedPriority: string;
  acceptanceCriteria: string;
}
@Injectable({
  providedIn: 'root'
})
export class TaskService {

  private apiUrl = 'http://localhost:8080/api/projects';

  constructor(private http: HttpClient) {}

  getTasksByProject(projectId: number): Observable<Task[]> {
    return this.http.get<Task[]>(
      `${this.apiUrl}/${projectId}/tasks`
    );
  }

  getTasks(projectId: number): Observable<Task[]> {
    return this.http.get<Task[]>(
      `${this.apiUrl}/${projectId}/tasks`
    );
  }

  updateTaskStatus(
    projectId: number,
    taskId: number,
    status: TaskStatus
  ): Observable<Task> {
    return this.http.patch<Task>(
      `${this.apiUrl}/${projectId}/tasks/${taskId}/status`,
      { status }
    );
  }

  createTask(
  projectId: number,
  request: CreateTaskRequest
): Observable<Task> {
  return this.http.post<Task>(
    `${this.apiUrl}/${projectId}/tasks`,
    request
  );
}

updateTask(
  projectId: number,
  taskId: number,
  request: CreateTaskRequest
): Observable<Task> {
  return this.http.put<Task>(
    `${this.apiUrl}/${projectId}/tasks/${taskId}`,
    request
  );
}


deleteTask(projectId: number, taskId: number): Observable<void> {
  return this.http.delete<void>(
    `${this.apiUrl}/${projectId}/tasks/${taskId}`
  );
}

generateTaskDetails(title: string): Observable<AITaskResponse> {
  return this.http.post<AITaskResponse>(
    'http://localhost:8080/api/ai/tasks/generate',
    { title }
  );
}
}
