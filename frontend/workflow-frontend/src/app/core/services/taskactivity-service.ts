import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { TaskActivity } from '../models/task';

@Injectable({
  providedIn: 'root',
})
export class TaskactivityService {
  private apiUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  getActivities(
    projectId: number,
    taskId: number
  ): Observable<TaskActivity[]> {

    return this.http.get<TaskActivity[]>(
      `${this.apiUrl}/projects/${projectId}/tasks/${taskId}/activities`
    );
  } 
}
