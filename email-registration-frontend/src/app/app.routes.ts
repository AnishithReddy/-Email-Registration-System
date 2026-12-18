import {Routes} from '@angular/router';
import {Login} from './components/login/login';
import {Register} from './components/register/register';
import {PasswordCreation} from './components/password-creation/password-creation';
import {ForgotPassword} from './components/forgot-password/forgot-password';
import {LoginSuccessful} from './components/login-successful/login-successful';
export const routes:Routes=[
    {
        path:'',
        redirectTo:'login',
        pathMatch:'full'
    },
    {
        path:'login',
        component:Login
    },
    {
        path:'register',
        component:Register
    },
    {
        path: 'password-creation',
        component: PasswordCreation
    },
    {
        path:'forgot-password',
        component:ForgotPassword
    },
    {
        path:'login-successful',
        component:LoginSuccessful
    },
    {
        path:'**',
        redirectTo:'login'
    }
];