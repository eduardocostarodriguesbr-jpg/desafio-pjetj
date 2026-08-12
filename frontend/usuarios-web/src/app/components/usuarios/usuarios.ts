import { CommonModule } from '@angular/common';
import {
  ChangeDetectorRef,
  Component,
  OnInit
} from '@angular/core';
import { FormsModule } from '@angular/forms';

import { Usuario } from '../../models/usuario.model';
import { TipoUsuario } from '../../models/tipo-usuario.model';

import { UsuarioService } from '../../services/usuario.service';
import { TipoUsuarioService } from '../../services/tipo-usuario.service';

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
export class Usuarios implements OnInit {

  usuarios: Usuario[] = [];
  tiposUsuario: TipoUsuario[] = [];

  origemSelecionada = '';

  carregando = false;
  carregandoTipos = false;

  buscaRealizada = false;
  mensagemErro = '';

  constructor(
    private readonly usuarioService: UsuarioService,
    private readonly tipoUsuarioService: TipoUsuarioService,
    private readonly changeDetectorRef: ChangeDetectorRef
  ) {
  }

  ngOnInit(): void {
    this.carregarTiposUsuario();
  }

  private carregarTiposUsuario(): void {

    this.carregandoTipos = true;
    this.mensagemErro = '';

    this.tipoUsuarioService
      .listarTodos()
      .subscribe({
        next: (tipos: TipoUsuario[]) => {

          this.tiposUsuario = tipos;
          this.carregandoTipos = false;

          this.changeDetectorRef.markForCheck();
        },

        error: () => {

          this.tiposUsuario = [];
          this.carregandoTipos = false;

          this.mensagemErro =
            'Não foi possível carregar os tipos de usuário.';

          this.changeDetectorRef.markForCheck();
        }
      });
  }

  buscar(): void {

    if (!this.origemSelecionada) {
      return;
    }

    this.carregando = true;
    this.buscaRealizada = true;
    this.mensagemErro = '';
    this.usuarios = [];

    this.usuarioService
      .buscarPorOrigem(this.origemSelecionada)
      .subscribe({
        next: (usuarios: Usuario[]) => {

          this.usuarios = usuarios;
          this.carregando = false;

          this.changeDetectorRef.markForCheck();
        },

        error: () => {

          this.usuarios = [];
          this.carregando = false;

          this.mensagemErro =
            'Não foi possível buscar os usuários.';

          this.changeDetectorRef.markForCheck();
        }
      });
  }
}