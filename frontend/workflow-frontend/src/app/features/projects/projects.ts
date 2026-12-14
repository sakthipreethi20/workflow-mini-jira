import { Component } from '@angular/core';
import { ProjectService } from '../../core/services/project.service';
import { Project } from '../../core/models/project';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';

@Component({
  selector: 'app-projects',
  imports: [ReactiveFormsModule],
  templateUrl: './projects.html',
  styleUrl: './projects.scss',
})
export class Projects {

  projects: Project[] = [];
  loading = false;
  errorMessage = '';
  projectForm!: FormGroup;
showCreateForm = false;
saving = false;
successMessage = '';
editingProjectId: number | null = null;

  constructor(private projectService: ProjectService,
    private fb: FormBuilder
  ) {}

  ngOnInit(): void {
     this.projectForm = this.fb.group({
    name: ['', Validators.required],
    description: ['']
  });

  this.loadProjects();
    
  }

  loadProjects(): void {
    this.loading = true;
    this.errorMessage = '';

    this.projectService.getMyProjects().subscribe({
      next: (response) => {
        this.projects = response;
        this.loading = false;
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message || 'Unable to load projects.';
        this.loading = false;
      }
    });
  }


createProject(): void {

  if (this.projectForm.invalid) {
    this.projectForm.markAllAsTouched();
    return;
  }

  this.saving = true;
  this.errorMessage = '';
  this.successMessage = '';

  const projectData = {
    name: this.projectForm.value.name,
    description: this.projectForm.value.description
  };

  this.projectService.createProject(projectData).subscribe({

    next: (response) => {
      this.projects = [...this.projects, response];

      this.projectForm.reset({
        name: '',
        description: ''
      });

      this.showCreateForm = false;
      this.saving = false;
      this.successMessage = 'Project created successfully!';
    },

    error: (error) => {
      this.saving = false;
      this.errorMessage =
        error.error?.message || 'Failed to create project.';
    }

  });
}
editProject(project: Project): void {
  this.editingProjectId = project.id;
  this.showCreateForm = true;
  this.successMessage = '';

  this.projectForm.patchValue({
    name: project.name,
    description: project.description
  });
}

updateProject(): void {

  if (this.projectForm.invalid || this.editingProjectId === null) {
    this.projectForm.markAllAsTouched();
    return;
  }

  this.saving = true;
  this.errorMessage = '';

  const projectData = {
    name: this.projectForm.value.name,
    description: this.projectForm.value.description
  };

  this.projectService.updateProject(
    this.editingProjectId,
    projectData
  ).subscribe({

    next: (updatedProject) => {
      this.projects = this.projects.map(project =>
        project.id === updatedProject.id ? updatedProject : project
      );

      this.cancelForm();
      this.successMessage = 'Project updated successfully!';
    },

    error: (error) => {
      this.saving = false;
      this.errorMessage =
        error.error?.message || 'Failed to update project.';
    }

  });
}

cancelForm(): void {
  this.showCreateForm = false;
  this.editingProjectId = null;
  this.saving = false;

  this.projectForm.reset({
    name: '',
    description: ''
  });
}


deleteProject(project: Project): void {

  const confirmed = confirm(
    `Are you sure you want to delete "${project.name}"?`
  );

  if (!confirmed) {
    return;
  }

  this.errorMessage = '';
  this.successMessage = '';

  this.projectService.deleteProject(project.id).subscribe({

    next: () => {
      this.projects = this.projects.filter(
        p => p.id !== project.id
      );

      this.successMessage = 'Project deleted successfully!';
    },

    error: (error) => {
      this.errorMessage =
        error.error?.message || 'Failed to delete project.';
    }

  });
}


}
