import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
export interface LoginRequest {
  email:string;
  password:string;
}
export interface LoginResponse {
  success:boolean;
  message:string;
  email:string|null;
}
export interface RegisterRequest {
  email:string;
}
export interface ForgotPasswordRequest {
  email:string;
}
export interface SetPasswordRequest {
  token:string;
  password:string;
}
export interface ResetPasswordRequest {
  token:string;
  password:string;
}
export interface ApiResponse {
  success:boolean;
  message:string;
  email:string|null;
}
@Injectable({providedIn: 'root'})
export class AuthService {
  private readonly apiUrl='http://localhost:8081/api';
  constructor(private http: HttpClient) {}
  login(request: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.apiUrl}/auth/login`,request);
  }
  register(request: RegisterRequest): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(`${this.apiUrl}/users/register`,request);
  }
  forgotPassword(request: ForgotPasswordRequest): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(`${this.apiUrl}/users/forgot-password`,request);
  }
  createPassword(request: SetPasswordRequest): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(`${this.apiUrl}/users/password-creation`,request);
  }
  resetPassword(request: ResetPasswordRequest): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(`${this.apiUrl}/users/reset-password`,request);
  }
}