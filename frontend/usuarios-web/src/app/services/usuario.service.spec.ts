import { TestBed } from '@angular/core/testing';
import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';

import { UsuarioService } from './usuario.service';

describe('UsuarioService', () => {

  let service: UsuarioService;
  let httpTestingController: HttpTestingController;

  beforeEach(() => {

    TestBed.configureTestingModule({
      providers: [
        UsuarioService,
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });

    service = TestBed.inject(UsuarioService);

    httpTestingController =
      TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
  });

  it('deve buscar usuários por origem', () => {

    const respostaMock = [
      {
        id: 3,
        nome: 'Mariana Costa',
        matricula: null,
        dataNascimento: '1995-11-05',
        email: 'mariana.costa@exemplo.com',
        origem: 'E',
        tipoUsuario: 'Externo'
      }
    ];

    service.buscarPorOrigem('E')
      .subscribe((usuarios) => {

        expect(usuarios.length).toBe(1);
        expect(usuarios[0].nome).toBe('Mariana Costa');
        expect(usuarios[0].origem).toBe('E');
      });

    const request = httpTestingController.expectOne(
      'http://localhost:8080/api/usuarios?origem=E'
    );

    expect(request.request.method).toBe('GET');

    expect(
      request.request.headers.get('Authorization')
    ).toContain('Basic');

    request.flush(respostaMock);
  });
});