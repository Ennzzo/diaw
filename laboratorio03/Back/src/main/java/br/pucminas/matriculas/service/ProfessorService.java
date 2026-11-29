package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.ProfessorRequest;
import br.pucminas.matriculas.exception.NaoEncontradoException;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.repository.ProfessorRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProfessorService {

    private final ProfessorRepository professorRepository;
    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;

    public ProfessorService(ProfessorRepository professorRepository, UsuarioService usuarioService,
                            PasswordEncoder passwordEncoder) {
        this.professorRepository = professorRepository;
        this.usuarioService = usuarioService;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Professor> listar() {
        return professorRepository.findAllByOrderByNome();
    }

    public Professor buscar(String id) {
        return professorRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Professor nao encontrado"));
    }

    public Professor criar(ProfessorRequest dados) {
        String login = dados.login().trim().toLowerCase();
        usuarioService.validarLoginLivre(login);

        Professor professor = new Professor();
        professor.setNome(dados.nome().trim());
        professor.setLogin(login);
        professor.setSenha(passwordEncoder.encode(dados.senha()));
        return professorRepository.save(professor);
    }

    public void excluir(String id) {
        professorRepository.delete(buscar(id));
    }
}
