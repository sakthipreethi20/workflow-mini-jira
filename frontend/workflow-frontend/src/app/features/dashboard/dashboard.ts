
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';

import { TaskService } from '../../core/services/task';
import { Task } from '../../core/models/task';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule
  ],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss'
})
export class Dashboard implements OnInit {

  tasks: Task[] = [];

  loading = false;
  errorMessage = '';

  constructor(private taskService: TaskService) {}

  ngOnInit(): void {
    this.loadTasks();
  }

  loadTasks(): void {
    this.loading = true;

    this.taskService.getTasksByProject(6).subscribe({
      next: (response) => {
        this.tasks = response;
        this.loading = false;
      },
      error: (error) => {
        console.error('Failed to load tasks:', error);
        this.errorMessage = 'Unable to load tasks.';
        this.loading = false;
      }
    });
  }

  get totalTasks(): number {
    return this.tasks.length;
  }

  get inProgressTasks(): number {
    return this.tasks.filter(
      task => task.status === 'IN_PROGRESS'
    ).length;
  }

  get completedTasks(): number {
    return this.tasks.filter(
      task => task.status === 'DONE'
    ).length;
  }

  get todoTasks(): number {
    return this.tasks.filter(
      task => task.status === 'TODO'
    ).length;
  }


  private getTodayDateString(): string {
    const today = new Date();

    return `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`;
  }

  get overdueTasks(): number {
    const today = this.getTodayDateString();

    return this.tasks.filter(task =>
      task.status !== 'DONE' &&
      !!task.dueDate &&
      task.dueDate < today
    ).length;
  }

  get dueTodayTasks(): number {
    const today = this.getTodayDateString();

    return this.tasks.filter(task =>
      task.status !== 'DONE' &&
      task.dueDate === today
    ).length;
  }

  get upcomingTasks(): number {
    const today = this.getTodayDateString();

    const nextSevenDays = new Date();
    nextSevenDays.setDate(nextSevenDays.getDate() + 7);

    const lastDate = `${nextSevenDays.getFullYear()}-${String(nextSevenDays.getMonth() + 1).padStart(2, '0')}-${String(nextSevenDays.getDate()).padStart(2, '0')}`;

    return this.tasks.filter(task =>
      task.status !== 'DONE' &&
      !!task.dueDate &&
      task.dueDate > today &&
      task.dueDate <= lastDate
    ).length;
  }

  get noDueDateTasks(): number {
    return this.tasks.filter(task =>
      task.status !== 'DONE' &&
      !task.dueDate
    ).length;
  }

}
