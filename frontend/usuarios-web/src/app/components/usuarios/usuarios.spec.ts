import {
  ComponentFixture,
  TestBed
} from '@angular/core/testing';

import {
  of,
  throwError
} from 'rxjs';

import {
  HttpErrorResponse
} from '@angular/common/http';

import { Usuarios } from './usuarios';

import {
  PaginaUsuario,
  UsuarioService
} from '../../services/usuario.service';

import {
  TipoUsuarioService
} from '../../services/tipo-usuario.service';

import {
  Usuario
} from '../../models/usuario.model';

import {
  TipoUsuario
} from '../../models/tipo-usuario.model';


describe('Usuarios', () => {

  let component: Usuarios;
  let fixture: ComponentFixture<Usuarios>;

  const usuarioServiceMock = {
    pesquisar: vi.fn(),
    cadastrar: vi.fn(),
    atualizar: vi.fn(),
    alterarStatus: vi.fn()
  };

  const tipoUsuarioServiceMock = {
    listarTodos: vi.fn()
  };

  const tiposMock: TipoUsuario[] = [
    {
      origem: 'M',
      descricao: 'Magistrado'
    },
    {
      origem: 'F',
      descricao: 'Funcionário'
    },
    {
      origem: 'E',
      descricao: 'Externo'
    }
  ];

  const usuariosMock: Usuario[] = [
    {
      id: 3,
      nome: 'Mariana Costa',
      matricula: null,
      dataNascimento: '1995-11-05',
      email: 'mariana.costa@exemplo.com',
      origem: 'E',
      tipoUsuario: 'Externo',
      ativo: true,
      criadoEm: '2026-08-17T10:00:00',
      atualizadoEm: '2026-08-17T10:00:00'
    },
    {
      id: 4,
      nome: 'Pedro Alves',
      matricula: null,
      dataNascimento: '1988-02-17',
      email: 'pedro.alves@exemplo.com',
      origem: 'E',
      tipoUsuario: 'Externo',
      ativo: false,
      criadoEm: '2026-08-17T11:00:00',
      atualizadoEm: '2026-08-17T11:00:00'
    }
  ];

  const paginaVazia: PaginaUsuario = {
    content: [],
    totalElements: 0,
    totalPages: 0,
    number: 0,
    size: 10,
    first: true,
    last: true,
    empty: true
  };

  const paginaComUsuarios: PaginaUsuario = {
    content: usuariosMock,
    totalElements: 2,
    totalPages: 1,
    number: 0,
    size: 10,
    first: true,
    last: true,
    empty: false
  };


  beforeEach(() => {

    usuarioServiceMock.pesquisar.mockReset();
    usuarioServiceMock.cadastrar.mockReset();
    usuarioServiceMock.atualizar.mockReset();
    usuarioServiceMock.alterarStatus.mockReset();

    tipoUsuarioServiceMock.listarTodos.mockReset();

    usuarioServiceMock.pesquisar
      .mockReturnValue(
        of(paginaVazia)
      );

    tipoUsuarioServiceMock.listarTodos
      .mockReturnValue(
        of(tiposMock)
      );

    TestBed.configureTestingModule({
      imports: [
        Usuarios
      ],
      providers: [
        {
          provide: UsuarioService,
          useValue: usuarioServiceMock
        },
        {
          provide: TipoUsuarioService,
          useValue: tipoUsuarioServiceMock
        }
      ]
    });

    fixture =
      TestBed.createComponent(Usuarios);

    component =
      fixture.componentInstance;

    fixture.detectChanges();
  });


  it(
    'deve carregar os tipos de usuário ao inicializar',
    () => {

      expect(
        tipoUsuarioServiceMock.listarTodos
      ).toHaveBeenCalledTimes(1);

      expect(
        component.tiposUsuario.length
      ).toBe(3);

      expect(
        component.tiposUsuario[0].descricao
      ).toBe('Magistrado');

      expect(
        component.carregandoTipos
      ).toBe(false);
    }
  );


  it(
    'deve realizar busca inicial ao inicializar',
    () => {

      expect(
        usuarioServiceMock.pesquisar
      ).toHaveBeenCalledTimes(1);

      expect(
        usuarioServiceMock.pesquisar
      ).toHaveBeenCalledWith(
        component.filtro,
        0,
        10,
        'atualizadoEm,desc'
      );

      expect(
        component.buscaRealizada
      ).toBe(true);

      expect(
        component.carregando
      ).toBe(false);
    }
  );


  it(
    'deve carregar usuários retornados pelo serviço',
    () => {

      usuarioServiceMock.pesquisar
        .mockReturnValue(
          of(paginaComUsuarios)
        );

      component.filtro.origem = 'E';

      component.buscar();

      expect(
        usuarioServiceMock.pesquisar
      ).toHaveBeenLastCalledWith(
        component.filtro,
        0,
        10,
        'atualizadoEm,desc'
      );

      expect(
        component.usuarios.length
      ).toBe(2);

      expect(
        component.usuarios[0].nome
      ).toBe('Mariana Costa');

      expect(
        component.totalElementos
      ).toBe(2);

      expect(
        component.totalPaginas
      ).toBe(1);

      expect(
        component.carregando
      ).toBe(false);

      expect(
        component.mensagemErro
      ).toBe('');
    }
  );


  it(
    'deve exibir na tabela os usuários retornados pelo serviço',
    () => {

      usuarioServiceMock.pesquisar
        .mockReturnValue(
          of(paginaComUsuarios)
        );

      component.filtro.origem = 'E';

      component.buscar();

      fixture.detectChanges();

      const elemento: HTMLElement =
        fixture.nativeElement;

      const linhas =
        elemento.querySelectorAll(
          'tbody tr'
        );

      expect(
        linhas.length
      ).toBe(2);

      expect(
        elemento.textContent
      ).toContain(
        'Mariana Costa'
      );

      expect(
        elemento.textContent
      ).toContain(
        'Pedro Alves'
      );
    }
  );


  it(
    'deve manter a tabela vazia quando o serviço não retornar usuários',
    () => {

      usuarioServiceMock.pesquisar
        .mockReturnValue(
          of(paginaVazia)
        );

      component.buscar();

      fixture.detectChanges();

      const elemento: HTMLElement =
        fixture.nativeElement;

      const linhas =
        elemento.querySelectorAll(
          'tbody tr'
        );

      expect(
        component.usuarios.length
      ).toBe(0);

      expect(
        linhas.length
      ).toBe(0);

      expect(
        component.totalElementos
      ).toBe(0);

      expect(
        component.carregando
      ).toBe(false);

      expect(
        component.mensagemErro
      ).toBe('');

      expect(
        elemento.textContent
      ).toContain(
        'Nenhum usuário encontrado.'
      );
    }
  );


  it(
    'deve limpar os filtros e realizar nova consulta',
    () => {

      component.filtro = {
        nome: 'Mariana',
        matricula: '123',
        email: 'teste@teste.com',
        origem: 'E',
        ativo: true
      };

      component.paginaAtual = 2;

      component.limparFiltros();

      expect(
        component.filtro
      ).toEqual({
        nome: '',
        matricula: '',
        email: '',
        origem: '',
        ativo: null
      });

      expect(
        component.paginaAtual
      ).toBe(0);

      expect(
        usuarioServiceMock.pesquisar
      ).toHaveBeenLastCalledWith(
        component.filtro,
        0,
        10,
        'atualizadoEm,desc'
      );
    }
  );


  it(
    'deve voltar para a primeira página ao realizar nova busca',
    () => {

      component.paginaAtual = 3;

      component.buscar();

      expect(
        component.paginaAtual
      ).toBe(0);

      expect(
        usuarioServiceMock.pesquisar
      ).toHaveBeenLastCalledWith(
        component.filtro,
        0,
        10,
        'atualizadoEm,desc'
      );
    }
  );


  it(
    'deve avançar para a próxima página quando houver página disponível',
    () => {

      component.paginaAtual = 0;
      component.totalPaginas = 3;

      usuarioServiceMock.pesquisar
        .mockReturnValue(
          of({
            ...paginaVazia,
            number: 1,
            totalPages: 3,
            first: false,
            last: false
          })
        );

      component.proximaPagina();

      expect(
        component.paginaAtual
      ).toBe(1);

      expect(
        usuarioServiceMock.pesquisar
      ).toHaveBeenLastCalledWith(
        component.filtro,
        1,
        10,
        'atualizadoEm,desc'
      );
    }
  );


  it(
    'não deve avançar além da última página',
    () => {

      component.paginaAtual = 2;
      component.totalPaginas = 3;

      const chamadasAntes =
        usuarioServiceMock.pesquisar
          .mock.calls.length;

      component.proximaPagina();

      expect(
        component.paginaAtual
      ).toBe(2);

      expect(
        usuarioServiceMock.pesquisar
          .mock.calls.length
      ).toBe(chamadasAntes);
    }
  );


  it(
    'deve retornar para a página anterior quando possível',
    () => {

      component.paginaAtual = 2;
      component.totalPaginas = 3;

      usuarioServiceMock.pesquisar
        .mockReturnValue(
          of({
            ...paginaVazia,
            number: 1,
            totalPages: 3,
            first: false,
            last: false
          })
        );

      component.paginaAnterior();

      expect(
        component.paginaAtual
      ).toBe(1);

      expect(
        usuarioServiceMock.pesquisar
      ).toHaveBeenLastCalledWith(
        component.filtro,
        1,
        10,
        'atualizadoEm,desc'
      );
    }
  );


  it(
    'não deve retornar antes da primeira página',
    () => {

      component.paginaAtual = 0;

      const chamadasAntes =
        usuarioServiceMock.pesquisar
          .mock.calls.length;

      component.paginaAnterior();

      expect(
        component.paginaAtual
      ).toBe(0);

      expect(
        usuarioServiceMock.pesquisar
          .mock.calls.length
      ).toBe(chamadasAntes);
    }
  );


  it(
    'deve abrir o formulário de cadastro',
    () => {

      component.mensagemErro =
        'Erro anterior';

      component.mensagemSucesso =
        'Sucesso anterior';

      component.abrirCadastro();

      expect(
        component.modoCadastro
      ).toBe(true);

      expect(
        component.usuarioSelecionado
      ).toBeNull();

      expect(
        component.formularioCadastro
      ).toEqual({
        nome: '',
        matricula: null,
        dataNascimento: '',
        email: '',
        origem: ''
      });

      expect(
        component.mensagemErro
      ).toBe('');

      expect(
        component.mensagemSucesso
      ).toBe('');
    }
  );


  it(
    'deve validar campos obrigatórios antes de cadastrar',
    () => {

      component.abrirCadastro();

      component.salvarCadastro();

      expect(
        usuarioServiceMock.cadastrar
      ).not.toHaveBeenCalled();

      expect(
        component.errosCadastro.nome
      ).toBe(
        'Informe o nome do usuário.'
      );

      expect(
        component.errosCadastro.dataNascimento
      ).toBe(
        'Informe a data de nascimento.'
      );

      expect(
        component.errosCadastro.email
      ).toBe(
        'Informe o e-mail do usuário.'
      );

      expect(
        component.errosCadastro.origem
      ).toBe(
        'Informe o tipo de usuário.'
      );
    }
  );


  it(
    'deve rejeitar data de nascimento inválida',
    () => {

      component.abrirCadastro();

      component.formularioCadastro = {
        nome: 'Usuário Teste',
        matricula: null,
        dataNascimento: '2024-02-31',
        email: 'usuario@teste.com',
        origem: 'E'
      };

      component.salvarCadastro();

      expect(
        usuarioServiceMock.cadastrar
      ).not.toHaveBeenCalled();

      expect(
        component.errosCadastro.dataNascimento
      ).toBe(
        'Informe uma data de nascimento válida.'
      );
    }
  );


  it(
    'deve rejeitar data de nascimento atual',
    () => {

      const hoje =
        new Date();

      const ano =
        hoje.getFullYear();

      const mes =
        String(
          hoje.getMonth() + 1
        ).padStart(2, '0');

      const dia =
        String(
          hoje.getDate()
        ).padStart(2, '0');

      component.abrirCadastro();

      component.formularioCadastro = {
        nome: 'Usuário Teste',
        matricula: null,
        dataNascimento:
          `${ano}-${mes}-${dia}`,
        email: 'usuario@teste.com',
        origem: 'E'
      };

      component.salvarCadastro();

      expect(
        usuarioServiceMock.cadastrar
      ).not.toHaveBeenCalled();

      expect(
        component.errosCadastro.dataNascimento
      ).toBe(
        'A data de nascimento deve ser anterior à data atual.'
      );
    }
  );


  it(
    'deve rejeitar e-mail inválido no cadastro',
    () => {

      component.abrirCadastro();

      component.formularioCadastro = {
        nome: 'Usuário Teste',
        matricula: null,
        dataNascimento: '1990-01-01',
        email: 'email-invalido',
        origem: 'E'
      };

      component.salvarCadastro();

      expect(
        usuarioServiceMock.cadastrar
      ).not.toHaveBeenCalled();

      expect(
        component.errosCadastro.email
      ).toBe(
        'Informe um endereço de e-mail válido.'
      );
    }
  );


  it(
    'deve cadastrar usuário válido e atualizar a listagem',
    () => {

      usuarioServiceMock.cadastrar
        .mockReturnValue(
          of(usuariosMock[0])
        );

      component.abrirCadastro();

      component.formularioCadastro = {
        nome: '  Mariana Costa  ',
        matricula: '   ',
        dataNascimento: '1995-11-05',
        email: '  mariana.costa@exemplo.com  ',
        origem: ' E '
      };

      component.salvarCadastro();

      expect(
        usuarioServiceMock.cadastrar
      ).toHaveBeenCalledWith({
        nome: 'Mariana Costa',
        matricula: null,
        dataNascimento: '1995-11-05',
        email: 'mariana.costa@exemplo.com',
        origem: 'E'
      });

      expect(
        component.salvando
      ).toBe(false);

      expect(
        component.modoCadastro
      ).toBe(false);

      expect(
        component.mensagemSucesso
      ).toBe(
        'Usuário cadastrado com sucesso.'
      );

      expect(
        component.paginaAtual
      ).toBe(0);

      expect(
        usuarioServiceMock.pesquisar
      ).toHaveBeenCalledTimes(2);
    }
  );


  it(
    'deve abrir usuário para edição',
    () => {

      const usuario =
        usuariosMock[0];

      component.editarUsuario(
        usuario
      );

      expect(
        component.usuarioSelecionado
      ).toBe(usuario);

      expect(
        component.modoCadastro
      ).toBe(false);

      expect(
        component.formularioEdicao
      ).toEqual({
        nome: usuario.nome,
        matricula: usuario.matricula,
        dataNascimento:
          usuario.dataNascimento,
        email: usuario.email,
        origem: usuario.origem
      });
    }
  );


  it(
    'deve atualizar usuário válido',
    () => {

      usuarioServiceMock.atualizar
        .mockReturnValue(
          of(usuariosMock[0])
        );

      component.editarUsuario(
        usuariosMock[0]
      );

      component.formularioEdicao.nome =
        'Mariana Atualizada';

      component.salvarEdicao();

      expect(
        usuarioServiceMock.atualizar
      ).toHaveBeenCalledWith(
        usuariosMock[0].id,
        {
          nome: 'Mariana Atualizada',
          matricula: null,
          dataNascimento: '1995-11-05',
          email: 'mariana.costa@exemplo.com',
          origem: 'E'
        }
      );

      expect(
        component.salvando
      ).toBe(false);

      expect(
        component.usuarioSelecionado
      ).toBeNull();

      expect(
        component.mensagemSucesso
      ).toBe(
        'Usuário atualizado com sucesso.'
      );
    }
  );


  it(
    'deve solicitar confirmação antes de alterar status',
    () => {

      const usuario =
        usuariosMock[0];

      component.solicitarAlteracaoStatus(
        usuario
      );

      expect(
        component.usuarioAguardandoStatus
      ).toBe(usuario);
    }
  );


  it(
    'deve inativar usuário ativo após confirmação',
    () => {

      usuarioServiceMock.alterarStatus
        .mockReturnValue(
          of(usuariosMock[0])
        );

      const usuarioAtivo =
        usuariosMock[0];

      component.solicitarAlteracaoStatus(
        usuarioAtivo
      );

      component.confirmarAlteracaoStatus();

      expect(
        usuarioServiceMock.alterarStatus
      ).toHaveBeenCalledWith(
        usuarioAtivo.id,
        false
      );

      expect(
        component.alterandoStatus
      ).toBe(false);

      expect(
        component.usuarioAguardandoStatus
      ).toBeNull();

      expect(
        component.mensagemSucesso
      ).toBe(
        'Usuário inativado com sucesso.'
      );
    }
  );


  it(
    'deve ativar usuário inativo após confirmação',
    () => {

      usuarioServiceMock.alterarStatus
        .mockReturnValue(
          of(usuariosMock[1])
        );

      const usuarioInativo =
        usuariosMock[1];

      component.solicitarAlteracaoStatus(
        usuarioInativo
      );

      component.confirmarAlteracaoStatus();

      expect(
        usuarioServiceMock.alterarStatus
      ).toHaveBeenCalledWith(
        usuarioInativo.id,
        true
      );

      expect(
        component.mensagemSucesso
      ).toBe(
        'Usuário ativado com sucesso.'
      );
    }
  );


  it(
    'deve exibir mensagem de erro quando ocorrer falha na consulta',
    () => {

      usuarioServiceMock.pesquisar
        .mockReturnValue(
          throwError(
            () =>
              new HttpErrorResponse({
                status: 500
              })
          )
        );

      component.buscar();

      fixture.detectChanges();

      expect(
        component.usuarios.length
      ).toBe(0);

      expect(
        component.totalElementos
      ).toBe(0);

      expect(
        component.totalPaginas
      ).toBe(0);

      expect(
        component.carregando
      ).toBe(false);

      expect(
        component.mensagemErro
      ).toBe(
        'O servidor encontrou um erro ao processar a operação.'
      );
    }
  );


  it(
    'deve exibir mensagem quando não conseguir conectar à API',
    () => {

      usuarioServiceMock.pesquisar
        .mockReturnValue(
          throwError(
            () =>
              new HttpErrorResponse({
                status: 0
              })
          )
        );

      component.buscar();

      expect(
        component.mensagemErro
      ).toBe(
        'Não foi possível conectar ao servidor. ' +
        'Verifique se a API está em execução.'
      );

      expect(
        component.carregando
      ).toBe(false);
    }
  );


  it(
    'deve exibir erro de campo retornado pela API no cadastro',
    () => {

      const erro =
        new HttpErrorResponse({
          status: 400,
          error: {
            messages: {
              email:
                'E-mail já cadastrado.'
            }
          }
        });

      usuarioServiceMock.cadastrar
        .mockReturnValue(
          throwError(
            () => erro
          )
        );

      component.abrirCadastro();

      component.formularioCadastro = {
        nome: 'Usuário Teste',
        matricula: null,
        dataNascimento: '1990-01-01',
        email: 'usuario@teste.com',
        origem: 'E'
      };

      component.salvarCadastro();

      expect(
        component.salvando
      ).toBe(false);

      expect(
        component.errosCadastro.email
      ).toBe(
        'E-mail já cadastrado.'
      );

      expect(
        component.mensagemErro
      ).toBe('');
    }
  );


  it(
    'deve exibir mensagem de erro quando falhar o carregamento dos tipos',
    () => {

      tipoUsuarioServiceMock.listarTodos
        .mockReturnValue(
          throwError(
            () =>
              new HttpErrorResponse({
                status: 500
              })
          )
        );

      component.mensagemErro = '';

      (
        component as unknown as {
          carregarTiposUsuario: () => void;
        }
      ).carregarTiposUsuario();

      expect(
        component.tiposUsuario.length
      ).toBe(0);

      expect(
        component.carregandoTipos
      ).toBe(false);

      expect(
        component.mensagemErro
      ).toBe(
        'O servidor encontrou um erro ao processar a operação.'
      );
    }
  );

});