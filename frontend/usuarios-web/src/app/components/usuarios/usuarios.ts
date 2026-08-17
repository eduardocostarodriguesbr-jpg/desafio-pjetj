import { CommonModule } from '@angular/common';
import {
  ChangeDetectorRef,
  Component,
  OnInit
} from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';

import { Usuario } from '../../models/usuario.model';
import { TipoUsuario } from '../../models/tipo-usuario.model';

import {
  FiltroUsuario,
  PaginaUsuario,
  UsuarioRequest,
  UsuarioService
} from '../../services/usuario.service';

import { TipoUsuarioService } from '../../services/tipo-usuario.service';

interface ErrosFormulario {
  nome?: string;
  matricula?: string;
  dataNascimento?: string;
  email?: string;
  origem?: string;
}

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

  filtro: FiltroUsuario = {
    nome: '',
    matricula: '',
    email: '',
    origem: '',
    ativo: null
  };

  ordenacao = 'atualizadoEm,desc';

  paginaAtual = 0;
  tamanhoPagina = 10;

  totalElementos = 0;
  totalPaginas = 0;

  carregando = false;
  carregandoTipos = false;
  salvando = false;
  alterandoStatus = false;

  buscaRealizada = false;

  mensagemErro = '';
  mensagemSucesso = '';

  modoCadastro = false;

  usuarioSelecionado: Usuario | null = null;
  usuarioAguardandoStatus: Usuario | null = null;

  errosCadastro: ErrosFormulario = {};
  errosEdicao: ErrosFormulario = {};

  formularioCadastro: UsuarioRequest =
    this.criarFormularioVazio();

  formularioEdicao: UsuarioRequest =
    this.criarFormularioVazio();

  constructor(
    private readonly usuarioService: UsuarioService,
    private readonly tipoUsuarioService: TipoUsuarioService,
    private readonly changeDetectorRef: ChangeDetectorRef
  ) {
  }

  ngOnInit(): void {
    this.carregarTiposUsuario();
    this.buscar();
  }

  buscar(): void {
    this.paginaAtual = 0;
    this.carregarUsuarios();
  }

  limparFiltros(): void {

    this.filtro = {
      nome: '',
      matricula: '',
      email: '',
      origem: '',
      ativo: null
    };

    this.paginaAtual = 0;
    this.carregarUsuarios();
  }

  paginaAnterior(): void {

    if (this.paginaAtual <= 0) {
      return;
    }

    this.paginaAtual--;
    this.carregarUsuarios();
  }

  proximaPagina(): void {

    if (this.paginaAtual >= this.totalPaginas - 1) {
      return;
    }

    this.paginaAtual++;
    this.carregarUsuarios();
  }

  alterarTamanhoPagina(): void {
    this.paginaAtual = 0;
    this.carregarUsuarios();
  }

  alterarOrdenacao(): void {
    this.paginaAtual = 0;
    this.carregarUsuarios();
  }

  abrirCadastro(): void {

    this.usuarioSelecionado = null;

    this.formularioEdicao =
      this.criarFormularioVazio();

    this.formularioCadastro =
      this.criarFormularioVazio();

    this.errosCadastro = {};
    this.errosEdicao = {};

    this.modoCadastro = true;

    this.mensagemErro = '';
    this.mensagemSucesso = '';
  }

  cancelarCadastro(): void {

    this.modoCadastro = false;

    this.formularioCadastro =
      this.criarFormularioVazio();

    this.errosCadastro = {};
    this.mensagemErro = '';
  }

  salvarCadastro(): void {

    this.errosCadastro = {};
    this.mensagemErro = '';
    this.mensagemSucesso = '';

    if (
      !this.validarFormulario(
        this.formularioCadastro,
        this.errosCadastro
      )
    ) {
      return;
    }

    this.salvando = true;

    const request =
      this.normalizarRequest(
        this.formularioCadastro
      );

    this.usuarioService
      .cadastrar(request)
      .subscribe({

        next: () => {

          this.salvando = false;
          this.modoCadastro = false;

          this.formularioCadastro =
            this.criarFormularioVazio();

          this.errosCadastro = {};

          this.mensagemSucesso =
            'Usuário cadastrado com sucesso.';

          this.paginaAtual = 0;

          this.carregarUsuarios();

          this.changeDetectorRef
            .markForCheck();
        },

        error: (erro: HttpErrorResponse) => {

          this.salvando = false;

          this.tratarErroFormulario(
            erro,
            this.errosCadastro,
            'Não foi possível cadastrar o usuário.'
          );

          this.changeDetectorRef
            .markForCheck();
        }
      });
  }

  editarUsuario(
    usuario: Usuario
  ): void {

    this.modoCadastro = false;

    this.formularioCadastro =
      this.criarFormularioVazio();

    this.errosCadastro = {};
    this.errosEdicao = {};

    this.usuarioSelecionado = usuario;

    this.formularioEdicao = {
      nome: usuario.nome,
      matricula: usuario.matricula,
      dataNascimento:
        usuario.dataNascimento ?? '',
      email: usuario.email,
      origem: usuario.origem
    };

    this.mensagemErro = '';
    this.mensagemSucesso = '';
  }

  cancelarEdicao(): void {

    this.usuarioSelecionado = null;

    this.formularioEdicao =
      this.criarFormularioVazio();

    this.errosEdicao = {};
    this.mensagemErro = '';
  }

  salvarEdicao(): void {

    if (!this.usuarioSelecionado) {
      return;
    }

    this.errosEdicao = {};
    this.mensagemErro = '';
    this.mensagemSucesso = '';

    if (
      !this.validarFormulario(
        this.formularioEdicao,
        this.errosEdicao
      )
    ) {
      return;
    }

    this.salvando = true;

    const request =
      this.normalizarRequest(
        this.formularioEdicao
      );

    this.usuarioService
      .atualizar(
        this.usuarioSelecionado.id,
        request
      )
      .subscribe({

        next: () => {

          this.salvando = false;

          this.mensagemSucesso =
            'Usuário atualizado com sucesso.';

          this.usuarioSelecionado = null;

          this.formularioEdicao =
            this.criarFormularioVazio();

          this.errosEdicao = {};

          this.carregarUsuarios();

          this.changeDetectorRef
            .markForCheck();
        },

        error: (erro: HttpErrorResponse) => {

          this.salvando = false;

          this.tratarErroFormulario(
            erro,
            this.errosEdicao,
            'Não foi possível atualizar o usuário.'
          );

          this.changeDetectorRef
            .markForCheck();
        }
      });
  }

  solicitarAlteracaoStatus(
    usuario: Usuario
  ): void {

    this.usuarioAguardandoStatus = usuario;

    this.mensagemErro = '';
    this.mensagemSucesso = '';
  }

  cancelarAlteracaoStatus(): void {
    this.usuarioAguardandoStatus = null;
  }

  confirmarAlteracaoStatus(): void {

    if (!this.usuarioAguardandoStatus) {
      return;
    }

    const usuario =
      this.usuarioAguardandoStatus;

    const novoStatus =
      !usuario.ativo;

    this.alterandoStatus = true;

    this.mensagemErro = '';
    this.mensagemSucesso = '';

    this.usuarioService
      .alterarStatus(
        usuario.id,
        novoStatus
      )
      .subscribe({

        next: () => {

          this.alterandoStatus = false;
          this.usuarioAguardandoStatus = null;

          this.mensagemSucesso =
            novoStatus
              ? 'Usuário ativado com sucesso.'
              : 'Usuário inativado com sucesso.';

          this.carregarUsuarios();

          this.changeDetectorRef
            .markForCheck();
        },

        error: (erro: HttpErrorResponse) => {

          this.alterandoStatus = false;

          this.mensagemErro =
            this.obterMensagemErroHttp(
              erro,
              'Não foi possível alterar o status do usuário.'
            );

          this.changeDetectorRef
            .markForCheck();
        }
      });
  }

  limparErroCadastro(
    campo: keyof ErrosFormulario
  ): void {

    delete this.errosCadastro[campo];
  }

  limparErroEdicao(
    campo: keyof ErrosFormulario
  ): void {

    delete this.errosEdicao[campo];
  }

  private validarFormulario(
    formulario: UsuarioRequest,
    erros: ErrosFormulario
  ): boolean {

    let valido = true;

    const nome =
      formulario.nome.trim();

    const matricula =
      formulario.matricula?.trim() ?? '';

    const email =
      formulario.email.trim();

    const origem =
      formulario.origem.trim();

    if (!nome) {

      erros.nome =
        'Informe o nome do usuário.';

      valido = false;

    } else if (nome.length > 150) {

      erros.nome =
        'O nome deve possuir no máximo 150 caracteres.';

      valido = false;
    }

    if (matricula.length > 30) {

      erros.matricula =
        'A matrícula deve possuir no máximo 30 caracteres.';

      valido = false;
    }

    if (!formulario.dataNascimento) {

      erros.dataNascimento =
        'Informe a data de nascimento.';

      valido = false;

    } else if (
      !this.dataIsoValida(
        formulario.dataNascimento
      )
    ) {

      erros.dataNascimento =
        'Informe uma data de nascimento válida.';

      valido = false;

    } else if (
      !this.dataNascimentoAnteriorHoje(
        formulario.dataNascimento
      )
    ) {

      erros.dataNascimento =
        'A data de nascimento deve ser anterior à data atual.';

      valido = false;
    }

    if (!email) {

      erros.email =
        'Informe o e-mail do usuário.';

      valido = false;

    } else if (email.length > 150) {

      erros.email =
        'O e-mail deve possuir no máximo 150 caracteres.';

      valido = false;

    } else if (!this.emailValido(email)) {

      erros.email =
        'Informe um endereço de e-mail válido.';

      valido = false;
    }

    if (!origem) {

      erros.origem =
        'Informe o tipo de usuário.';

      valido = false;

    } else if (origem.length !== 1) {

      erros.origem =
        'O código do tipo de usuário deve possuir 1 caractere.';

      valido = false;
    }

    return valido;
  }

  private dataIsoValida(
    data: string
  ): boolean {

    const resultado =
      /^(\d{4})-(\d{2})-(\d{2})$/
        .exec(data);

    if (!resultado) {
      return false;
    }

    const ano =
      Number(resultado[1]);

    const mes =
      Number(resultado[2]);

    const dia =
      Number(resultado[3]);

    const dataCriada =
      new Date(
        ano,
        mes - 1,
        dia
      );

    return (
      dataCriada.getFullYear() === ano &&
      dataCriada.getMonth() === mes - 1 &&
      dataCriada.getDate() === dia
    );
  }

  private dataNascimentoAnteriorHoje(
    dataNascimento: string
  ): boolean {

    const hoje =
      new Date();

    const hojeSemHorario =
      new Date(
        hoje.getFullYear(),
        hoje.getMonth(),
        hoje.getDate()
      );

    const [
      ano,
      mes,
      dia
    ] = dataNascimento
      .split('-')
      .map(Number);

    const nascimento =
      new Date(
        ano,
        mes - 1,
        dia
      );

    return nascimento < hojeSemHorario;
  }

  private emailValido(
    email: string
  ): boolean {

    const regex =
      /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

    return regex.test(
      email.trim()
    );
  }

  private tratarErroFormulario(
    erro: HttpErrorResponse,
    errosFormulario: ErrosFormulario,
    mensagemPadrao: string
  ): void {

    const messages =
      erro.error?.messages;

    if (
      messages &&
      typeof messages === 'object'
    ) {

      let encontrouErroCampo = false;

      Object.keys(messages)
        .forEach((campo) => {

          if (
            this.campoFormularioValido(
              campo
            )
          ) {

            errosFormulario[
              campo as keyof ErrosFormulario
            ] = String(
              messages[campo]
            );

            encontrouErroCampo = true;
          }
        });

      if (encontrouErroCampo) {
        return;
      }
    }

    this.mensagemErro =
      this.obterMensagemErroHttp(
        erro,
        mensagemPadrao
      );
  }

  private obterMensagemErroHttp(
    erro: HttpErrorResponse,
    mensagemPadrao: string
  ): string {

    if (erro.status === 0) {

      return (
        'Não foi possível conectar ao servidor. ' +
        'Verifique se a API está em execução.'
      );
    }

    if (
      erro.error?.message &&
      typeof erro.error.message === 'string'
    ) {

      return erro.error.message;
    }

    if (erro.status === 401) {

      return (
        'Você não está autenticado para realizar esta operação.'
      );
    }

    if (erro.status === 403) {

      return (
        'Você não possui permissão para realizar esta operação.'
      );
    }

    if (erro.status === 404) {

      return (
        'O usuário informado não foi encontrado.'
      );
    }

    if (erro.status >= 500) {

      return (
        'O servidor encontrou um erro ao processar a operação.'
      );
    }

    return mensagemPadrao;
  }

  private campoFormularioValido(
    campo: string
  ): campo is keyof ErrosFormulario {

    return [
      'nome',
      'matricula',
      'dataNascimento',
      'email',
      'origem'
    ].includes(campo);
  }

  private normalizarRequest(
    formulario: UsuarioRequest
  ): UsuarioRequest {

    return {
      nome:
        formulario.nome.trim(),

      matricula:
        formulario.matricula?.trim() ||
        null,

      dataNascimento:
        formulario.dataNascimento,

      email:
        formulario.email.trim(),

      origem:
        formulario.origem.trim()
    };
  }

  private criarFormularioVazio():
    UsuarioRequest {

    return {
      nome: '',
      matricula: null,
      dataNascimento: '',
      email: '',
      origem: ''
    };
  }

  private carregarUsuarios(): void {

    this.carregando = true;
    this.buscaRealizada = true;
    this.mensagemErro = '';

    this.usuarioService
      .pesquisar(
        this.filtro,
        this.paginaAtual,
        this.tamanhoPagina,
        this.ordenacao
      )
      .subscribe({

        next: (
          pagina: PaginaUsuario
        ) => {

          this.usuarios =
            pagina.content;

          this.totalElementos =
            pagina.totalElements;

          this.totalPaginas =
            pagina.totalPages;

          this.paginaAtual =
            pagina.number;

          this.tamanhoPagina =
            pagina.size;

          this.carregando = false;

          this.changeDetectorRef
            .markForCheck();
        },

        error: (
          erro: HttpErrorResponse
        ) => {

          this.usuarios = [];
          this.totalElementos = 0;
          this.totalPaginas = 0;

          this.carregando = false;

          this.mensagemErro =
            this.obterMensagemErroHttp(
              erro,
              'Não foi possível carregar os usuários.'
            );

          this.changeDetectorRef
            .markForCheck();
        }
      });
  }

  private carregarTiposUsuario(): void {

    this.carregandoTipos = true;

    this.tipoUsuarioService
      .listarTodos()
      .subscribe({

        next: (
          tipos: TipoUsuario[]
        ) => {

          this.tiposUsuario = tipos;
          this.carregandoTipos = false;

          this.changeDetectorRef
            .markForCheck();
        },

        error: (
          erro: HttpErrorResponse
        ) => {

          this.tiposUsuario = [];
          this.carregandoTipos = false;

          this.mensagemErro =
            this.obterMensagemErroHttp(
              erro,
              'Não foi possível carregar os tipos de usuário.'
            );

          this.changeDetectorRef
            .markForCheck();
        }
      });
  }
}