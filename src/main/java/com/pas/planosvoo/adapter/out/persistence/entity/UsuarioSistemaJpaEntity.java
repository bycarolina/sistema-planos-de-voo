package com.pas.planosvoo.adapter.out.persistence.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios_sistema")
public class UsuarioSistemaJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String username;

    @Column(nullable = false)
    private String senha;

    @Column(nullable = false)
    private String perfil;

    protected UsuarioSistemaJpaEntity() {}

    public UsuarioSistemaJpaEntity(Long id, String username, String senha, String perfil) {
        this.id = id;
        this.username = username;
        this.senha = senha;
        this.perfil = perfil;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getSenha() { return senha; }
    public String getPerfil() { return perfil; }
}
