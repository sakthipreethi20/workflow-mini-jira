
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Sprint, SprintStatus } from '../models/sprint';
import { SprintBurndown } from '../models/sprint-burndown';

@Injectable({
  providedIn: 'root'
})
export class SprintService {

  private apiUrl = 'http://localhost:8080/api/projects';

  constructor(private http: HttpClient) {}

  // Get all sprints for a project
  getSprints(projectId: number): Observable<Sprint[]> {
    return this.http.get<Sprint[]>(
      `${this.apiUrl}/${projectId}/sprints`
    );
  }

  // Create a new sprint
  createSprint(
    projectId: number,
    sprint: {
      name: string;
      goal: string;
      startDate: string;
      endDate: string;
    }
  ): Observable<Sprint> {
    return this.http.post<Sprint>(
      `${this.apiUrl}/${projectId}/sprints`,
      sprint
    );
  }

  // Update sprint status
  updateSprintStatus(
    projectId: number,
    sprintId: number,
    status: SprintStatus
  ): Observable<Sprint> {
    return this.http.patch<Sprint>(
      `${this.apiUrl}/${projectId}/sprints/${sprintId}/status`,
      { status }
    );
  }

  getSprintBurndown(
  projectId: number,
  sprintId: number
): Observable<SprintBurndown> {
  return this.http.get<SprintBurndown>(
    `${this.apiUrl}/${projectId}/sprints/${sprintId}/burndown`
  );
}
}
