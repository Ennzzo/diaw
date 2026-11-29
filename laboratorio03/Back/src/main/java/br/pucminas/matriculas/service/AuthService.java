package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.LoginRequest;
import br.pucminas.matriculas.dto.LoginResponse;
import br.pucminas.matriculas.dto.UsuarioResponse;
import br.pucminas.matriculas.exception.NaoEncontradoException;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioService usuarioService, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioService = usuarioService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest dados) {
        Usuario usuario = usuarioService.buscarPorLogin(dados.login())
                .filter(u -> passwordEncoder.matches(dados.senha(), u.getSenha()))
                .orElseThrow(() -> new BadCredentialsException("Usuário ou senha inválidos"));

        return new LoginResponse(jwtService.gerarToken(usuario.getLogin()), UsuarioResponse.from(usuario));
    }

    public Usuario usuarioLogado(String login) {
        return usuarioService.buscarPorLogin(login)
                .orElseThrow(() -> new NaoEncontradoException("Usuário não encontrado"));
    }
}
