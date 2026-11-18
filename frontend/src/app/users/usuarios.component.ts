import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Usuario } from '../models/usuario.model';
import { UsuarioService } from '../services/usuario.service';
import { AuthService } from '../services/auth.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-usuarios',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './usuarios.component.html',
  styleUrl: './usuarios.component.css'
})
export class UsuariosComponent implements OnInit {
  private readonly usuarioService = inject(UsuarioService);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);

  usuarios: Usuario[] = [];
  cargando = true;
  enviando = false;
  error = '';
  ok = '';

  form = this.fb.group({
    username: ['', [Validators.required, Validators.minLength(3)]],
    password: ['', [Validators.required, Validators.minLength(6)]],
    rol: ['OPERADOR', Validators.required]
  });

  ngOnInit(): void {
    if (!this.authService.esAdmin) {
      this.router.navigate(['/projects']);
      return;
    }
    this.cargar();
  }

  cargar(): void {
    this.cargando = true;
    this.error = '';
    this.usuarioService.listarTodos().subscribe({
      next: (data) => {
        this.usuarios = data;
        this.cargando = false;
      },
      error: () => {
        this.error = 'No se pudo listar usuarios (requiere ADMIN).';
        this.cargando = false;
      }
    });
  }

  crear(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.enviando = true;
    this.error = '';
    this.ok = '';
    const payload = this.form.getRawValue() as {
      username: string;
      password: string;
      rol: string;
    };
    this.usuarioService.crear(payload).subscribe({
      next: () => {
        this.ok = `Usuario ${payload.username} creado.`;
        this.form.reset({ username: '', password: '', rol: 'OPERADOR' });
        this.enviando = false;
        this.cargar();
      },
      error: (err) => {
        this.error = err.status === 409
          ? 'El username ya existe.'
          : 'No se pudo crear el usuario.';
        this.enviando = false;
      }
    });
  }
}
