import { Component } from '@angular/core';
import { SprintService } from '../../core/services/sprint-service';
import { ProjectService } from '../../core/services/project.service';
import { Project } from '../../core/models/project';
import { Sprint,SprintStatus } from '../../core/models/sprint';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Auth } from '../../core/services/auth';
import { BaseChartDirective } from 'ng2-charts';
import { ChartData, ChartOptions } from 'chart.js';
import { SprintBurndown } from '../../core/models/sprint-burndown';
import { DecimalPipe } from '@angular/common';

@Component({
  selector: 'app-sprints',
  imports: [ReactiveFormsModule,BaseChartDirective,DecimalPipe],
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
selectedSprintStatus: SprintStatus | null = null;
  selectedProjectId: number | null = null;
userRole: string | null = null;
  loadingProjects = false;
  loadingSprints = false;

  errorMessage = '';
  // Sprint Burndown Chart
burndownLoading = false;
burndownError = '';
selectedSprintName = '';
burndownAnalytics: SprintBurndown | null = null;

burndownChartData: ChartData<'line'> = {
  labels: [],
  datasets: []
};

burndownChartOptions: ChartOptions<'line'> = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: {
    legend: {
      display: true,
      position: 'top'
    },
    title: {
      display: true,
      text: 'Sprint Burndown Chart'
    }
  },
  scales: {
    x: {
      title: {
        display: true,
        text: 'Sprint Date'
      }
    },
    y: {
      beginAtZero: true,
      title: {
        display: true,
        text: 'Remaining Tasks'
      },
      ticks: {
        precision: 0
      }
    }
  }
};

  constructor(
    private projectService: ProjectService,
    private sprintService: SprintService,
    private fb: FormBuilder,
    private authService: Auth
  ) {}

  ngOnInit(): void {
     this.sprintForm = this.fb.group({
    name: ['', [Validators.required, Validators.maxLength(150)]],
    goal: ['', Validators.maxLength(1000)],
    startDate: ['', Validators.required],
    endDate: ['', Validators.required]
  });
  this.userRole = this.authService.getUserRole();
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


loadSprintBurndown(sprint: Sprint): void {

  if (this.selectedProjectId === null) {
    return;
  }

  this.burndownLoading = true;
  this.burndownError = '';
  this.burndownAnalytics = null;
  this.selectedSprintName = sprint.name;
  this.selectedSprintStatus = sprint.status;

  this.sprintService.getSprintBurndown(
    this.selectedProjectId,
    sprint.id
  ).subscribe({

    next: (response: SprintBurndown) => {

      // Store sprint analytics
      this.burndownAnalytics = response;

      // Update burndown chart
      this.burndownChartData = {
        labels: response.dates,
        datasets: [
          {
            data: response.idealRemainingTasks,
            label: 'Ideal Remaining Tasks',
            borderColor: '#2196F3',
            backgroundColor: 'rgba(33, 150, 243, 0.1)',
            tension: 0.3
          },
          {
            data: response.actualRemainingTasks,
            label: 'Actual Remaining Tasks',
            borderColor: '#4CAF50',
            backgroundColor: 'rgba(76, 175, 80, 0.1)',
            tension: 0.3
          }
        ]
      };

      this.burndownLoading = false;
    },

    error: (error) => {

      this.burndownError =
        error.error?.message ||
        'Unable to load sprint burndown chart.';

      this.burndownLoading = false;
    }

  });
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
