import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Comment, CommentRequest } from '../models/comment';

@Injectable({
  providedIn: 'root'
})
export class CommentService {

  private apiUrl = 'http://localhost:8080/api/projects';

  constructor(private http: HttpClient) {}

  getComments(projectId: number, taskId: number): Observable<Comment[]> {
    return this.http.get<Comment[]>(
      `${this.apiUrl}/${projectId}/tasks/${taskId}/comments`
    );
  }

  addComment(
    projectId: number,
    taskId: number,
    request: CommentRequest
  ): Observable<Comment> {
    return this.http.post<Comment>(
      `${this.apiUrl}/${projectId}/tasks/${taskId}/comments`,
      request
    );
  }

  deleteComment(
    projectId: number,
    taskId: number,
    commentId: number
  ): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/${projectId}/tasks/${taskId}/comments/${commentId}`
    );
  }
}