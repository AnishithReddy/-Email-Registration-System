import {Component} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormBuilder,FormGroup,ReactiveFormsModule,Validators} from '@angular/forms';
import {RouterLink} from '@angular/router';
import {AuthService} from '../../services/auth';
@Component({
  selector:'app-forgot-password',
  standalone:true,
  imports:[CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl:'./forgot-password.html',
  styleUrl:'./forgot-password.css'
})
export class ForgotPassword {
  forgotPasswordForm:FormGroup;
  successMessage='';
  errorMessage='';
  isLoading=false;
  constructor(private fb: FormBuilder,private authService: AuthService) {
    this.forgotPasswordForm = this.fb.group({
      email:['',[Validators.required,Validators.email]]
    });
  }
  onSubmit():void {
    if (this.isLoading) {
      return;
    }
    if(this.forgotPasswordForm.invalid) {
      this.forgotPasswordForm.markAllAsTouched();
      return;
    }
    this.successMessage='';
    this.errorMessage='';
    this.isLoading=true;
    this.authService.forgotPassword(this.forgotPasswordForm.value).subscribe({
      next:(response)=>{
        this.isLoading=false;
        this.successMessage=response.message;
        this.forgotPasswordForm.reset();
      },
      error:(error)=>{
        this.isLoading=false;
        this.errorMessage=error.error?.message||'Unable to process your request. Please try again later.';
      }
    });
  }
}