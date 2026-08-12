import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';

import { Usuarios } from './usuarios';
import { UsuarioService } from '../../services/usuario.service';
import { TipoUsuarioService } from '../../services/tipo-usuario.service';

import { Usuario } from '../../models/usuario.model';
import { TipoUsuario } from '../../models/tipo-usuario.model';

describe('Usuarios', () => {

  let component: Usuarios;
  let fixture: ComponentFixture<Usuarios>;

  const usuarioServiceMock = {
    buscarPorOrigem: vi.fn()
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
      tipoUsuario: 'Externo'
    },
    {
      id: 4,
      nome: 'Pedro Alves',
      matricula: null,
      dataNascimento: '1988-02-17',
      email: 'pedro.alves@exemplo.com',
      origem: 'E',
      tipoUsuario: 'Externo'
    }
  ];

  beforeEach(() => {

    usuarioServiceMock.buscarPorOrigem.mockReset();
    tipoUsuarioServiceMock.listarTodos.mockReset();

    tipoUsuarioServiceMock.listarTodos
      .mockReturnValue(of(tiposMock));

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

    fixture = TestBed.createComponent(Usuarios);
    component = fixture.componentInstance;

    fixture.detectChanges();
  });

  it('deve carregar os tipos de usuário ao inicializar', () => {

    expect(
      tipoUsuarioServiceMock.listarTodos
    ).toHaveBeenCalledTimes(1);

    expect(component.tiposUsuario.length)
      .toBe(3);

    expect(component.tiposUsuario[0].descricao)
      .toBe('Magistrado');

    expect(component.carregandoTipos)
      .toBe(false);
  });

  it('deve carregar usuários retornados pelo serviço', () => {

    usuarioServiceMock.buscarPorOrigem
      .mockReturnValue(of(usuariosMock));

    component.origemSelecionada = 'E';

    component.buscar();

    expect(
      usuarioServiceMock.buscarPorOrigem
    ).toHaveBeenCalledWith('E');

    expect(component.usuarios.length)
      .toBe(2);

    expect(component.usuarios[0].nome)
      .toBe('Mariana Costa');

    expect(component.carregando)
      .toBe(false);

    expect(component.mensagemErro)
      .toBe('');
  });

  it('deve exibir na tabela os usuários retornados pelo serviço', () => {

    usuarioServiceMock.buscarPorOrigem
      .mockReturnValue(of(usuariosMock));

    component.origemSelecionada = 'E';

    component.buscar();

    fixture.detectChanges();

    const elemento: HTMLElement =
      fixture.nativeElement;

    const linhas =
      elemento.querySelectorAll('tbody tr');

    expect(linhas.length)
      .toBe(2);

    expect(elemento.textContent)
      .toContain('Mariana Costa');

    expect(elemento.textContent)
      .toContain('Pedro Alves');
  });

  it('deve manter a tabela vazia quando o serviço não retornar usuários', () => {

    usuarioServiceMock.buscarPorOrigem
      .mockReturnValue(of([]));

    component.origemSelecionada = 'T';

    component.buscar();

    fixture.detectChanges();

    const elemento: HTMLElement =
      fixture.nativeElement;

    const linhas =
      elemento.querySelectorAll('tbody tr');

    expect(
      usuarioServiceMock.buscarPorOrigem
    ).toHaveBeenCalledWith('T');

    expect(component.usuarios.length)
      .toBe(0);

    expect(linhas.length)
      .toBe(0);

    expect(component.carregando)
      .toBe(false);

    expect(component.mensagemErro)
      .toBe('');

    expect(elemento.textContent)
      .toContain('Nenhum usuário encontrado.');
  });

  it('deve exibir mensagem de erro quando ocorrer falha na consulta', () => {

    usuarioServiceMock.buscarPorOrigem
      .mockReturnValue(
        throwError(() =>
          new Error('Erro na API')
        )
      );

    component.origemSelecionada = 'E';

    component.buscar();

    fixture.detectChanges();

    const elemento: HTMLElement =
      fixture.nativeElement;

    expect(component.usuarios.length)
      .toBe(0);

    expect(component.carregando)
      .toBe(false);

    expect(component.mensagemErro)
      .toBe(
        'Não foi possível buscar os usuários.'
      );

    expect(elemento.textContent)
      .toContain(
        'Não foi possível buscar os usuários.'
      );
  });

  it('deve exibir mensagem de erro quando falhar o carregamento dos tipos', () => {

    tipoUsuarioServiceMock.listarTodos
      .mockReturnValue(
        throwError(() =>
          new Error('Erro ao carregar tipos')
        )
      );

    const novoFixture =
      TestBed.createComponent(Usuarios);

    const novoComponent =
      novoFixture.componentInstance;

    novoFixture.detectChanges();

    expect(novoComponent.tiposUsuario.length)
      .toBe(0);

    expect(novoComponent.carregandoTipos)
      .toBe(false);

    expect(novoComponent.mensagemErro)
      .toBe(
        'Não foi possível carregar os tipos de usuário.'
      );

    const elemento: HTMLElement =
      novoFixture.nativeElement;

    expect(elemento.textContent)
      .toContain(
        'Não foi possível carregar os tipos de usuário.'
      );
  });

});