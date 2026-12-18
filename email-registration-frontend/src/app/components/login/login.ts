import {Component} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormBuilder,FormGroup,ReactiveFormsModule,Validators} from '@angular/forms';
import {Router,RouterLink} from '@angular/router';
import {AuthService} from '../../services/auth';
@Component({
  selector:'app-login',
  standalone:true,
  imports:[CommonModule,ReactiveFormsModule,RouterLink],
  templateUrl:'./login.html',
  styleUrl:'./login.css'
})
export class Login {
  loginForm:FormGroup;
  errorMessage='';
  isLoading=false;
  constructor(private fb:FormBuilder,private authService:AuthService,private router:Router){
    this.loginForm=this.fb.group({
      email: ['',[Validators.required,Validators.email]],
      password: ['', [Validators.required]]
    });
  }
  onLogin():void{
    if (this.isLoading) {
      return;
    }
    if(this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }
    this.errorMessage='';
    this.isLoading=true;
    this.authService.login(this.loginForm.value).subscribe({
      next:(response)=>{
        this.isLoading=false;
        if(response.success) {
          this.router.navigate(['/login-successful']);
        } else {
          this.errorMessage = response.message;
        }
      },
      error:(error)=>{
        this.isLoading=false;
        this.errorMessage=error.error?.message||'Unable to login. Please try again.';
      }
    });
  }
}