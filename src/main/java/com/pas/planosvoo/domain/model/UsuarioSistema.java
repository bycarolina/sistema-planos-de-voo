package com.pas.planosvoo.domain.model;

import com.pas.planosvoo.domain.exception.DominioException;

public class UsuarioSistema {

    private final Long id;
    private final String username;
    private final String senha;
    private final String perfil;

    public UsuarioSistema(Long id, String username, String senha, String perfil) {
        if (username == null || username.isBlank()) {
            throw new DominioException("O username e obrigatorio.");
        }
        if (senha == null || senha.isBlank()) {
            throw new DominioException("A senha e obrigatoria.");
        }
        if (!"ADMIN".equals(perfil) && !"OPERADOR".equals(perfil)) {
            throw new DominioException("Perfil de usuario invalido.");
        }

        this.id = id;
        this.username = username.trim();
        this.senha = senha;
        this.perfil = perfil;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getSenha() { return senha; }
    public String getPerfil() { return perfil; }
}
