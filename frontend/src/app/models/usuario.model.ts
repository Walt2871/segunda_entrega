export interface Usuario {
  idUsuario: number;
  nome: string;
  email: string;
  tipo: 'ORGANIZADOR' | 'PARTICIPANTE';
  dataCriacao: string;
}