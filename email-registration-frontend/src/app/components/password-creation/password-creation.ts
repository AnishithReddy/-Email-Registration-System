import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AbstractControl,FormBuilder,FormGroup,ReactiveFormsModule,ValidationErrors,Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Subscription } from 'rxjs';
import { AuthService } from '../../services/auth';
function passwordMatchValidator(control: AbstractControl):ValidationErrors|null {
  const password=control.get('password')?.value;
  const confirmPassword=control.get('confirmPassword')?.value;
  if (!password || !confirmPassword) {
    return null;
  }
  return password===confirmPassword?null:{passwordMismatch:true};
}
@Component({
  selector: 'app-password-creation',
  standalone: true,
  imports:[CommonModule,ReactiveFormsModule],
  templateUrl: './password-creation.html',
  styleUrl: './password-creation.css'
})
export class PasswordCreation implements OnInit, OnDestroy {
  passwordForm: FormGroup;
  mode:'register'|'reset'='register';
  token='';
  errorMessage='';
  successMessage='';
  isLoading=false;
  isCompleted=false;
  invalidLink=false;
  private querySubscription?: Subscription;
  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private authService: AuthService
  ) {
    this.passwordForm = this.fb.group(
      {
        password:['',[
          Validators.required,
          Validators.minLength(8),
          Validators.maxLength(72),
          Validators.pattern(/^(?=.*[A-Z])(?=.*[a-z])(?=.*\d)(?=.*[^A-Za-z0-9]).+$/)
        ]],confirmPassword: ['',[Validators.required]]
      },{validators: passwordMatchValidator}
    );
  }
  ngOnInit(): void {
    this.querySubscription=this.route.queryParamMap.subscribe(params=>{
      const mode=params.get('mode');
      const token=params.get('token');
      this.passwordForm.reset();
      this.errorMessage = '';
      this.successMessage = '';
      this.isLoading = false;
      this.isCompleted = false;
      this.token = '';
      if (mode !== 'register' && mode !== 'reset') {
        this.invalidLink = true;
        return;
      }
      if (!token || !/^[A-Za-z0-9_-]{43}$/.test(token)) {
        this.invalidLink = true;
        return;
      }
      this.mode = mode;
      this.token = token;
      this.invalidLink = false;
    });
  }
  ngOnDestroy():void {
    this.querySubscription?.unsubscribe();
  }
  get password():AbstractControl|null {
    return this.passwordForm.get('password');
  }
  get confirmPassword():AbstractControl|null {
    return this.passwordForm.get('confirmPassword');
  }
  get hasMinimumLength(): boolean {
    return (this.password?.value||'').length >= 8;
  }
  get hasMaximumLength():boolean{
    const length=(this.password?.value || '').length;
    return length>0 && length<=72;
  }
  get hasUppercase(): boolean {
    return /[A-Z]/.test(this.password?.value || '');
  }
  get hasLowercase(): boolean {
    return /[a-z]/.test(this.password?.value || '');
  }
  get hasNumber(): boolean {
    return /\d/.test(this.password?.value || '');
  }
  get hasSpecialCharacter(): boolean {
    return /[^A-Za-z0-9]/.test(this.password?.value || '');
  }
  onSubmit(): void {
    if(this.invalidLink||this.isLoading||this.isCompleted) {
      return;
    }
    if (this.passwordForm.invalid) {
      this.passwordForm.markAllAsTouched();
      return;
    }
    const request={
      token: this.token,
      password: this.passwordForm.get('password')?.value
    };
    this.errorMessage='';
    this.isLoading=true;
    const requestObservable=this.mode === 'register'?this.authService.createPassword(request):this.authService.resetPassword(request);
    requestObservable.subscribe({
      next: (response)=>{
        this.isLoading=false;
        this.successMessage=response.message;
        this.isCompleted=true;
        this.passwordForm.reset();
        this.token='';
      },
      error:(error)=>{
        this.isLoading=false;
        if (error.status===429) {
          this.errorMessage='Too many attempts. Please try again later.';
        } else {
          this.errorMessage=error.error?.message||'Unable to process your request. The link may be invalid or expired.';
        }
      }
    });
  }
  goToLogin(): void {
    this.router.navigate(['/login']);
  }
}