import {Component} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormBuilder,FormGroup,ReactiveFormsModule,Validators} from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth';
@Component({
  selector:'app-register',
  standalone:true,
  imports:[CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl:'./register.html',
  styleUrl:'./register.css'
})
export class Register {
  registerForm:FormGroup;
  successMessage='';
  errorMessage='';
  isLoading=false;
  constructor(private fb:FormBuilder,private authService:AuthService) {
    this.registerForm=this.fb.group({
      email:['',[Validators.required,Validators.email]]
    });
  }
  onRegister():void{
    if (this.isLoading) {
      return;
    }
    if(this.registerForm.invalid) {
      this.registerForm.markAllAsTouched();
      return;
    }
    this.successMessage='';
    this.errorMessage='';
    this.isLoading=true;
    this.authService.register(this.registerForm.value).subscribe({
      next:(response)=>{
        this.isLoading=false;
        if (response.success){
          this.successMessage=response.message;
          this.registerForm.reset();
        } else {
          this.errorMessage=response.message;
        }
      },
      error:(error)=>{
        this.isLoading=false;
        this.errorMessage=error.error?.message||'Unable to send registration email. Please try again.';
      }
    });
  }
}