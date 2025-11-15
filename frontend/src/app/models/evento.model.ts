export interface Evento {
  idEvento: number;
  titulo: string;
  descricao: string;
  dataInicio: string;
  dataFim: string;
  limiteVagas: number;
  vagasPreenchidas: number;
  statusCalculado: string;
  organizadorNome: string;
}