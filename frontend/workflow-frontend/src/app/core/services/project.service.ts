import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';

import { Observable } from 'rxjs';
import { Project } from '../models/project';

@Injectable({
  providedIn: 'root',
})
export class ProjectService {
  private apiUrl = 'http://localhost:8080/api/projects';

  constructor(private http: HttpClient) {}

  // Get projects belonging to the logged-in user
  getMyProjects(): Observable<Project[]> {
    return this.http.get<Project[]>(this.apiUrl);
  }

  // Create a new project
  createProject(project: {
    name: string;
    description: string;
  }): Observable<Project> {
    return this.http.post<Project>(this.apiUrl, project);
  } 


  // Update an existing project
  updateProject(
    id: number,
    project: {
      name: string;
      description: string;
    }
  ): Observable<Project> {
    return this.http.put<Project>(`${this.apiUrl}/${id}`, project);
  }

  // Delete a project
  deleteProject(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

}
