import { Component } from '@angular/core';
import { SprintService } from '../../core/services/sprint-service';
import { ProjectService } from '../../core/services/project.service';
import { Project } from '../../core/models/project';
import { Sprint,SprintStatus } from '../../core/models/sprint';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';

@Component({
  selector: 'app-sprints',
  imports: [ReactiveFormsModule],
  templateUrl: './sprints.html',
  styleUrl: './sprints.scss',
})
export class Sprints {
 projects: Project[] = [];
  sprints: Sprint[] = [];
  sprintForm!: FormGroup;
showCreateForm = false;
saving = false;
successMessage = '';

  selectedProjectId: number | null = null;

  loadingProjects = false;
  loadingSprints = false;

  errorMessage = '';

  constructor(
    private projectService: ProjectService,
    private sprintService: SprintService,
    private fb: FormBuilder
  ) {}

  ngOnInit(): void {
     this.sprintForm = this.fb.group({
    name: ['', [Validators.required, Validators.maxLength(150)]],
    goal: ['', Validators.maxLength(1000)],
    startDate: ['', Validators.required],
    endDate: ['', Validators.required]
  });
    this.loadProjects();
  }

  loadProjects(): void {
    this.loadingProjects = true;
    this.errorMessage = '';

    this.projectService.getMyProjects().subscribe({
      next: (response) => {
        this.projects = response;
        this.loadingProjects = false;
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message || 'Unable to load projects.';
        this.loadingProjects = false;
      }
    });
  }

  onProjectChange(event: Event): void {
    const value = (event.target as HTMLSelectElement).value;

    this.selectedProjectId = value ? Number(value) : null;
    this.sprints = [];

    if (this.selectedProjectId !== null) {
      this.loadSprints();
    }
  }

  loadSprints(): void {
    if (this.selectedProjectId === null) {
      return;
    }

    this.loadingSprints = true;
    this.errorMessage = '';

    this.sprintService.getSprints(this.selectedProjectId).subscribe({
      next: (response) => {
        this.sprints = response;
        this.loadingSprints = false;
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message || 'Unable to load sprints.';
        this.loadingSprints = false;
      }
    });
  }


createSprint(): void {

  if (this.sprintForm.invalid) {
    this.sprintForm.markAllAsTouched();
    return;
  }

  const formValue = this.sprintForm.value;

  // Validate sprint date range
  if (formValue.endDate <= formValue.startDate) {
    this.errorMessage = 'End date must be after start date.';
    return;
  }

  if (this.selectedProjectId === null) {
    this.errorMessage = 'Please select a project.';
    return;
  }

  this.saving = true;
  this.errorMessage = '';
  this.successMessage = '';

  const sprintData = {
    name: formValue.name,
    goal: formValue.goal,
    startDate: formValue.startDate,
    endDate: formValue.endDate
  };

  this.sprintService.createSprint(
    this.selectedProjectId,
    sprintData
  ).subscribe({

    next: (response) => {
      this.sprints = [...this.sprints, response];

      this.sprintForm.reset({
        name: '',
        goal: '',
        startDate: '',
        endDate: ''
      });

      this.showCreateForm = false;
      this.saving = false;
      this.successMessage = 'Sprint created successfully!';
    },

    error: (error) => {
      this.saving = false;
      this.errorMessage =
        error.error?.message || 'Failed to create sprint.';
    }

  });
}






updateSprintStatus(
  sprint: Sprint,
  status: SprintStatus,
  selectElement: HTMLSelectElement
): void {

  if (this.selectedProjectId === null) {
    selectElement.value = sprint.status;
    return;
  }

  const previousStatus = sprint.status;

  this.errorMessage = '';
  this.successMessage = '';

  this.sprintService.updateSprintStatus(
    this.selectedProjectId,
    sprint.id,
    status
  ).subscribe({

    next: (updatedSprint) => {
      this.sprints = this.sprints.map(s =>
        s.id === updatedSprint.id ? updatedSprint : s
      );

      this.successMessage = 'Sprint status updated successfully!';
    },

    error: (error) => {
      selectElement.value = previousStatus;

      this.errorMessage =
        error.error?.message || 'Failed to update sprint status.';
    }

  });
}


get totalSprints(): number {
  return this.sprints.length;
}

get plannedSprints(): number {
  return this.sprints.filter(
    sprint => sprint.status === 'PLANNED'
  ).length;
}

get activeSprints(): number {
  return this.sprints.filter(
    sprint => sprint.status === 'ACTIVE'
  ).length;
}

get completedSprints(): number {
  return this.sprints.filter(
    sprint => sprint.status === 'COMPLETED'
  ).length;
}


}
