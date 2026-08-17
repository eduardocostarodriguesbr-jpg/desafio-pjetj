export interface Usuario {
  id: number;
  nome: string;
  matricula: string | null;
  dataNascimento: string | null;
  email: string;
  origem: string;
  tipoUsuario: string;
  ativo: boolean;
  criadoEm: string;
  atualizadoEm: string;
}