
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { BaseChartDirective } from 'ng2-charts';
import { ChartData, ChartOptions } from 'chart.js';

import { TaskService } from '../../core/services/task';
import { Task } from '../../core/models/task';
import { ProjectService } from '../../core/services/project.service';
import { Project } from '../../core/models/project';
import { forkJoin } from 'rxjs';
import { DeveloperService } from '../../core/services/developer-service';
import { Developer } from '../../core/models/developer';
import { Auth } from '../../core/services/auth';
import { SprintService } from '../../core/services/sprint-service';
import { Sprint } from '../../core/models/sprint';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, MatCardModule, BaseChartDirective],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss',
})
export class Dashboard implements OnInit {
  tasks: Task[] = [];
  projects: Project[] = [];
  loading = false;
  errorMessage = '';
  developers: Developer[] = [];
  userRole: string | null = null;
  sprints: Sprint[] = [];

  // Task Status Doughnut Chart
  taskStatusChartData: ChartData<'doughnut', number[], string> = {
    labels: ['To Do', 'In Progress', 'Completed'],
    datasets: [
      {
        data: [0, 0, 0],
        backgroundColor: ['#f59e0b', '#3b82f6', '#22c55e'],
        hoverOffset: 8,
      },
    ],
  };

  taskStatusChartOptions: ChartOptions<'doughnut'> = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: {
        position: 'bottom',
      },
    },
  };

  // Task Priority Bar Chart
  taskPriorityChartData: ChartData<'bar', number[], string> = {
    labels: ['Critical', 'High', 'Medium', 'Low'],
    datasets: [
      {
        label: 'Number of Tasks',
        data: [0, 0, 0, 0],
        backgroundColor: [
          '#dc2626',
          '#f97316',
          '#3b82f6',
          '#22c55e',
        ],
        borderRadius: 6,
      },
    ],
  };

  taskPriorityChartOptions: ChartOptions<'bar'> = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: {
        display: false,
      },
    },
    scales: {
      y: {
        beginAtZero: true,
        ticks: {
          precision: 0,
        },
      },
    },
  };

  // Project-wise Task Distribution Chart
  projectTaskChartData: ChartData<'bar', number[], string> = {
    labels: [],
    datasets: [
      {
        label: 'Number of Tasks',
        data: [],
        backgroundColor: '#6366f1',
        borderRadius: 6,
      },
    ],
  };

  projectTaskChartOptions: ChartOptions<'bar'> = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: {
        display: false,
      },
    },
    scales: {
      y: {
        beginAtZero: true,
        ticks: {
          precision: 0,
        },
      },
    },
  };

  constructor(
    private taskService: TaskService,
    private projectService: ProjectService,
    private developerService: DeveloperService,
    private authService: Auth,
    private sprintService: SprintService
  ) {}

  ngOnInit(): void {
    this.userRole = this.authService.getUserRole();

    this.loadTasks();
    this.loadDevelopers();
  }

  loadSprints(): void {
    if (this.projects.length === 0) {
      this.sprints = [];
      return;
    }

    const sprintRequests = this.projects.map((project) =>
      this.sprintService.getSprints(project.id)
    );

    forkJoin(sprintRequests).subscribe({
      next: (sprintResponses) => {
        this.sprints = sprintResponses.flat();
      },
      error: (error) => {
        console.error('Failed to load sprints:', error);
      },
    });
  }

  loadDevelopers(): void {
    this.developerService.getDevelopers().subscribe({
      next: (response) => {
        this.developers = response;
      },
      error: (error) => {
        console.error('Failed to load developers:', error);
      },
    });
  }

  loadTasks(): void {
    this.loading = true;
    this.errorMessage = '';

    this.projectService.getMyProjects().subscribe({
      next: (projects) => {
        this.projects = projects;
        this.loadSprints();

        if (projects.length === 0) {
          this.tasks = [];
          this.updateTaskStatusChart();
          this.updateTaskPriorityChart();
          this.updateProjectTaskChart();
          this.loading = false;
          return;
        }

        const taskRequests = projects.map((project) =>
          this.taskService.getTasksByProject(project.id)
        );

        forkJoin(taskRequests).subscribe({
          next: (taskResponses) => {
            this.tasks = taskResponses.flat();

            this.updateTaskStatusChart();
            this.updateTaskPriorityChart();
            this.updateProjectTaskChart();

            this.loading = false;
          },
          error: (error) => {
            console.error('Failed to load project tasks:', error);
            this.errorMessage = 'Unable to load dashboard tasks.';
            this.loading = false;
          },
        });
      },
      error: (error) => {
        console.error('Failed to load projects:', error);
        this.errorMessage = 'Unable to load projects.';
        this.loading = false;
      },
    });
  }

  // Update Task Status Chart
  updateTaskStatusChart(): void {
    this.taskStatusChartData = {
      labels: ['To Do', 'In Progress', 'Completed'],
      datasets: [
        {
          data: [
            this.todoTasks,
            this.inProgressTasks,
            this.completedTasks,
          ],
          backgroundColor: ['#f59e0b', '#3b82f6', '#22c55e'],
          hoverOffset: 8,
        },
      ],
    };
  }

  // Update Task Priority Chart
  updateTaskPriorityChart(): void {
    this.taskPriorityChartData = {
      labels: ['Critical', 'High', 'Medium', 'Low'],
      datasets: [
        {
          label: 'Number of Tasks',
          data: [
            this.criticalTasks,
            this.highPriorityTasks,
            this.mediumPriorityTasks,
            this.lowPriorityTasks,
          ],
          backgroundColor: [
            '#dc2626',
            '#f97316',
            '#3b82f6',
            '#22c55e',
          ],
          borderRadius: 6,
        },
      ],
    };
  }

  // Update Project-wise Task Distribution Chart
  updateProjectTaskChart(): void {
    this.projectTaskChartData = {
      labels: this.projects.map((project) => project.name),
      datasets: [
        {
          label: 'Number of Tasks',
          data: this.projects.map(
            (project) =>
              this.tasks.filter(
                (task) => task.projectId === project.id
              ).length
          ),
          backgroundColor: '#6366f1',
          borderRadius: 6,
        },
      ],
    };
  }

  get totalProjects(): number {
    return this.projects.length;
  }

  get totalTasks(): number {
    return this.tasks.length;
  }

  get inProgressTasks(): number {
    return this.tasks.filter(
      (task) => task.status === 'IN_PROGRESS'
    ).length;
  }

  get completedTasks(): number {
    return this.tasks.filter(
      (task) => task.status === 'DONE'
    ).length;
  }

  get todoTasks(): number {
    return this.tasks.filter(
      (task) => task.status === 'TODO'
    ).length;
  }

  private getTodayDateString(): string {
    const today = new Date();

    return `${today.getFullYear()}-${String(
      today.getMonth() + 1
    ).padStart(2, '0')}-${String(
      today.getDate()
    ).padStart(2, '0')}`;
  }

  get overdueTasks(): number {
    const today = this.getTodayDateString();

    return this.tasks.filter(
      (task) =>
        task.status !== 'DONE' &&
        !!task.dueDate &&
        task.dueDate < today
    ).length;
  }

  get dueTodayTasks(): number {
    const today = this.getTodayDateString();

    return this.tasks.filter(
      (task) =>
        task.status !== 'DONE' &&
        task.dueDate === today
    ).length;
  }

  get upcomingTasks(): number {
    const today = this.getTodayDateString();

    const nextSevenDays = new Date();
    nextSevenDays.setDate(nextSevenDays.getDate() + 7);

    const lastDate = `${nextSevenDays.getFullYear()}-${String(
      nextSevenDays.getMonth() + 1
    ).padStart(2, '0')}-${String(
      nextSevenDays.getDate()
    ).padStart(2, '0')}`;

    return this.tasks.filter(
      (task) =>
        task.status !== 'DONE' &&
        !!task.dueDate &&
        task.dueDate > today &&
        task.dueDate <= lastDate
    ).length;
  }

  get noDueDateTasks(): number {
    return this.tasks.filter(
      (task) =>
        task.status !== 'DONE' &&
        !task.dueDate
    ).length;
  }

  get criticalTasks(): number {
    return this.tasks.filter(
      (task) => task.priority === 'CRITICAL'
    ).length;
  }

  get highPriorityTasks(): number {
    return this.tasks.filter(
      (task) => task.priority === 'HIGH'
    ).length;
  }

  get mediumPriorityTasks(): number {
    return this.tasks.filter(
      (task) => task.priority === 'MEDIUM'
    ).length;
  }

  get lowPriorityTasks(): number {
    return this.tasks.filter(
      (task) => task.priority === 'LOW'
    ).length;
  }

  get unassignedTasks(): number {
    return this.tasks.filter(
      (task) => task.assigneeId === null
    ).length;
  }

  getTasksByDeveloper(developerId: number): number {
    return this.tasks.filter(
      (task) => task.assigneeId === developerId
    ).length;
  }

  get recentTasks(): Task[] {
    return [...this.tasks]
      .sort(
        (a, b) =>
          new Date(b.createdAt).getTime() -
          new Date(a.createdAt).getTime()
      )
      .slice(0, 5);
  }

  get totalSprints(): number {
    return this.sprints.length;
  }

  get plannedSprints(): number {
    return this.sprints.filter(
      (sprint) => sprint.status === 'PLANNED'
    ).length;
  }

  get activeSprints(): number {
    return this.sprints.filter(
      (sprint) => sprint.status === 'ACTIVE'
    ).length;
  }

  get completedSprints(): number {
    return this.sprints.filter(
      (sprint) => sprint.status === 'COMPLETED'
    ).length;
  }

  get sprintCompletionPercentage(): number {
    if (this.totalSprints === 0) {
      return 0;
    }

    return Math.round(
      (this.completedSprints / this.totalSprints) * 100
    );
  }
}
