import { Routes } from '@angular/router';

import { Home } from './pages/home/home';
import { Login } from './pages/login/login';
import { Register } from './pages/register/register';
import { MeuPerfil } from './pages/meu-perfil/meu-perfil';
import { MinhasInscricoes } from './pages/minhas-inscricoes/minhas-inscricoes';
import { MeusEventos } from './pages/meus-eventos/meus-eventos';
import { CriarEvento } from './pages/criar-evento/criar-evento';
import { ListarEventos } from './pages/listar-eventos/listar-eventos';
import { authGuard } from './core/auth-guard';
import { organizadorGuard } from './core/organizador-guard';
import { EventoDetalhe } from './pages/evento-detalhe/evento-detalhe';
import { ListarParticipantes } from './pages/listar-participantes/listar-participantes';
import { EditarEvento } from './pages/editar-evento/editar-evento';


export const routes: Routes = [
    { path: 'home', component: Home },
    { path: 'login', component: Login },
    { path: 'register', component: Register },
    { path: 'eventos', component: ListarEventos },
    { path: 'evento/:id', component: EventoDetalhe },
    { path: 'meu-perfil', component: MeuPerfil, canActivate: [authGuard] },
    { path: 'minhas-inscricoes', component: MinhasInscricoes },
    { path: 'meus-eventos', component: MeusEventos, canActivate: [organizadorGuard] },
    { path: 'criar-evento', component: CriarEvento, canActivate: [organizadorGuard] },
    { path: 'eventos/:id/participantes', component: ListarParticipantes, canActivate: [organizadorGuard] },
    { path: 'eventos/:id/editar', component: EditarEvento, canActivate: [organizadorGuard] },
    { path: '', redirectTo: '/home', pathMatch: 'full' },
    { path: '**', redirectTo: '/home' }
];