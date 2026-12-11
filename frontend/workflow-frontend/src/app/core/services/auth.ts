
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { LoginResponse } from '../models/login-response';

@Injectable({
  providedIn: 'root'
})
export class Auth {

  private apiUrl = 'http://localhost:8080/api/users';

  constructor(private http: HttpClient) {}

  login(email: string, password: string): Observable<LoginResponse> {

    return this.http.post<LoginResponse>(
      `${this.apiUrl}/login`,
      { email, password }
    ).pipe(
      tap(response => {
  sessionStorage.setItem('authToken', response.token);
  sessionStorage.setItem('userName', response.fullName);
  sessionStorage.setItem('userEmail', response.email);

 
})
    );
  }

  logout(): void {
  sessionStorage.removeItem('authToken');
  sessionStorage.removeItem('userName');
  sessionStorage.removeItem('userEmail');
}
}
