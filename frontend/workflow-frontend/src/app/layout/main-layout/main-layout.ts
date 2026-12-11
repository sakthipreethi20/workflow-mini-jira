
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';

import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { TaskService } from '../../core/services/task';
import { Task } from '../../core/models/task';
import { Auth } from '../../core/services/auth';
import { Router } from '@angular/router';


@Component({
  selector: 'app-main-layout',
  standalone: true,
  imports: [
    CommonModule,
    MatSidenavModule,
    MatToolbarModule,
    MatIconModule,
    MatButtonModule,
    MatCardModule
  ],
  templateUrl: './main-layout.html',
  styleUrl: './main-layout.scss',
})
export class MainLayout implements OnInit {

  tasks: Task[] = [];

  loading = false;
  errorMessage = '';

  constructor( private taskService: TaskService,
  private authService: Auth,
  private router: Router) {}

  ngOnInit(): void {
    this.loadTasks();
  }
  logout(): void {
  this.authService.logout();
  this.router.navigate(['/login']);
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
}
