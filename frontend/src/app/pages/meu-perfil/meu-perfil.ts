import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Usuario } from '../../models/usuario.model';
import { UsuarioService } from '../../services/usuario';
import { FormsModule } from '@angular/forms';
import { AtualizarPerfilRequest } from '../../models/atualizar-perfil.request';
import { AlterarSenhaRequest } from '../../models/alterar-senha.request';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-meu-perfil',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './meu-perfil.html',
  styleUrl: './meu-perfil.scss'
})
export class MeuPerfil implements OnInit {

  public usuario: Usuario | null = null;
  public isLoading = true;
  public errorMessage: string | null = null;
  public successMessage: string | null = null;
  public modoEdicao = false;
  public modoSenha = false;
  public perfilData: AtualizarPerfilRequest = { nome: '' };
  public senhaData: AlterarSenhaRequest = { senhaAntiga: '', novaSenha: '' };
  public confirmacaoNovaSenha = '';

  constructor(private usuarioService: UsuarioService) { }

  ngOnInit(): void {
    this.carregarPerfil();
  }

  carregarPerfil(): void {
    this.isLoading = true;
    this.errorMessage = null;

    this.usuarioService.getMeuPerfil().subscribe({
      next: (dados) => {
        this.usuario = dados;
        this.perfilData.nome = dados.nome;
        this.isLoading = false;
      },
      error: (err) => {
        console.error("Erro ao carregar perfil:", err);
        this.errorMessage = "Não foi possível carregar seu perfil. Tente novamente mais tarde.";
        this.isLoading = false;
      }
    });
  }

  toggleModoEdicao(): void {
    this.modoEdicao = !this.modoEdicao;
    this.modoSenha = false;
    this.errorMessage = null;
    this.successMessage = null;
    if (this.usuario) {
      this.perfilData.nome = this.usuario.nome;
    }
  }

  toggleModoSenha(): void {
    this.modoSenha = !this.modoSenha;
    this.modoEdicao = false;
    this.errorMessage = null;
    this.successMessage = null;
    this.resetarFormSenha();
  }
  
  resetarFormSenha(): void {
    this.senhaData = { senhaAntiga: '', novaSenha: '' };
    this.confirmacaoNovaSenha = '';
  }

  onSalvarPerfil(): void {
    if (!this.usuario) return;
    this.isLoading = true;
    this.errorMessage = null;
    
    this.usuarioService.atualizarPerfil(this.perfilData).subscribe({
      next: (perfilAtualizado) => {
        this.usuario = perfilAtualizado;
        this.isLoading = false;
        this.successMessage = 'Perfil atualizado com sucesso!';
        this.modoEdicao = false;
      },
      error: (err: HttpErrorResponse) => {
        this.isLoading = false;
        this.errorMessage = err.error?.erro || 'Erro ao atualizar perfil.';
      }
    });
  }

  onSalvarSenha(): void {
    this.isLoading = true;
    this.errorMessage = null;
    if (this.senhaData.novaSenha !== this.confirmacaoNovaSenha) {
      this.errorMessage = 'A nova senha e a confirmação não conferem.';
      this.isLoading = false;
      return;
    }
    this.usuarioService.alterarSenha(this.senhaData).subscribe({
      next: () => {
        this.isLoading = false;
        this.successMessage = 'Senha alterada com sucesso!';
        this.modoSenha = false;
        this.resetarFormSenha();
      },
      error: (err: HttpErrorResponse) => {
        this.isLoading = false;
        if (err.status === 400 && err.error?.erro) {
           this.errorMessage = err.error.erro;
        } else {
           this.errorMessage = 'Erro ao alterar a senha.';
        }
      }
    });
  }

}