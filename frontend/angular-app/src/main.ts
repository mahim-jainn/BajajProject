import { bootstrapApplication } from '@angular/platform-browser';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { AppComponent } from './app/app.component';
import { DashboardComponent } from './app/dashboard.component';
bootstrapApplication(AppComponent, { providers: [provideHttpClient(), provideRouter([{ path: '', component: DashboardComponent }, { path: '**', redirectTo: '' }])] }).catch(console.error);
