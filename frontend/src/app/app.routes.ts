import { Routes } from '@angular/router';
import { LayoutComponent } from './layout/layout.component';
import { LoginComponent } from './auth/login.component';
import { ProjectListComponent } from './projects/project-list.component';
import { ProjectFormComponent } from './projects/project-form.component';
import { ProjectDeleteComponent } from './projects/project-delete.component';
import { ProjectTasksComponent } from './projects/project-tasks.component';
import { ReportesComponent } from './reports/reportes.component';
import { ApiStatusComponent } from './status/api-status.component';
import { MisTareasComponent } from './tasks/mis-tareas.component';
import { UsuariosComponent } from './users/usuarios.component';
import { VencidosComponent } from './projects/vencidos.component';
import { ActividadComponent } from './activity/actividad.component';
import { authGuard } from './guards/auth.guard';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  {
    path: '',
    component: LayoutComponent,
    canActivate: [authGuard],
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'projects' },
      { path: 'projects', component: ProjectListComponent },
      { path: 'projects/nuevo', component: ProjectFormComponent },
      { path: 'projects/vencidos', component: VencidosComponent },
      { path: 'projects/:id/tareas', component: ProjectTasksComponent },
      { path: 'projects/:id/editar', component: ProjectFormComponent },
      { path: 'projects/:id/eliminar', component: ProjectDeleteComponent },
      { path: 'reportes', component: ReportesComponent },
      { path: 'actividad', component: ActividadComponent },
      { path: 'mis-tareas', component: MisTareasComponent },
      { path: 'usuarios', component: UsuariosComponent },
      { path: 'estado-api', component: ApiStatusComponent }
    ]
  },
  { path: '**', redirectTo: 'projects' }
];
