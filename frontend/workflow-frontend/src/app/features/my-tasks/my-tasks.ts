import { Component } from '@angular/core';
import { Task } from '../../core/models/task';
import { TaskService } from '../../core/services/task';
import { ProjectService } from '../../core/services/project.service';
import { Project } from '../../core/models/project';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-my-tasks',
  imports: [CommonModule, FormsModule],
  templateUrl: './my-tasks.html',
  styleUrl: './my-tasks.scss',
})
export class MyTasks {
projects: Project[] = [];
  tasks: Task[] = [];

  selectedProjectId: number | null = null;

  searchText = '';
  selectedStatus = 'ALL';
  selectedPriority = 'ALL';

  loading = false;
  errorMessage = '';

  constructor(
    private projectService: ProjectService,
    private taskService: TaskService
  ) {}

  ngOnInit(): void {
    this.loadProjects();
  }

  loadProjects(): void {
    this.loading = true;
    this.errorMessage = '';

    this.projectService.getMyProjects().subscribe({
      next: (projects) => {
        this.projects = projects;
        this.loading = false;

        if (projects.length > 0) {
          this.selectedProjectId = projects[0].id;
          this.loadTasks();
        }
      },
      error: () => {
        this.loading = false;
        this.errorMessage = 'Failed to load projects.';
      }
    });
  }

  loadTasks(): void {
    if (this.selectedProjectId === null) {
      return;
    }

    this.loading = true;
    this.errorMessage = '';

    this.taskService.getTasks(this.selectedProjectId).subscribe({
      next: (tasks) => {
        this.tasks = tasks;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.errorMessage = 'Failed to load tasks.';
      }
    });
  }

  onProjectChange(): void {
    this.tasks = [];
    this.loadTasks();
  }

  get filteredTasks(): Task[] {
    return this.tasks.filter(task => {
      const matchesSearch =
        task.title.toLowerCase().includes(this.searchText.toLowerCase());

      const matchesStatus =
        this.selectedStatus === 'ALL' ||
        task.status === this.selectedStatus;

      const matchesPriority =
        this.selectedPriority === 'ALL' ||
        task.priority === this.selectedPriority;

      return matchesSearch && matchesStatus && matchesPriority;
    });
  }

  get TaskStatus(): string[] {
    return ['TODO', 'IN_PROGRESS', 'DONE'];
  }

  get TaskPriority(): string[] {
    return ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'];
  }

  get totalTasks(): number {
  return this.tasks.length;
}

get todoTasks(): number {
  return this.tasks.filter(task => task.status === 'TODO').length;
}

get inProgressTasks(): number {
  return this.tasks.filter(task => task.status === 'IN_PROGRESS').length;
}

get completedTasks(): number {
  return this.tasks.filter(task => task.status === 'DONE').length;
}

}