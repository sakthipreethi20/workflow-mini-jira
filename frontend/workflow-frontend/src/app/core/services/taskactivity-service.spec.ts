import { TestBed } from '@angular/core/testing';

import { TaskactivityService } from './taskactivity-service';

describe('TaskactivityService', () => {
  let service: TaskactivityService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(TaskactivityService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
