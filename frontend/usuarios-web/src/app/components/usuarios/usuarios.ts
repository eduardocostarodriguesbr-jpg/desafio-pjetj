import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { Usuario } from '../../models/usuario.model';
import { UsuarioService } from '../../services/usuario.service';

@Component({
  selector: 'app-usuarios',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './usuarios.html',
  styleUrl: './usuarios.css'
})
export class Usuarios {

  origemSelecionada = 'E';

  usuarios: Usuario[] = [];

  carregando = false;

  mensagemErro = '';

  readonly origens = [
    { codigo: 'M', descricao: 'Magistrado' },
    { codigo: 'F', descricao: 'Funcionário' },
    { codigo: 'T', descricao: 'Terceirizado' },
    { codigo: 'A', descricao: 'Aposentado' },
    { codigo: 'P', descricao: 'Pensionista' },
    { codigo: 'C', descricao: 'Cotista' },
    { codigo: 'E', descricao: 'Externo' }
  ];

  constructor(
    private readonly usuarioService: UsuarioService
  ) {
  }

  buscar(): void {

    this.carregando = true;
    this.mensagemErro = '';

    this.usuarioService
      .buscarPorOrigem(this.origemSelecionada)
      .subscribe({
        next: (usuarios: Usuario[]) => {
          this.usuarios = usuarios;
          this.carregando = false;
        },

        error: () => {
          this.usuarios = [];
          this.mensagemErro = 'Não foi possível carregar os usuários.';
          this.carregando = false;
        }
      });
  }
}