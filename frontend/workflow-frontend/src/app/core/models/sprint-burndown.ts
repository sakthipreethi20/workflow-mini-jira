export interface SprintBurndown {
  sprintId: number;
  sprintName: string;
  dates: string[];
  idealRemainingTasks: number[];
  actualRemainingTasks: number[];

  totalTasks: number;
  completedTasks: number;
  remainingTasks: number;
  completionPercentage: number;

  progressStatus: 'AHEAD' | 'ON_TRACK' | 'BEHIND';
}