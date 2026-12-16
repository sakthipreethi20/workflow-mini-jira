import { Component, OnInit } from '@angular/core';
import {
  ReactiveFormsModule,
  FormBuilder,
  Validators,
  FormGroup,
} from '@angular/forms';

import {
  Task,
  TaskStatus,
  TaskPriority,
  CreateTaskRequest,
  UpdateTaskRequest,
} from '../../core/models/task';

import { Sprint } from '../../core/models/sprint';
import { TaskService } from '../../core/services/task';
import { SprintService } from '../../core/services/sprint-service';
import { Developer } from '../../core/models/developer';
import { DeveloperService } from '../../core/services/developer-service';

@Component({
  selector: 'app-kanban',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './kanban.html',
  styleUrl: './kanban.scss',
})
export class Kanban implements OnInit {
  tasks: Task[] = [];
  sprints: Sprint[] = [];

  projectId = 6;

  loading = false;
  saving = false;
  developers: Developer[] = [];

  errorMessage = '';
  successMessage = '';
  taskForm!: FormGroup;
  editingTaskId: number | null = null;
  showCreateForm: boolean = false;
  searchTerm = '';
  selectedPriority: TaskPriority | '' = '';
  selectedDeveloperId: number | null = null;
  selectedSprintId: number | null = null;

  constructor(
    private taskService: TaskService,
    private sprintService: SprintService,
    private fb: FormBuilder,
    private developerService: DeveloperService,
  ) {}

  ngOnInit(): void {
    this.taskForm = this.fb.group({
      title: ['', [Validators.required, Validators.maxLength(200)]],
      description: ['', Validators.maxLength(2000)],
      priority: ['MEDIUM' as TaskPriority, Validators.required],
      sprintId: [null as number | null],
      assigneeId: [null as number | null],
      dueDate: [null]
    });
    this.loadTasks();
    this.loadSprints();
    this.loadDevelopers();
  }

  loadTasks(): void {
    this.loading = true;
    this.errorMessage = '';

    this.taskService.getTasks(this.projectId).subscribe({
      next: (response) => {
        this.tasks = response;
        this.loading = false;
      },
      error: (error) => {
        this.errorMessage = error.error?.message || 'Failed to load tasks.';
        this.loading = false;
      },
    });
  }

  loadSprints(): void {
    this.sprintService.getSprints(this.projectId).subscribe({
      next: (response) => {
        this.sprints = response;
      },
      error: (error) => {
        console.error('Failed to load sprints:', error);
      },
    });
  }

  
getTasksByStatus(status: TaskStatus): Task[] {
  return this.tasks.filter(task => {

    // Status filter
    if (task.status !== status) {
      return false;
    }

    // Search filter
    const search = this.searchTerm.trim().toLowerCase();

    if (search && !task.title.toLowerCase().includes(search)) {
      return false;
    }

    // Developer filter
    if (this.selectedDeveloperId === -1) {
      if (task.assigneeId !== null) {
        return false;
      }
    } else if (
      this.selectedDeveloperId !== null &&
      task.assigneeId !== this.selectedDeveloperId
    ) {
      return false;
    }

    // Priority filter
    if (
      this.selectedPriority !== '' &&
      task.priority !== this.selectedPriority
    ) {
      return false;
    }

    // Sprint filter
    if (this.selectedSprintId === -1) {
      if (task.sprintId !== null) {
        return false;
      }
    } else if (
      this.selectedSprintId !== null &&
      task.sprintId !== this.selectedSprintId
    ) {
      return false;
    }

    return true;
  });
}


  clearFilters(): void {
    this.searchTerm = '';
    this.selectedDeveloperId = null;
    this.selectedPriority = '';
    this.selectedSprintId = null;
  }

  openCreateForm(): void {
    this.editingTaskId = null;
    this.showCreateForm = true;

    this.taskForm.reset({
      title: '',
      description: '',
      priority: 'MEDIUM',
      sprintId: null,
      assigneeId: null,
      dueDate: null
    });

    this.errorMessage = '';
    this.successMessage = '';
  }

 
openEditForm(task: Task): void {
  this.editingTaskId = task.id;
  this.showCreateForm = true;

  this.taskForm.reset({
    title: task.title,
    description: task.description || '',
    priority: task.priority,
    sprintId: task.sprintId,
    assigneeId: task.assigneeId,
    dueDate: task.dueDate || null
  });

  this.errorMessage = '';
  this.successMessage = '';

  console.log('Selected task:', task);
  console.log('Due Date:', task.dueDate);
  console.log('Assignee ID:', task.assigneeId);
}


  updateTask(): void {
    if (this.taskForm.invalid || this.editingTaskId === null) {
      this.taskForm.markAllAsTouched();
      return;
    }

    const formValue = this.taskForm.getRawValue();

    const request: UpdateTaskRequest = {
      title: formValue.title!.trim(),
      description: formValue.description || '',
      priority: formValue.priority!,
      assigneeId: formValue.assigneeId,
      dueDate: this.taskForm.value.dueDate || null
    };

    this.saving = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.taskService
      .updateTask(this.projectId, this.editingTaskId, request)
      .subscribe({
        next: (updatedTask) => {
          this.tasks = this.tasks.map((task) =>
            task.id === updatedTask.id ? updatedTask : task,
          );

          this.saving = false;
          this.showCreateForm = false;
          this.editingTaskId = null;

          this.taskForm.reset({
            title: '',
            description: '',
            priority: 'MEDIUM',
            sprintId: null,
            dueDate: null
          });

          this.successMessage = 'Task updated successfully!';
        },
        error: (error) => {
          this.saving = false;
          this.errorMessage = error.error?.message || 'Failed to update task.';
        },
      });
  }

  cancelCreateForm(): void {
    this.showCreateForm = false;
    this.editingTaskId = null;

    this.taskForm.reset({
      title: '',
      description: '',
      priority: 'MEDIUM',
      sprintId: null,
      assigneeId: null,
      dueDate: null
    });
  }
  createTask(): void {
    if (this.taskForm.invalid) {
      this.taskForm.markAllAsTouched();
      return;
    }

    const formValue = this.taskForm.getRawValue();

    const request: CreateTaskRequest = {
  title: this.taskForm.value.title,
  description: this.taskForm.value.description,
  priority: this.taskForm.value.priority,
  sprintId: this.taskForm.value.sprintId || null,
  assigneeId: this.taskForm.value.assigneeId || null,
  dueDate: this.taskForm.value.dueDate || null
};

    this.saving = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.taskService.createTask(this.projectId, request).subscribe({
      next: (createdTask) => {
        this.tasks = [createdTask, ...this.tasks];
        this.saving = false;
        this.showCreateForm = false;

        this.taskForm.reset({
          title: '',
          description: '',
          priority: 'MEDIUM',
          sprintId: null,
        });

        this.successMessage = 'Task created successfully!';
      },
      error: (error) => {
        this.saving = false;
        this.errorMessage = error.error?.message || 'Failed to create task.';
      },
    });
  }

  updateTaskStatus(
    task: Task,
    status: TaskStatus,
    selectElement: HTMLSelectElement,
  ): void {
    const previousStatus = task.status;

    this.errorMessage = '';
    this.successMessage = '';

    this.taskService
      .updateTaskStatus(this.projectId, task.id, status)
      .subscribe({
        next: (updatedTask) => {
          this.tasks = this.tasks.map((t) =>
            t.id === updatedTask.id ? updatedTask : t,
          );

          this.successMessage = 'Task status updated successfully!';
        },
        error: (error) => {
          selectElement.value = previousStatus;

          this.errorMessage =
            error.error?.message || 'Failed to update task status.';
        },
      });
  }

  deleteTask(task: Task): void {
    const confirmed = window.confirm(
      `Are you sure you want to delete "${task.title}"?`,
    );

    if (!confirmed) {
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';

    this.taskService.deleteTask(this.projectId, task.id).subscribe({
      next: () => {
        this.tasks = this.tasks.filter((t) => t.id !== task.id);
        this.successMessage = 'Task deleted successfully!';
      },
      error: (error) => {
        this.errorMessage = error.error?.message || 'Failed to delete task.';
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
        this.errorMessage = 'Failed to load developers.';
      },
    });
  }

  get totalTasks(): number {
  return this.tasks.length;
}

get todoCount(): number {
  return this.tasks.filter(task => task.status === 'TODO').length;
}

get inProgressCount(): number {
  return this.tasks.filter(task => task.status === 'IN_PROGRESS').length;
}

get doneCount(): number {
  return this.tasks.filter(task => task.status === 'DONE').length;
}
isOverdue(task: Task): boolean {
  if (!task.dueDate || task.status === 'DONE') {
    return false;
  }

  const today = new Date();

  const todayString =
    `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`;

  return task.dueDate < todayString;
}
}
