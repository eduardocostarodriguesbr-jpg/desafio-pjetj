import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';

import { Usuarios } from './usuarios';
import { UsuarioService } from '../../services/usuario.service';
import { Usuario } from '../../models/usuario.model';

describe('Usuarios', () => {

  let component: Usuarios;

  const usuarioServiceMock = {
    buscarPorOrigem: vi.fn()
  };

  beforeEach(() => {

    TestBed.configureTestingModule({
      imports: [Usuarios],
      providers: [
        {
          provide: UsuarioService,
          useValue: usuarioServiceMock
        }
      ]
    });

    const fixture = TestBed.createComponent(Usuarios);

    component = fixture.componentInstance;

    usuarioServiceMock.buscarPorOrigem.mockReset();
  });

  it('deve carregar usuários retornados pelo serviço', () => {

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

    usuarioServiceMock.buscarPorOrigem
      .mockReturnValue(of(usuariosMock));

    component.origemSelecionada = 'E';

    component.buscar();

    expect(
      usuarioServiceMock.buscarPorOrigem
    ).toHaveBeenCalledWith('E');

    expect(component.usuarios.length).toBe(2);

    expect(component.usuarios[0].nome)
      .toBe('Mariana Costa');

    expect(component.carregando).toBe(false);

    expect(component.mensagemErro).toBe('');
  });
});