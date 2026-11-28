package com.pas.planosvoo.application.port.in;

import com.pas.planosvoo.domain.model.UsuarioSistema;

public interface GerenciarUsuarioSistemaUseCase {

    UsuarioSistema cadastrar(String username, String senha, String perfil);
}
